"""Pydantic schemas for device registration."""

from pydantic import BaseModel, Field


class DeviceRegisterRequest(BaseModel):
    oem: str = Field(..., min_length=1, max_length=50, examples=["google"])
    android_version: int = Field(..., ge=29, le=99, examples=[34])
    fcm_token: str | None = Field(None, max_length=255)


class DeviceRegisterResponse(BaseModel):
    device_id: str
    armed: bool
