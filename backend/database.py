"""
FamilyGrid relational SQLite schema & database helpers.

Tables:
  1. users            — account owners (auth credentials & contact info)
  2. family_members   — household members owned by a user
  3. brands           — private per-user clothing/footwear brand catalog
  4. measurements     — body measurements linked to (member_id, user_id)
  5. brand_sizes      — saved clothing sizes by (member_id, brand_id, user_id)
  6. purchases        — purchase history linked to (member_id, brand_id, user_id)
  7. notes            — private notes optionally linked to member/brand (user-scoped)
  8. sessions         — server-side hashed session tokens (enables real logout)
  9. password_resets  — password reset request codes

Privacy & integrity guarantees:
  - PRAGMA foreign_keys = ON is enabled on every connection.
  - Every data table carries user_id NOT NULL with indexes for isolated queries.
  - Composite foreign keys (member_id, user_id) and (brand_id, user_id) prevent
    cross-user record linking at the SQLite engine level.
  - ON DELETE CASCADE ensures deleting a user or member cleans up dependent rows.
"""

from __future__ import annotations

import os
import sqlite3
from contextlib import contextmanager
from pathlib import Path
from typing import Generator

DB_PATH = Path(
    os.environ.get(
        "FAMILYGRID_DB_PATH",
        Path(__file__).resolve().parent / "familygrid_api.db",
    )
)


@contextmanager
def get_db() -> Generator[sqlite3.Connection, None, None]:
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON")
    try:
        yield conn
        conn.commit()
    except Exception:
        conn.rollback()
        raise
    finally:
        conn.close()


SCHEMA_SQL = """
-- 1. Users (account owners)
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    mobile TEXT NOT NULL DEFAULT '',
    password_hash TEXT NOT NULL,
    salt TEXT NOT NULL,
    created_at INTEGER NOT NULL
);

-- 2. Family Members (strictly scoped to owner user_id)
CREATE TABLE IF NOT EXISTS family_members (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    full_name TEXT NOT NULL,
    relation TEXT NOT NULL DEFAULT 'Member',
    gender TEXT NOT NULL DEFAULT '',
    birth_date TEXT NOT NULL DEFAULT '',
    created_at INTEGER NOT NULL,
    UNIQUE (id, user_id),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_family_members_user ON family_members (user_id);

-- 3. Brands (private catalog per user)
CREATE TABLE IF NOT EXISTS brands (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    category TEXT NOT NULL DEFAULT 'General',
    notes TEXT NOT NULL DEFAULT '',
    created_at INTEGER NOT NULL,
    UNIQUE (user_id, name),
    UNIQUE (id, user_id),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_brands_user ON brands (user_id);

-- 4. Measurements (body measurements per member, strictly user-scoped)
CREATE TABLE IF NOT EXISTS measurements (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    member_id INTEGER NOT NULL,
    height_cm REAL,
    weight_kg REAL,
    chest_cm REAL,
    waist_cm REAL,
    hip_cm REAL,
    shoulder_cm REAL,
    sleeve_cm REAL,
    inseam_cm REAL,
    foot_length_cm REAL,
    measured_at TEXT NOT NULL DEFAULT '',
    created_at INTEGER NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    FOREIGN KEY (member_id, user_id) REFERENCES family_members (id, user_id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_measurements_user_member ON measurements (user_id, member_id);

-- 5. Brand Sizes (saved clothing/shoe sizes by member + brand)
CREATE TABLE IF NOT EXISTS brand_sizes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    member_id INTEGER NOT NULL,
    brand_id INTEGER NOT NULL,
    item_type TEXT NOT NULL,
    size_label TEXT NOT NULL,
    fit_note TEXT NOT NULL DEFAULT '',
    updated_at INTEGER NOT NULL,
    UNIQUE (user_id, member_id, brand_id, item_type),
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    FOREIGN KEY (member_id, user_id) REFERENCES family_members (id, user_id) ON DELETE CASCADE,
    FOREIGN KEY (brand_id, user_id) REFERENCES brands (id, user_id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_brand_sizes_user_member ON brand_sizes (user_id, member_id);
CREATE INDEX IF NOT EXISTS idx_brand_sizes_user_brand ON brand_sizes (user_id, brand_id);

-- 6. Purchases (purchase history linked to member + brand)
CREATE TABLE IF NOT EXISTS purchases (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    member_id INTEGER NOT NULL,
    brand_id INTEGER NOT NULL,
    item_name TEXT NOT NULL,
    size_label TEXT NOT NULL,
    price REAL,
    currency TEXT NOT NULL DEFAULT 'INR',
    purchased_at TEXT NOT NULL DEFAULT '',
    fit_rating TEXT NOT NULL DEFAULT '',
    created_at INTEGER NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    FOREIGN KEY (member_id, user_id) REFERENCES family_members (id, user_id) ON DELETE CASCADE,
    FOREIGN KEY (brand_id, user_id) REFERENCES brands (id, user_id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_purchases_user_member ON purchases (user_id, member_id);
CREATE INDEX IF NOT EXISTS idx_purchases_user_brand ON purchases (user_id, brand_id);

-- 7. Notes (private notes scoped to user, optionally tied to member/brand)
CREATE TABLE IF NOT EXISTS notes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    member_id INTEGER,
    brand_id INTEGER,
    title TEXT NOT NULL,
    content TEXT NOT NULL DEFAULT '',
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    FOREIGN KEY (member_id, user_id) REFERENCES family_members (id, user_id) ON DELETE CASCADE,
    FOREIGN KEY (brand_id, user_id) REFERENCES brands (id, user_id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_notes_user ON notes (user_id);

-- 8. Server-side session tokens (hashed, revocable on logout)
CREATE TABLE IF NOT EXISTS sessions (
    token_hash TEXT PRIMARY KEY,
    user_id INTEGER NOT NULL,
    created_at INTEGER NOT NULL,
    expires_at INTEGER NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_sessions_user ON sessions (user_id);

-- 9. Password reset codes
CREATE TABLE IF NOT EXISTS password_resets (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    email TEXT NOT NULL,
    reset_code TEXT NOT NULL,
    created_at INTEGER NOT NULL
);
"""


