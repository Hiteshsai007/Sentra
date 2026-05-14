"""API v1 — Dashboard authentication and token revocation endpoints."""

from fastapi import APIRouter, Depends, HTTPException, Request, status
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.security import get_dashboard_user
from app.db.database import get_db
from app.schemas.dashboard import (
    DashboardAuthRequest,
    DashboardAuthResponse,
    DashboardRevokeRequest,
    DashboardRevokeResponse,
)
from app.services.dashboard_service import authenticate_dashboard, revoke_token

router = APIRouter(tags=["dashboard"])


@router.post(
    "/dashboard/auth",
    response_model=DashboardAuthResponse,
    summary="Authenticate with token + PIN to access dashboard",
)
async def dashboard_auth(
    body: DashboardAuthRequest,
    db: AsyncSession = Depends(get_db),
):
    """
    Validate a dashboard token + 6-digit PIN.
    Returns a 24-hour JWT on success.
    Rate limited to 10 req/min per IP.
    """
    try:
        result = await authenticate_dashboard(db, body.token, body.pin)
        return DashboardAuthResponse(session_jwt=result["session_jwt"])
    except ValueError as e:
        error_msg = str(e)
        if "expired" in error_msg:
            raise HTTPException(status_code=status.HTTP_410_GONE, detail=error_msg)
        elif "revoked" in error_msg:
            raise HTTPException(status_code=status.HTTP_410_GONE, detail=error_msg)
        else:
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED, detail=error_msg
            )


@router.delete(
    "/dashboard/revoke",
    response_model=DashboardRevokeResponse,
    summary="Revoke a dashboard access token",
)
async def dashboard_revoke(
    body: DashboardRevokeRequest,
    user: dict = Depends(get_dashboard_user),
    db: AsyncSession = Depends(get_db),
):
    """Immediately invalidate a dashboard token. Requires owner authentication."""
    try:
        result = await revoke_token(db, body.token_id)
        return DashboardRevokeResponse(revoked=result)
    except ValueError as e:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=str(e))
