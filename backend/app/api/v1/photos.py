"""API v1 — Photo upload and serving endpoints."""

import os
import uuid

from fastapi import APIRouter, Depends, File, HTTPException, UploadFile, status
from fastapi.responses import FileResponse
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import settings
from app.core.security import verify_device_api_key
from app.db.database import get_db

router = APIRouter(tags=["photos"])


@router.post(
    "/events/{event_id}/photos",
    summary="Upload a captured photo for an event",
    status_code=status.HTTP_201_CREATED,
)
async def upload_photo(
    event_id: str,
    photo: UploadFile = File(...),
    _api_key: str = Depends(verify_device_api_key),
):
    """Upload a JPEG photo captured during a theft event."""
    # Save photo to storage
    blob_key = f"{uuid.uuid4().hex}.jpg"
    file_path = os.path.join(settings.STORAGE_PATH, blob_key)

    os.makedirs(settings.STORAGE_PATH, exist_ok=True)

    contents = await photo.read()
    with open(file_path, "wb") as f:
        f.write(contents)

    return {"blob_key": blob_key, "event_id": event_id, "size_bytes": len(contents)}


@router.get(
    "/photos/{blob_key}",
    summary="View a captured photo",
)
async def get_photo(blob_key: str):
    """
    Serve a captured photo by blob key.
    This endpoint is intentionally PUBLIC so trusted contacts
    can view evidence photos via the SMS link.
    """
    # Sanitize blob_key to prevent path traversal
    safe_key = os.path.basename(blob_key)
    file_path = os.path.join(settings.STORAGE_PATH, safe_key)

    if not os.path.exists(file_path):
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Photo not found",
        )

    return FileResponse(
        path=file_path,
        media_type="image/jpeg",
        filename=safe_key,
    )
