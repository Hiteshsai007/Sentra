"""Sentra Backend — SQLAlchemy ORM models matching the PRD data schema."""

import uuid
from datetime import datetime, timezone

from sqlalchemy import Boolean, DateTime, Enum, Float, ForeignKey, Integer, String
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.db.database import Base


def utcnow():
    return datetime.now(timezone.utc)


def gen_uuid():
    return uuid.uuid4().hex


class Device(Base):
    """A registered Sentra-protected device."""
    __tablename__ = "devices"

    device_id: Mapped[str] = mapped_column(String(32), primary_key=True, default=gen_uuid)
    owner_account_hash: Mapped[str] = mapped_column(String(64), nullable=False, default="")
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=utcnow)
    last_seen_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    armed: Mapped[bool] = mapped_column(Boolean, default=True)
    fcm_token: Mapped[str | None] = mapped_column(String(255), nullable=True)
    oem: Mapped[str] = mapped_column(String(50), nullable=False)
    android_version: Mapped[int] = mapped_column(Integer, nullable=False)

    # Relationships
    trusted_contacts = relationship("TrustedContact", back_populates="device", cascade="all, delete-orphan")
    alert_events = relationship("AlertEvent", back_populates="device", cascade="all, delete-orphan")


class TrustedContact(Base):
    """A verified emergency contact who receives SMS alerts."""
    __tablename__ = "trusted_contacts"

    contact_id: Mapped[str] = mapped_column(String(32), primary_key=True, default=gen_uuid)
    device_id: Mapped[str] = mapped_column(String(32), ForeignKey("devices.device_id"), nullable=False)
    phone_e164: Mapped[str] = mapped_column(String(20), nullable=False)  # Encrypted in production
    phone_hash: Mapped[str] = mapped_column(String(64), nullable=False)
    verified: Mapped[bool] = mapped_column(Boolean, default=False)
    verified_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)
    revoked_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)

    # Relationships
    device = relationship("Device", back_populates="trusted_contacts")
    dashboard_tokens = relationship("DashboardToken", back_populates="contact", cascade="all, delete-orphan")


class AlertEvent(Base):
    """A theft-trigger event with captured evidence."""
    __tablename__ = "alert_events"

    event_id: Mapped[str] = mapped_column(String(32), primary_key=True, default=gen_uuid)
    device_id: Mapped[str] = mapped_column(String(32), ForeignKey("devices.device_id"), nullable=False)
    trigger_type: Mapped[str] = mapped_column(
        Enum("wrong_password", "power_off_attempt", "airplane_attempt", name="trigger_type_enum"),
        nullable=False,
    )
    triggered_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), nullable=False)
    photo_blob_key: Mapped[str | None] = mapped_column(String(100), nullable=True)
    location_lat: Mapped[float | None] = mapped_column(Float, nullable=True)
    location_lng: Mapped[float | None] = mapped_column(Float, nullable=True)
    location_accuracy_m: Mapped[float | None] = mapped_column(Float, nullable=True)
    location_source: Mapped[str | None] = mapped_column(
        Enum("gps", "cell", "wifi", name="location_source_enum"),
        nullable=True,
    )
    sms_sent_count: Mapped[int] = mapped_column(Integer, default=0)
    delivery_ms: Mapped[int | None] = mapped_column(Integer, nullable=True)

    # Relationships
    device = relationship("Device", back_populates="alert_events")
    dashboard_tokens = relationship("DashboardToken", back_populates="event", cascade="all, delete-orphan")


class DashboardToken(Base):
    """A time-limited access token for a trusted contact to view the tracking dashboard."""
    __tablename__ = "dashboard_tokens"

    token_id: Mapped[str] = mapped_column(String(32), primary_key=True, default=gen_uuid)
    event_id: Mapped[str] = mapped_column(String(32), ForeignKey("alert_events.event_id"), nullable=False)
    contact_id: Mapped[str] = mapped_column(String(32), ForeignKey("trusted_contacts.contact_id"), nullable=False)
    token_hash: Mapped[str] = mapped_column(String(64), nullable=False)
    pin_hash: Mapped[str] = mapped_column(String(128), nullable=False)
    pin_attempts: Mapped[int] = mapped_column(Integer, default=0)
    issued_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=utcnow)
    expires_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), nullable=False)
    revoked_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True), nullable=True)

    # Relationships
    event = relationship("AlertEvent", back_populates="dashboard_tokens")
    contact = relationship("TrustedContact", back_populates="dashboard_tokens")


class LocationPing(Base):
    """Continuous location updates from a device post-trigger."""
    __tablename__ = "location_pings"

    ping_id: Mapped[str] = mapped_column(String(32), primary_key=True, default=gen_uuid)
    device_id: Mapped[str] = mapped_column(String(32), ForeignKey("devices.device_id"), nullable=False)
    lat: Mapped[float] = mapped_column(Float, nullable=False)
    lng: Mapped[float] = mapped_column(Float, nullable=False)
    accuracy_m: Mapped[float | None] = mapped_column(Float, nullable=True)
    source: Mapped[str | None] = mapped_column(String(10), nullable=True)
    battery_pct: Mapped[int | None] = mapped_column(Integer, nullable=True)
    connectivity: Mapped[str | None] = mapped_column(String(20), nullable=True)
    recorded_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=utcnow)
