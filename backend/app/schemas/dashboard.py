"""Pydantic schemas for dashboard auth and token management."""

from pydantic import BaseModel, Field


class DashboardAuthRequest(BaseModel):
    token: str = Field(..., min_length=1)
    pin: str = Field(..., min_length=6, max_length=6, pattern=r"^\d{6}$")


class DashboardAuthResponse(BaseModel):
    session_jwt: str


class DashboardRevokeRequest(BaseModel):
    token_id: str


class DashboardRevokeResponse(BaseModel):
    revoked: bool
