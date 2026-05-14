"""Pydantic schemas for location data."""

from datetime import datetime
from typing import Optional

from pydantic import BaseModel, Field


class LocationResponse(BaseModel):
    lat: float
    lng: float
    accuracy_m: float | None = None
    source: str | None = None
    battery_pct: int | None = None
    connectivity: str | None = None
    recorded_at: datetime


class LocationPingRequest(BaseModel):
    """Sent by the Android device to update its position."""
    lat: float = Field(..., ge=-90, le=90)
    lng: float = Field(..., ge=-180, le=180)
    accuracy_m: float | None = Field(None, ge=0)
    source: str | None = None
    battery_pct: int | None = Field(None, ge=0, le=100)
    connectivity: str | None = None
