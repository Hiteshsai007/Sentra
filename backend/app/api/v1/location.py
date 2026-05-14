"""API v1 — Location tracking endpoints."""

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.security import get_dashboard_user, verify_device_api_key
from app.db.database import get_db
from app.schemas.location import LocationPingRequest, LocationResponse
from app.services.location_service import get_latest_location, save_location_ping

router = APIRouter(tags=["location"])


@router.get(
    "/devices/{device_id}/location",
    response_model=LocationResponse,
    summary="Get latest device location",
)
async def get_device_location(
    device_id: str,
    user: dict = Depends(get_dashboard_user),
    db: AsyncSession = Depends(get_db),
):
    """
    Return the latest location ping for a device.
    Called by the dashboard every 60 seconds.
    Requires a valid dashboard JWT.
    """
    # Verify the JWT grants access to this specific device
    if user.get("device_id") != device_id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="JWT does not grant access to this device",
        )

    ping = await get_latest_location(db, device_id)
    if not ping:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="No location data available for this device",
        )

    return LocationResponse(
        lat=ping.lat,
        lng=ping.lng,
        accuracy_m=ping.accuracy_m,
        source=ping.source,
        battery_pct=ping.battery_pct,
        connectivity=ping.connectivity,
        recorded_at=ping.recorded_at,
    )


@router.post(
    "/devices/{device_id}/location",
    summary="Submit a location ping from the device",
    status_code=status.HTTP_201_CREATED,
)
async def post_device_location(
    device_id: str,
    body: LocationPingRequest,
    _api_key: str = Depends(verify_device_api_key),
    db: AsyncSession = Depends(get_db),
):
    """Submit a location update from the Android device. Uses device API key auth."""
    ping = await save_location_ping(
        db=db,
        device_id=device_id,
        lat=body.lat,
        lng=body.lng,
        accuracy_m=body.accuracy_m,
        source=body.source,
        battery_pct=body.battery_pct,
        connectivity=body.connectivity,
    )
    return {"ping_id": ping.ping_id, "recorded_at": ping.recorded_at.isoformat()}
