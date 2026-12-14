from __future__ import annotations

import hashlib
import hmac
import os
import secrets
import sqlite3
import time
from contextlib import asynccontextmanager
from datetime import datetime, timezone
from pathlib import Path
from typing import Annotated

from fastapi import Depends, FastAPI, Header, HTTPException, Request, status
from fastapi.responses import JSONResponse
import jwt
from pydantic import BaseModel, Field
from sqlcipher3 import dbapi2 as sqlite3


BASE_DIR = Path(__file__).resolve().parent
DATABASE_PATH = Path(os.getenv("DATABASE_PATH", str(BASE_DIR / "hospital.db")))
APP_ENV = os.getenv("APP_ENV", "development").lower()
APP_SECRET = os.getenv("APP_SECRET", "local-development-secret-change-before-deploy").encode()
DATABASE_KEY = os.getenv("DATABASE_KEY", "local-development-database-key").encode()
OTP_TTL_SECONDS = 300
TOKEN_TTL_SECONDS = 60 * 60 * 24 * 7


def connect_db() -> sqlite3.Connection:
    DATABASE_PATH.parent.mkdir(parents=True, exist_ok=True)
    connection = sqlite3.connect(DATABASE_PATH, timeout=10)
    key_hex = hashlib.sha256(DATABASE_KEY).hexdigest()
    connection.execute(f'PRAGMA key = "x\'{key_hex}\'"')
    connection.row_factory = sqlite3.Row
    connection.execute("PRAGMA foreign_keys = ON")
    return connection


def initialize_database() -> None:
    with connect_db() as db:
        db.execute("PRAGMA journal_mode = WAL")
        db.executescript(
            """
            CREATE TABLE IF NOT EXISTS patients (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                mobile TEXT NOT NULL UNIQUE,
                full_name TEXT NOT NULL,
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            );
            CREATE TABLE IF NOT EXISTS medical_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                patient_id INTEGER NOT NULL REFERENCES patients(id) ON DELETE CASCADE,
                record_type TEXT NOT NULL,
                title TEXT NOT NULL,
                details TEXT NOT NULL DEFAULT '',
                recorded_at TEXT NOT NULL
            );
            CREATE TABLE IF NOT EXISTS doctors (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT NOT NULL,
                specialty TEXT NOT NULL,
                active INTEGER NOT NULL DEFAULT 1
            );
            CREATE TABLE IF NOT EXISTS appointments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                patient_id INTEGER NOT NULL REFERENCES patients(id),
                doctor_id INTEGER NOT NULL REFERENCES doctors(id),
                starts_at TEXT NOT NULL,
                reason TEXT NOT NULL DEFAULT '',
                status TEXT NOT NULL DEFAULT 'booked',
                created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                UNIQUE(doctor_id, starts_at)
            );
            CREATE TABLE IF NOT EXISTS otp_challenges (
                mobile TEXT PRIMARY KEY,
                code_hash TEXT NOT NULL,
                expires_at INTEGER NOT NULL,
                attempts INTEGER NOT NULL DEFAULT 0,
                requested_at INTEGER NOT NULL
            );
            CREATE INDEX IF NOT EXISTS idx_records_patient_date
                ON medical_records(patient_id, recorded_at DESC);
            CREATE INDEX IF NOT EXISTS idx_appointments_patient_date
                ON appointments(patient_id, starts_at);
            """
        )


@asynccontextmanager
async def lifespan(_: FastAPI):
    if APP_ENV != "development" and (
        len(APP_SECRET) < 32
        or APP_SECRET == b"local-development-secret-change-before-deploy"
    ):
        raise RuntimeError("Set a unique APP_SECRET of at least 32 bytes before running outside development.")
    if APP_ENV != "development" and len(DATABASE_KEY) < 32:
        raise RuntimeError("Set a unique DATABASE_KEY of at least 32 bytes before running outside development.")
    initialize_database()
    yield


