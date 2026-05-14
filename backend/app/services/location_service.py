"""Service layer — location ping storage and retrieval."""

from datetime import datetime, timezone

from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.db.models import LocationPing


async def save_location_ping(
    db: AsyncSession,
    device_id: str,
    lat: float,
    lng: float,
    accuracy_m: float | None = None,
    source: str | None = None,
    battery_pct: int | None = None,
    connectivity: str | None = None,
) -> LocationPing:
    """Store a new location ping from a device."""
    ping = LocationPing(
        device_id=device_id,
        lat=lat,
        lng=lng,
        accuracy_m=accuracy_m,
        source=source,
        battery_pct=battery_pct,
        connectivity=connectivity,
        recorded_at=datetime.now(timezone.utc),
    )
    db.add(ping)
    await db.flush()
    return ping


async def get_latest_location(db: AsyncSession, device_id: str) -> LocationPing | None:
    """Get the most recent location ping for a device."""
    result = await db.execute(
        select(LocationPing)
        .where(LocationPing.device_id == device_id)
        .order_by(LocationPing.recorded_at.desc())
        .limit(1)
    )
    return result.scalar_one_or_none()
