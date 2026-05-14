"""Service layer — dashboard token validation, PIN auth, JWT issuance, and revocation."""

from datetime import datetime, timezone

from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import settings
from app.core.security import create_jwt, sha256_hash, verify_pin
from app.db.models import AlertEvent, DashboardToken


async def authenticate_dashboard(
    db: AsyncSession,
    raw_token: str,
    pin: str,
) -> dict:
    """
    Validate a dashboard token + PIN. Returns a JWT on success.
    Raises ValueError with a descriptive message on failure.
    """
    token_hash = sha256_hash(raw_token)

    result = await db.execute(
        select(DashboardToken).where(DashboardToken.token_hash == token_hash)
    )
    token = result.scalar_one_or_none()

    if not token:
        raise ValueError("Token not found")

    # Check expiry
    now = datetime.now(timezone.utc)
    if token.expires_at.replace(tzinfo=timezone.utc) < now:
        raise ValueError("Token expired")

    # Check revocation
    if token.revoked_at is not None:
        raise ValueError("Token revoked")

    # Check PIN attempts
    if token.pin_attempts >= settings.PIN_MAX_ATTEMPTS:
        raise ValueError("Token invalidated — too many wrong PIN attempts")

    # Verify PIN
    if not verify_pin(pin, token.pin_hash):
        token.pin_attempts += 1
        await db.flush()

        remaining = settings.PIN_MAX_ATTEMPTS - token.pin_attempts
        if remaining <= 0:
            raise ValueError("Token invalidated — too many wrong PIN attempts")
        raise ValueError(f"Wrong PIN — {remaining} attempts remaining")

    # Success — fetch the event to get device_id for the JWT scope
    event = await db.execute(
        select(AlertEvent).where(AlertEvent.event_id == token.event_id)
    )
    event = event.scalar_one()

    jwt_payload = {
        "sub": token.token_id,
        "device_id": event.device_id,
        "event_id": event.event_id,
        "contact_id": token.contact_id,
        "scope": "dashboard:read",
    }

    session_jwt = create_jwt(jwt_payload)
    return {"session_jwt": session_jwt}


async def revoke_token(db: AsyncSession, token_id: str) -> bool:
    """Revoke a dashboard token by setting revoked_at."""
    result = await db.execute(
        select(DashboardToken).where(DashboardToken.token_id == token_id)
    )
    token = result.scalar_one_or_none()

    if not token:
        raise ValueError("Token not found")

    if token.revoked_at is not None:
        return True  # Already revoked

    token.revoked_at = datetime.now(timezone.utc)
    await db.flush()
    return True