app = FastAPI(
    title="Hospital Patient API",
    version="0.1.0",
    description="Single-hospital patient sign-in, records, doctors, and appointments.",
    lifespan=lifespan,
)


@app.middleware("http")
async def enforce_https(request: Request, call_next):
    if request.url.scheme != "https":
        return JSONResponse(status_code=400, content={"detail": "HTTPS is required."})
    response = await call_next(request)
    response.headers["Strict-Transport-Security"] = "max-age=31536000; includeSubDomains"
    return response


class MobileRequest(BaseModel):
    mobile: str = Field(min_length=10, max_length=16)


class OtpVerification(BaseModel):
    mobile: str = Field(min_length=10, max_length=16)
    code: str = Field(pattern=r"^\d{6}$")


class AppointmentRequest(BaseModel):
    doctor_id: int = Field(gt=0)
    starts_at: datetime
    reason: str = Field(default="", max_length=500)


def normalize_mobile(value: str) -> str:
    digits = "".join(char for char in value if char.isdigit())
    if len(digits) == 10:
        return "+91" + digits
    if len(digits) == 12 and digits.startswith("91"):
        return "+" + digits
    raise HTTPException(status_code=422, detail="Enter a valid Indian mobile number.")


def code_digest(mobile: str, code: str) -> str:
    return hmac.new(APP_SECRET, f"{mobile}:{code}".encode(), hashlib.sha256).hexdigest()


def encode_token(patient_id: int) -> str:
    now = int(time.time())
    return jwt.encode(
        {"sub": str(patient_id), "iat": now, "exp": now + TOKEN_TTL_SECONDS},
        APP_SECRET,
        algorithm="HS256",
    )


def decode_token(token: str) -> int:
    try:
        data = jwt.decode(
            token,
            APP_SECRET,
            algorithms=["HS256"],
            options={"require": ["exp", "iat", "sub"]},
        )
        return int(data["sub"])
    except (jwt.InvalidTokenError, KeyError, TypeError, ValueError):
        raise HTTPException(status_code=401, detail="Invalid or expired sign-in token.") from None


def current_patient(authorization: Annotated[str | None, Header()] = None) -> int:
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Sign-in required.")
    return decode_token(authorization.removeprefix("Bearer ").strip())


PatientId = Annotated[int, Depends(current_patient)]


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/auth/request-otp")
def request_otp(request: MobileRequest):
    mobile = normalize_mobile(request.mobile)
    if APP_ENV != "development":
        raise HTTPException(status_code=503, detail="SMS delivery is not configured for this server.")
    now = int(time.time())
    with connect_db() as db:
        previous = db.execute(
            "SELECT requested_at FROM otp_challenges WHERE mobile = ?", (mobile,)
        ).fetchone()
        if previous and now - previous["requested_at"] < 30:
            raise HTTPException(status_code=429, detail="Please wait before requesting another code.")

        code = f"{secrets.randbelow(1_000_000):06d}"
        db.execute(
            """INSERT INTO otp_challenges(mobile, code_hash, expires_at, attempts, requested_at)
               VALUES (?, ?, ?, 0, ?)
               ON CONFLICT(mobile) DO UPDATE SET code_hash=excluded.code_hash,
               expires_at=excluded.expires_at, attempts=0, requested_at=excluded.requested_at""",
            (mobile, code_digest(mobile, code), now + OTP_TTL_SECONDS, now),
        )

    if APP_ENV == "development":
        print(f"[development OTP] {mobile}: {code}", flush=True)
    return {"message": "If this number belongs to a patient, a sign-in code has been sent."}


