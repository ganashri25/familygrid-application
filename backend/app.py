"""
FamilyGrid FastAPI Backend.

Features:
  - Secure salted PBKDF2-HMAC-SHA256 password hashing (constant-time verification)
  - Persistent SQLite session tokens (real server-side Logout invalidation)
  - Bearer token authentication dependency for protected endpoints
  - Uniform JSON response envelope matching the Android app:
      { "success": bool, "message": str, "data": any }
  - Proper validation & HTTP error handling

Run:
  uvicorn backend.app:app --host 0.0.0.0 --port 5000 --reload
"""

from __future__ import annotations

import hashlib
import hmac
import os
import re
import secrets
import sqlite3
import threading
import time
from collections import defaultdict, deque
from typing import Any

from fastapi import Depends, FastAPI, Header, HTTPException, Request, status
from fastapi.exceptions import RequestValidationError
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from pydantic import BaseModel, Field

from database import get_db, get_user_counts, init_db

TOKEN_TTL_SECONDS = int(os.environ.get("FAMILYGRID_TOKEN_TTL", str(60 * 60 * 24 * 7)))  # 7 days
PBKDF2_ITERATIONS = 150_000
DEBUG_MODE = os.environ.get("FAMILYGRID_DEBUG", "0") == "1"
CORS_ORIGINS = [
    origin.strip()
    for origin in os.environ.get(
        "FAMILYGRID_CORS_ORIGINS",
        "http://localhost:5000,http://127.0.0.1:5000,http://10.0.2.2:5000",
    ).split(",")
    if origin.strip()
]

AUTH_RATE_LIMIT = int(os.environ.get("FAMILYGRID_AUTH_RATE_LIMIT", "20"))
AUTH_RATE_WINDOW_SEC = int(os.environ.get("FAMILYGRID_AUTH_RATE_WINDOW", "60"))
_rate_buckets: dict[str, deque[float]] = defaultdict(deque)
_rate_lock = threading.Lock()

EMAIL_RE = re.compile(r"^[^@\s]+@[^@\s]+\.[^@\s]+$")
MOBILE_RE = re.compile(r"^\+?[0-9]{10,15}$")


def enforce_rate_limit(request: Request, bucket: str) -> None:
    client_ip = request.client.host if request.client else "unknown"
    key = f"{bucket}:{client_ip}"
    now = time.monotonic()
    with _rate_lock:
        q = _rate_buckets[key]
        while q and now - q[0] > AUTH_RATE_WINDOW_SEC:
            q.popleft()
        if len(q) >= AUTH_RATE_LIMIT:
            raise HTTPException(
                status_code=status.HTTP_429_TOO_MANY_REQUESTS,
                detail="Too many requests. Please wait a moment and try again.",
            )
        q.append(now)


# ---------------------------------------------------------------------------
# Security helpers (password hashing & session tokens)
# ---------------------------------------------------------------------------

def hash_password(password: str, salt: str) -> str:
    return hashlib.pbkdf2_hmac(
        "sha256",
        password.encode("utf-8"),
        salt.encode("utf-8"),
        PBKDF2_ITERATIONS,
    ).hex()


def verify_password(password: str, salt: str, expected_hash: str) -> bool:
    computed = hash_password(password, salt)
    return hmac.compare_digest(computed, expected_hash)


def hash_token(raw_token: str) -> str:
    return hashlib.sha256(raw_token.encode("utf-8")).hexdigest()


def create_session(user_id: int) -> str:
    raw_token = secrets.token_urlsafe(32)
    now = int(time.time())
    expires_at = now + TOKEN_TTL_SECONDS
    with get_db() as conn:
        # Opportunistically purge expired sessions
        conn.execute("DELETE FROM sessions WHERE expires_at < ?", (now,))
        conn.execute(
            """
            INSERT INTO sessions (token_hash, user_id, created_at, expires_at)
            VALUES (?, ?, ?, ?)
            """,
            (hash_token(raw_token), user_id, now, expires_at),
        )
    return raw_token


def normalize_mobile(raw_mobile: str) -> str:
    return re.sub(r"[\s\-()]", "", raw_mobile.strip())


def envelope(success: bool, message: str, data: Any = None) -> dict[str, Any]:
    return {"success": success, "message": message, "data": data}


# ---------------------------------------------------------------------------
# Request schemas
# ---------------------------------------------------------------------------

class SignupRequest(BaseModel):
    full_name: str = Field(..., min_length=2, max_length=120)
    email: str = Field(..., max_length=180)
    mobile: str = Field(..., min_length=10, max_length=20)
    password: str = Field(..., min_length=6, max_length=128)


class LoginRequest(BaseModel):
    email: str = Field(..., max_length=180)
    password: str = Field(..., min_length=1, max_length=128)


