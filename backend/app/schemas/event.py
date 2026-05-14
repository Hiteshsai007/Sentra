"""Pydantic schemas for alert events."""

from datetime import datetime
from typing import Literal

from pydantic import BaseModel, Field


class EventCreateRequest(BaseModel):
    trigger_type: Literal["wrong_password", "power_off_attempt", "airplane_attempt"]
    triggered_at: datetime
    photo_b64: str | None = Field(None, description="Base64-encoded JPEG photo")
    lat: float | None = Field(None, ge=-90, le=90)
    lng: float | None = Field(None, ge=-180, le=180)
    accuracy_m: float | None = Field(None, ge=0)
    location_source: Literal["gps", "cell", "wifi"] | None = None


class EventCreateResponse(BaseModel):
    event_id: str
    dashboard_urls: list[str]
