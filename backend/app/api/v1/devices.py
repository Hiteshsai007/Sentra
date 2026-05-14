"""API v1 — Device registration endpoint."""

from fastapi import APIRouter, Depends
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.security import verify_device_api_key
from app.db.database import get_db
from app.schemas.device import DeviceRegisterRequest, DeviceRegisterResponse
from app.services.device_service import register_device

router = APIRouter(tags=["devices"])


@router.post(
    "/devices/register",
    response_model=DeviceRegisterResponse,
    summary="Register a device or refresh FCM token",
)
async def register(
    body: DeviceRegisterRequest,
    _api_key: str = Depends(verify_device_api_key),
    db: AsyncSession = Depends(get_db),
):
    """Register a new Sentra-protected device. Returns device_id and armed status."""
    device = await register_device(
        db=db,
        oem=body.oem,
        android_version=body.android_version,
        fcm_token=body.fcm_token,
    )
    return DeviceRegisterResponse(device_id=device.device_id, armed=device.armed)
