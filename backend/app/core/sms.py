"""Sentra Backend — SMS service using Twilio.

Sends OTP codes for contact verification and alert notifications
with dashboard URLs + PINs to trusted contacts.
"""

import logging
from typing import Optional

from twilio.rest import Client
from twilio.base.exceptions import TwilioRestException

from app.core.config import settings

logger = logging.getLogger(__name__)


class SMSService:
    """Twilio-backed SMS delivery service."""

    def __init__(self):
        self._client: Optional[Client] = None

    @property
    def client(self) -> Client:
        """Lazy-init the Twilio client so import doesn't fail without creds."""
        if self._client is None:
            if not settings.TWILIO_ACCOUNT_SID or not settings.TWILIO_AUTH_TOKEN:
                raise RuntimeError(
                    "Twilio credentials not configured. "
                    "Set TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN, and TWILIO_FROM_NUMBER in .env"
                )
            self._client = Client(settings.TWILIO_ACCOUNT_SID, settings.TWILIO_AUTH_TOKEN)
        return self._client

    async def send_otp(self, to_phone: str, otp: str) -> bool:
        """
        Send a 6-digit OTP to a phone number for contact verification.
        Returns True on success, False on failure.
        """
        body = (
            f"🔐 Sentra Verification Code: {otp}\n\n"
            f"Use this code to verify your phone as a trusted contact. "
            f"This code expires in 10 minutes. Do not share it."
        )
        return await self._send(to_phone, body)

    async def send_alert(
        self,
        to_phone: str,
        dashboard_url: str,
        pin: str,
        trigger_type: str,
    ) -> bool:
        """
        Send a theft alert SMS with the dashboard link and PIN.
        Returns True on success, False on failure.
        """
        trigger_labels = {
            "wrong_password": "Wrong password attempt",
            "power_off_attempt": "Power-off attempt",
            "airplane_attempt": "Airplane mode attempt",
        }
        trigger_label = trigger_labels.get(trigger_type, trigger_type)

        body = (
            f"🚨 SENTRA THEFT ALERT\n\n"
            f"Trigger: {trigger_label}\n\n"
            f"Track the device live:\n{dashboard_url}\n\n"
            f"PIN: {pin}\n\n"
            f"This link expires in {settings.DASHBOARD_TOKEN_EXPIRE_HOURS}h. "
            f"Do not share this PIN."
        )
        return await self._send(to_phone, body)

    async def _send(self, to_phone: str, body: str) -> bool:
        """Send an SMS via Twilio. Returns True on success."""
        try:
            message = self.client.messages.create(
                body=body,
                from_=settings.TWILIO_FROM_NUMBER,
                to=to_phone,
            )
            logger.info(
                "SMS sent successfully — SID: %s, To: %s, Status: %s",
                message.sid,
                to_phone,
                message.status,
            )
            return True
        except TwilioRestException as e:
            logger.error("Twilio SMS failed — To: %s, Error: %s", to_phone, str(e))
            return False
        except Exception as e:
            logger.error("SMS send error — To: %s, Error: %s", to_phone, str(e))
            return False


# Module-level singleton
sms_service = SMSService()
