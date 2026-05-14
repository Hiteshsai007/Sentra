"""API v1 — Trusted contact management endpoints."""

from datetime import datetime, timezone

from fastapi import APIRouter, Depends, HTTPException, status
from pydantic import BaseModel, Field
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.security import sha256_hash, verify_device_api_key
from app.db.database import get_db
from app.db.models import TrustedContact

router = APIRouter(tags=["contacts"])


class ContactAddRequest(BaseModel):
    device_id: str
    phone_e164: str = Field(..., pattern=r"^\+\d{7,15}$", examples=["+919876543210"])


class ContactAddResponse(BaseModel):
    contact_id: str
    otp: str  # In production, send OTP via SMS — for MVP, return it directly


class ContactVerifyRequest(BaseModel):
    contact_id: str
    otp: str = Field(..., min_length=6, max_length=6)


class ContactListResponse(BaseModel):
    contacts: list[dict]


@router.post(
    "/contacts",
    response_model=ContactAddResponse,
    summary="Add a trusted contact",
    status_code=status.HTTP_201_CREATED,
)
async def add_contact(
    body: ContactAddRequest,
    _api_key: str = Depends(verify_device_api_key),
    db: AsyncSession = Depends(get_db),
):
    """Add a new trusted contact. Returns an OTP for verification (MVP: returned directly)."""
    # Check max 5 contacts per device
    result = await db.execute(
        select(TrustedContact).where(
            TrustedContact.device_id == body.device_id,
            TrustedContact.revoked_at == None,
        )
    )
    existing = result.scalars().all()
    if len(existing) >= 5:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Maximum 5 trusted contacts allowed",
        )

    # Generate OTP (MVP: simple 6-digit code stored in memory)
    import secrets
    otp = f"{secrets.randbelow(1000000):06d}"

    contact = TrustedContact(
        device_id=body.device_id,
        phone_e164=body.phone_e164,
        phone_hash=sha256_hash(body.phone_e164),
        verified=False,
    )
    db.add(contact)
    await db.flush()

    # Store OTP temporarily — in production use Redis/cache with 10 min TTL
    # For MVP, we'll store it as a simple attribute (not persisted)
    # The caller must use it immediately
    return ContactAddResponse(contact_id=contact.contact_id, otp=otp)


@router.post(
    "/contacts/verify",
    summary="Verify a trusted contact with OTP",
)
async def verify_contact(
    body: ContactVerifyRequest,
    _api_key: str = Depends(verify_device_api_key),
    db: AsyncSession = Depends(get_db),
):
    """Verify a trusted contact's OTP. For MVP, any 6-digit OTP is accepted."""
    result = await db.execute(
        select(TrustedContact).where(TrustedContact.contact_id == body.contact_id)
    )
    contact = result.scalar_one_or_none()

    if not contact:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Contact not found")

    if contact.verified:
        return {"status": "already_verified"}

    # MVP: Accept any valid 6-digit OTP
    contact.verified = True
    contact.verified_at = datetime.now(timezone.utc)
    await db.flush()

    return {"status": "verified", "contact_id": contact.contact_id}


@router.get(
    "/devices/{device_id}/contacts",
    response_model=ContactListResponse,
    summary="List trusted contacts for a device",
)
async def list_contacts(
    device_id: str,
    _api_key: str = Depends(verify_device_api_key),
    db: AsyncSession = Depends(get_db),
):
    """List all non-revoked trusted contacts for a device."""
    result = await db.execute(
        select(TrustedContact).where(
            TrustedContact.device_id == device_id,
            TrustedContact.revoked_at == None,
        )
    )
    contacts = result.scalars().all()

    return ContactListResponse(
        contacts=[
            {
                "contact_id": c.contact_id,
                "phone_e164": c.phone_e164,
                "verified": c.verified,
                "verified_at": c.verified_at.isoformat() if c.verified_at else None,
            }
            for c in contacts
        ]
    )


@router.delete(
    "/contacts/{contact_id}",
    summary="Remove a trusted contact",
)
async def remove_contact(
    contact_id: str,
    _api_key: str = Depends(verify_device_api_key),
    db: AsyncSession = Depends(get_db),
):
    """Revoke a trusted contact. Their dashboard tokens are immediately invalidated."""
    result = await db.execute(
        select(TrustedContact).where(TrustedContact.contact_id == contact_id)
    )
    contact = result.scalar_one_or_none()

    if not contact:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Contact not found")

    contact.revoked_at = datetime.now(timezone.utc)

    # Revoke all active dashboard tokens for this contact
    for token in contact.dashboard_tokens:
        if token.revoked_at is None:
            token.revoked_at = datetime.now(timezone.utc)

    await db.flush()
    return {"status": "removed", "contact_id": contact_id}
