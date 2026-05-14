"""Sentra Backend — Security utilities: JWT, API key auth, password hashing."""

import hashlib
import secrets
from datetime import datetime, timedelta, timezone
from typing import Optional

from fastapi import Depends, Header, HTTPException, status
from jose import JWTError, jwt
from passlib.context import CryptContext

from app.core.config import settings

# --- Password / PIN hashing ---
pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")


def hash_pin(pin: str) -> str:
    """Hash a 6-digit PIN using bcrypt."""
    return pwd_context.hash(pin)


def verify_pin(plain_pin: str, hashed_pin: str) -> bool:
    """Verify a PIN against its bcrypt hash."""
    return pwd_context.verify(plain_pin, hashed_pin)


# --- SHA-256 helpers ---
def sha256_hash(value: str) -> str:
    """Produce a hex SHA-256 digest of a string."""
    return hashlib.sha256(value.encode("utf-8")).hexdigest()


# --- Token generation ---
def generate_dashboard_token() -> str:
    """Generate a cryptographically random 128-bit URL-safe token."""
    return secrets.token_urlsafe(16)


def generate_pin() -> str:
    """Generate a random 6-digit PIN."""
    return f"{secrets.randbelow(1000000):06d}"


# --- JWT ---
def create_jwt(data: dict, expires_delta: Optional[timedelta] = None) -> str:
    """Create a signed JWT with an expiration claim."""
    to_encode = data.copy()
    expire = datetime.now(timezone.utc) + (
        expires_delta or timedelta(hours=settings.JWT_EXPIRE_HOURS)
    )
    to_encode.update({"exp": expire})
    return jwt.encode(to_encode, settings.SECRET_KEY, algorithm=settings.JWT_ALGORITHM)


def decode_jwt(token: str) -> dict:
    """Decode and validate a JWT. Raises HTTPException on failure."""
    try:
        payload = jwt.decode(
            token, settings.SECRET_KEY, algorithms=[settings.JWT_ALGORITHM]
        )
        return payload
    except JWTError:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid or expired token",
        )


# --- FastAPI Dependencies ---
def verify_device_api_key(x_device_key: str = Header(...)) -> str:
    """Dependency: validate the X-Device-Key header matches our API key."""
    if x_device_key != settings.DEVICE_API_KEY:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid device API key",
        )
    return x_device_key


def get_dashboard_user(authorization: str = Header(...)) -> dict:
    """Dependency: extract and validate the Bearer JWT from Authorization header."""
    if not authorization.startswith("Bearer "):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Authorization header must be 'Bearer <token>'",
        )
    token = authorization[7:]
    return decode_jwt(token)