def init_db() -> None:
    """Create all FamilyGrid tables and indexes if they do not exist."""
    with get_db() as conn:
        conn.executescript(SCHEMA_SQL)
        # Backfill mobile column for older databases created before mobile existed
        cols = {row["name"] for row in conn.execute("PRAGMA table_info(users)").fetchall()}
        if "mobile" not in cols:
            conn.execute("ALTER TABLE users ADD COLUMN mobile TEXT NOT NULL DEFAULT ''")


def get_user_counts(user_id: int) -> dict[str, int]:
    """Return strictly user-scoped counts across all FamilyGrid data tables."""
    with get_db() as conn:
        return {
            "family_members": int(
                conn.execute("SELECT COUNT(*) FROM family_members WHERE user_id = ?", (user_id,)).fetchone()[0]
            ),
            "brands": int(
                conn.execute("SELECT COUNT(*) FROM brands WHERE user_id = ?", (user_id,)).fetchone()[0]
            ),
            "measurements": int(
                conn.execute("SELECT COUNT(*) FROM measurements WHERE user_id = ?", (user_id,)).fetchone()[0]
            ),
            "brand_sizes": int(
                conn.execute("SELECT COUNT(*) FROM brand_sizes WHERE user_id = ?", (user_id,)).fetchone()[0]
            ),
            "purchases": int(
                conn.execute("SELECT COUNT(*) FROM purchases WHERE user_id = ?", (user_id,)).fetchone()[0]
            ),
            "notes": int(
                conn.execute("SELECT COUNT(*) FROM notes WHERE user_id = ?", (user_id,)).fetchone()[0]
            ),
        }
