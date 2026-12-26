# FamilyGrid FastAPI Backend

## Install & Run

```powershell
cd backend
pip install -r requirements.txt
uvicorn app:app --host 0.0.0.0 --port 5000 --reload
```

Interactive Swagger docs: `http://localhost:5000/docs`

## Endpoints (`/api/v1`)

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/health` | Public | Health check |
| `POST` | `/api/v1/auth/signup` | Public | Register with `full_name`, `email`, `mobile`, `password` |
| `POST` | `/api/v1/auth/login` | Public | Authenticate and return a Bearer session token |
| `POST` | `/api/v1/auth/logout` | Bearer | Revoke the active session token |
| `POST` | `/api/v1/auth/forgot-password` | Public | Request a password reset code |
| `GET` | `/api/v1/users/me` | Bearer | Fetch authenticated user profile |
| `PUT` | `/api/v1/users/me` | Bearer | Update `full_name` and `mobile` |