@app.post("/auth/verify-otp")
def verify_otp(request: OtpVerification):
    mobile = normalize_mobile(request.mobile)
    invalid_code = False
    patient = None
    with connect_db() as db:
        challenge = db.execute(
            "SELECT * FROM otp_challenges WHERE mobile = ?", (mobile,)
        ).fetchone()
        if not challenge or challenge["expires_at"] < int(time.time()) or challenge["attempts"] >= 5:
            raise HTTPException(status_code=401, detail="Code is invalid or expired.")

        supplied_hash = code_digest(mobile, request.code)
        if not hmac.compare_digest(challenge["code_hash"], supplied_hash):
            db.execute("UPDATE otp_challenges SET attempts = attempts + 1 WHERE mobile = ?", (mobile,))
            invalid_code = True
        else:
            patient = db.execute("SELECT id, full_name FROM patients WHERE mobile = ?", (mobile,)).fetchone()
            db.execute("DELETE FROM otp_challenges WHERE mobile = ?", (mobile,))

    if invalid_code or not patient:
        raise HTTPException(status_code=401, detail="Code is invalid or expired.")

    return {"access_token": encode_token(patient["id"]), "token_type": "bearer", "patient": dict(patient)}


@app.get("/patient/me")
def get_patient(patient_id: PatientId):
    with connect_db() as db:
        patient = db.execute(
            "SELECT id, mobile, full_name, created_at FROM patients WHERE id = ?", (patient_id,)
        ).fetchone()
    if not patient:
        raise HTTPException(status_code=401, detail="Patient account not found.")
    return dict(patient)


@app.get("/patient/records")
def get_records(patient_id: PatientId):
    with connect_db() as db:
        records = db.execute(
            """SELECT id, record_type, title, details, recorded_at FROM medical_records
               WHERE patient_id = ? ORDER BY recorded_at DESC""",
            (patient_id,),
        ).fetchall()
    return [dict(record) for record in records]


@app.get("/doctors")
def get_doctors():
    with connect_db() as db:
        doctors = db.execute(
            "SELECT id, full_name, specialty FROM doctors WHERE active = 1 ORDER BY full_name"
        ).fetchall()
    return [dict(doctor) for doctor in doctors]


@app.post("/appointments", status_code=status.HTTP_201_CREATED)
def book_appointment(request: AppointmentRequest, patient_id: PatientId):
    if request.starts_at.tzinfo is None:
        raise HTTPException(status_code=422, detail="Appointment time must include a timezone.")
    starts_at = request.starts_at.astimezone(timezone.utc).isoformat()
    if datetime.fromisoformat(starts_at) <= datetime.now(timezone.utc):
        raise HTTPException(status_code=422, detail="Appointment time must be in the future.")
    with connect_db() as db:
        doctor = db.execute("SELECT id FROM doctors WHERE id = ? AND active = 1", (request.doctor_id,)).fetchone()
        if not doctor:
            raise HTTPException(status_code=404, detail="Doctor not found.")
        try:
            cursor = db.execute(
                "INSERT INTO appointments(patient_id, doctor_id, starts_at, reason) VALUES (?, ?, ?, ?)",
                (patient_id, request.doctor_id, starts_at, request.reason.strip()),
            )
        except sqlite3.IntegrityError:
            raise HTTPException(status_code=409, detail="That appointment slot is unavailable.") from None
        appointment = db.execute(
            """SELECT a.id, a.starts_at, a.reason, a.status, d.full_name AS doctor_name,
                      d.specialty FROM appointments a JOIN doctors d ON d.id = a.doctor_id
               WHERE a.id = ?""",
            (cursor.lastrowid,),
        ).fetchone()
    return dict(appointment)


@app.get("/appointments")
def get_appointments(patient_id: PatientId):
    with connect_db() as db:
        appointments = db.execute(
            """SELECT a.id, a.starts_at, a.reason, a.status, d.full_name AS doctor_name,
                      d.specialty FROM appointments a JOIN doctors d ON d.id = a.doctor_id
               WHERE a.patient_id = ? ORDER BY a.starts_at""",
            (patient_id,),
        ).fetchall()
    return [dict(appointment) for appointment in appointments]
