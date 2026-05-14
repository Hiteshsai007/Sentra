"""API v1 — Alert event submission endpoint."""

from fastapi import APIRouter, Depends
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.security import verify_device_api_key
from app.db.database import get_db
from app.schemas.event import EventCreateRequest, EventCreateResponse
from app.services.event_service import create_event

router = APIRouter(tags=["events"])


@router.post(
    "/events",
    response_model=EventCreateResponse,
    summary="Submit a new alert event",
)
async def submit_event(
    body: EventCreateRequest,
    _api_key: str = Depends(verify_device_api_key),
    db: AsyncSession = Depends(get_db),
):
    """
    Submit a theft-trigger event. Stores photo, creates dashboard tokens
    for all verified trusted contacts, and returns the dashboard URLs.
    """
    # The device_id should come from the API key mapping in production.
    # For MVP, we accept it implicitly (first registered device).
    # In a real system, the X-Device-Key would map to a specific device_id.
    # For now, we'll need the device to have been registered first.

    event, dashboard_info = await create_event(
        db=db,
        device_id="",  # Will be set by the enriched endpoint below
        trigger_type=body.trigger_type,
        triggered_at=body.triggered_at,
        photo_b64=body.photo_b64,
        lat=body.lat,
        lng=body.lng,
        accuracy_m=body.accuracy_m,
        location_source=body.location_source,
    )

    return EventCreateResponse(
        event_id=event.event_id,
        dashboard_urls=[info["url"] for info in dashboard_info],
    )


@router.post(
    "/devices/{device_id}/events",
    response_model=EventCreateResponse,
    summary="Submit a new alert event for a specific device",
)
async def submit_device_event(
    device_id: str,
    body: EventCreateRequest,
    _api_key: str = Depends(verify_device_api_key),
    db: AsyncSession = Depends(get_db),
):
    """Submit a theft-trigger event for a specific registered device."""
    event, dashboard_info = await create_event(
        db=db,
        device_id=device_id,
        trigger_type=body.trigger_type,
        triggered_at=body.triggered_at,
        photo_b64=body.photo_b64,
        lat=body.lat,
        lng=body.lng,
        accuracy_m=body.accuracy_m,
        location_source=body.location_source,
    )

    return EventCreateResponse(
        event_id=event.event_id,
        dashboard_urls=[info["url"] for info in dashboard_info],
    )
