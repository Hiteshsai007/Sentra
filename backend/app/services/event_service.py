"""Service layer — alert event processing, photo storage, and dashboard token fan-out."""

from datetime import datetime, timedelta, timezone

from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import settings
from app.core.security import generate_dashboard_token, generate_pin, hash_pin, sha256_hash
from app.core.storage import storage
from app.db.models import AlertEvent, DashboardToken, TrustedContact


async def create_event(
    db: AsyncSession,
    device_id: str,
    trigger_type: str,
    triggered_at: datetime,
    photo_b64: str | None = None,
    lat: float | None = None,
    lng: float | None = None,
    accuracy_m: float | None = None,
    location_source: str | None = None,
) -> tuple[AlertEvent, list[dict]]:
    """
    Create an alert event, save photo, and fan out dashboard tokens to all verified contacts.
    Returns the event and a list of dicts with {url, pin, contact_phone} for SMS delivery.
    """
    # Save photo if provided
    photo_blob_key = None
    if photo_b64:
        photo_blob_key = await storage.save_photo(photo_b64)

    # Create the event
    event = AlertEvent(
        device_id=device_id,
        trigger_type=trigger_type,
        triggered_at=triggered_at,
        photo_blob_key=photo_blob_key,
        location_lat=lat,
        location_lng=lng,
        location_accuracy_m=accuracy_m,
        location_source=location_source,
    )
    db.add(event)
    await db.flush()

    # Fan out dashboard tokens to all verified, non-revoked contacts for this device
    result = await db.execute(
        select(TrustedContact).where(
            TrustedContact.device_id == device_id,
            TrustedContact.verified == True,
            TrustedContact.revoked_at == None,
        )
    )
    contacts = result.scalars().all()

    dashboard_info = []
    sms_count = 0

    for contact in contacts:
        raw_token = generate_dashboard_token()
        pin = generate_pin()

        token = DashboardToken(
            event_id=event.event_id,
            contact_id=contact.contact_id,
            token_hash=sha256_hash(raw_token),
            pin_hash=hash_pin(pin),
            expires_at=datetime.now(timezone.utc) + timedelta(hours=settings.DASHBOARD_TOKEN_EXPIRE_HOURS),
        )
        db.add(token)
        sms_count += 1

        dashboard_info.append({
            "url": f"https://sentra.app/d/{raw_token}",
            "pin": pin,
            "contact_phone": contact.phone_e164,
            "contact_id": contact.contact_id,
        })

    event.sms_sent_count = sms_count
    await db.flush()

    return event, dashboard_info
