"""Service layer — device registration and management."""

from datetime import datetime, timezone

from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.db.models import Device


async def register_device(
    db: AsyncSession,
    oem: str,
    android_version: int,
    fcm_token: str | None = None,
) -> Device:
    """Register a new device or update FCM token on re-install."""
    # For MVP, create a new device each time. In production, upsert by owner_account_hash.
    device = Device(
        oem=oem.lower(),
        android_version=android_version,
        fcm_token=fcm_token,
        armed=True,
        last_seen_at=datetime.now(timezone.utc),
    )
    db.add(device)
    await db.flush()
    return device


async def get_device(db: AsyncSession, device_id: str) -> Device | None:
    """Fetch a device by its ID."""
    result = await db.execute(select(Device).where(Device.device_id == device_id))
    return result.scalar_one_or_none()


async def update_last_seen(db: AsyncSession, device_id: str) -> None:
    """Update the last_seen_at timestamp for a device."""
    device = await get_device(db, device_id)
    if device:
        device.last_seen_at = datetime.now(timezone.utc)
        await db.flush()