class ForgotPasswordRequest(BaseModel):
    email: str = Field(..., max_length=180)


class ProfileUpdateRequest(BaseModel):
    full_name: str = Field(..., min_length=2, max_length=120)
    mobile: str = Field(..., min_length=10, max_length=20)


# ---------------------------------------------------------------------------
# FastAPI app & exception handlers
# ---------------------------------------------------------------------------

app = FastAPI(
    title="FamilyGrid API",
    version="1.0.0",
    description="FastAPI backend for FamilyGrid authentication and user profiles.",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=CORS_ORIGINS,
    allow_credentials=False,
    allow_methods=["GET", "POST", "PUT", "DELETE", "OPTIONS"],
    allow_headers=["Authorization", "Content-Type", "Accept"],
)


@app.middleware("http")
async def add_security_headers(request: Request, call_next):
    response = await call_next(request)
    response.headers["X-Content-Type-Options"] = "nosniff"
    response.headers["X-Frame-Options"] = "DENY"
    response.headers["Referrer-Policy"] = "no-referrer"
    response.headers["Cache-Control"] = "no-store"
    return response


@app.on_event("startup")
def on_startup() -> None:
    init_db()


@app.exception_handler(HTTPException)
async def http_exception_handler(_request: Request, exc: HTTPException) -> JSONResponse:
    return JSONResponse(
        status_code=exc.status_code,
        content=envelope(False, str(exc.detail)),
    )


@app.exception_handler(RequestValidationError)
async def validation_exception_handler(_request: Request, exc: RequestValidationError) -> JSONResponse:
    errors = exc.errors()
    if errors:
        first = errors[0]
        field = ".".join(str(loc) for loc in first.get("loc", []) if loc != "body")
        msg = f"{field}: {first.get('msg', 'Invalid input')}" if field else first.get("msg", "Invalid input")
    else:
        msg = "Invalid request payload."
    return JSONResponse(
        status_code=status.HTTP_400_BAD_REQUEST,
        content=envelope(False, msg),
    )


@app.exception_handler(Exception)
async def unhandled_exception_handler(_request: Request, _exc: Exception) -> JSONResponse:
    return JSONResponse(
        status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
        content=envelope(False, "Internal server error."),
    )


# ---------------------------------------------------------------------------
# Authentication dependency
# ---------------------------------------------------------------------------

def get_bearer_token(authorization: str | None = Header(default=None)) -> str:
    if not authorization or not authorization.lower().startswith("bearer "):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Missing or invalid Authorization header. Expected: Bearer <token>.",
        )
    token = authorization[7:].strip()
    if not token:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Authentication token is empty.",
        )
    return token


def get_current_user(token: str = Depends(get_bearer_token)) -> dict[str, Any]:
    now = int(time.time())
    with get_db() as conn:
        row = conn.execute(
            """
            SELECT u.id, u.full_name, u.email, u.mobile, u.created_at, s.expires_at
            FROM sessions s
            JOIN users u ON u.id = s.user_id
            WHERE s.token_hash = ?
            """,
            (hash_token(token),),
        ).fetchone()

        if row is None:
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED,
                detail="Invalid or logged-out session token.",
            )

        if int(row["expires_at"]) < now:
            conn.execute("DELETE FROM sessions WHERE token_hash = ?", (hash_token(token),))
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED,
                detail="Session expired. Please login again.",
            )

    return {
        "user_id": int(row["id"]),
        "full_name": row["full_name"],
        "email": row["email"],
        "mobile": row["mobile"],
        "created_at": int(row["created_at"]),
    }


# ---------------------------------------------------------------------------
# Endpoints
# ---------------------------------------------------------------------------

@app.get("/api/v1/health")
def health() -> dict[str, Any]:
    return envelope(True, "FamilyGrid FastAPI backend is running.", {"status": "ok"})


@app.post("/api/v1/auth/signup", status_code=status.HTTP_201_CREATED)
def signup(payload: SignupRequest, request: Request) -> dict[str, Any]:
    enforce_rate_limit(request, "signup")
    full_name = payload.full_name.strip()
    email = payload.email.strip().lower()
    mobile = normalize_mobile(payload.mobile)

    if len(full_name) < 2:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Please enter your full name.")
    if not EMAIL_RE.match(email):
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Please enter a valid email address.")
    if not MOBILE_RE.match(mobile):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Please enter a valid mobile number (10–15 digits).",
        )
    if not payload.password.strip() or len(payload.password) < 6:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Password must be at least 6 non-whitespace characters.",
        )

    salt = secrets.token_hex(16)
    pw_hash = hash_password(payload.password, salt)
    now = int(time.time())

    try:
        with get_db() as conn:
            cur = conn.execute(
                """
                INSERT INTO users (full_name, email, mobile, password_hash, salt, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                (full_name, email, mobile, pw_hash, salt, now),
            )
            user_id = int(cur.lastrowid)
    except sqlite3.IntegrityError:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="An account with this email already exists.",
        )

    token = create_session(user_id)
    return envelope(
        True,
        "Account created successfully. Please login to continue.",
        {
            "token": token,
            "user_id": user_id,
            "full_name": full_name,
            "email": email,
            "mobile": mobile,
        },
    )


@app.post("/api/v1/auth/login")
def login(payload: LoginRequest, request: Request) -> dict[str, Any]:
    enforce_rate_limit(request, "login")
    email = payload.email.strip().lower()
    if not EMAIL_RE.match(email):
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Please enter a valid email address.")

    with get_db() as conn:
        row = conn.execute(
            "SELECT id, full_name, email, mobile, password_hash, salt FROM users WHERE email = ?",
            (email,),
        ).fetchone()

    if row is None or not verify_password(payload.password, row["salt"], row["password_hash"]):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid email or password.")

    user_id = int(row["id"])
    token = create_session(user_id)
    return envelope(
        True,
        "Login successful.",
        {
            "token": token,
            "user_id": user_id,
            "full_name": row["full_name"],
            "email": row["email"],
            "mobile": row["mobile"],
        },
    )


@app.post("/api/v1/auth/logout")
def logout(
    token: str = Depends(get_bearer_token),
    _user: dict[str, Any] = Depends(get_current_user),
) -> dict[str, Any]:
    with get_db() as conn:
        conn.execute("DELETE FROM sessions WHERE token_hash = ?", (hash_token(token),))
    return envelope(True, "Logged out successfully.")


@app.post("/api/v1/auth/forgot-password")
def forgot_password(payload: ForgotPasswordRequest, request: Request) -> dict[str, Any]:
    enforce_rate_limit(request, "forgot")
    email = payload.email.strip().lower()
    if not EMAIL_RE.match(email):
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Please enter a valid email address.")

    reset_code = f"{secrets.randbelow(900000) + 100000}"
    reset_hash = hash_token(reset_code)
    with get_db() as conn:
        exists = conn.execute("SELECT 1 FROM users WHERE email = ?", (email,)).fetchone()
        if exists:
            conn.execute(
                "INSERT INTO password_resets (email, reset_code, created_at) VALUES (?, ?, ?)",
                (email, reset_hash, int(time.time())),
            )
            if DEBUG_MODE:
                print(f"[FamilyGrid API][DEBUG] Password reset code for {email}: {reset_code}")

    return envelope(
        True,
        "If an account exists for that email, password reset instructions have been sent.",
    )


@app.get("/api/v1/users/me")
def get_profile(current_user: dict[str, Any] = Depends(get_current_user)) -> dict[str, Any]:
    return envelope(True, "Profile loaded.", current_user)


@app.put("/api/v1/users/me")
def update_profile(
    payload: ProfileUpdateRequest,
    current_user: dict[str, Any] = Depends(get_current_user),
) -> dict[str, Any]:
    full_name = payload.full_name.strip()
    mobile = normalize_mobile(payload.mobile)

    if len(full_name) < 2:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Please enter your full name.")
    if not MOBILE_RE.match(mobile):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Please enter a valid mobile number (10–15 digits).",
        )

    with get_db() as conn:
        conn.execute(
            "UPDATE users SET full_name = ?, mobile = ? WHERE id = ?",
            (full_name, mobile, current_user["user_id"]),
        )

    updated = dict(current_user)
    updated["full_name"] = full_name
    updated["mobile"] = mobile
    return envelope(True, "Profile updated successfully.", updated)


@app.get("/api/v1/dashboard/summary")
def dashboard_summary(current_user: dict[str, Any] = Depends(get_current_user)) -> dict[str, Any]:
    counts = get_user_counts(current_user["user_id"])
    return envelope(True, "User summary loaded.", counts)


@app.delete("/api/v1/users/me")
def delete_account(current_user: dict[str, Any] = Depends(get_current_user)) -> dict[str, Any]:
    user_id = current_user["user_id"]
    with get_db() as conn:
        # ON DELETE CASCADE removes sessions, family_members, brands, measurements, brand_sizes, purchases, and notes
        conn.execute("DELETE FROM password_resets WHERE email = ?", (current_user["email"],))
        conn.execute("DELETE FROM users WHERE id = ?", (user_id,))
    return envelope(True, "Account and all associated data permanently deleted.")


if __name__ == "__main__":
    import uvicorn

    init_db()
    uvicorn.run(app, host="0.0.0.0", port=int(os.environ.get("FAMILYGRID_PORT", "5000")))
