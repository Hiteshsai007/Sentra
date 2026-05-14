"""Sentra Backend — Core configuration loaded from environment variables."""

from pydantic_settings import BaseSettings
from typing import List


class Settings(BaseSettings):
    # Database
    DATABASE_URL: str = "sqlite+aiosqlite:///./sentra.db"

    # Security
    SECRET_KEY: str = "change-me"
    DEVICE_API_KEY: str = "change-me"
    JWT_ALGORITHM: str = "HS256"
    JWT_EXPIRE_HOURS: int = 24
    DASHBOARD_TOKEN_EXPIRE_HOURS: int = 72
    PIN_MAX_ATTEMPTS: int = 3

    # Twilio SMS
    TWILIO_ACCOUNT_SID: str = ""
    TWILIO_AUTH_TOKEN: str = ""
    TWILIO_FROM_NUMBER: str = ""  # E.164 format, e.g. "+1234567890"
    OTP_EXPIRE_MINUTES: int = 10

    # Storage
    STORAGE_PATH: str = "./storage/photos"

    # CORS
    CORS_ORIGINS: str = "http://localhost:5173,http://localhost:3000"

    @property
    def cors_origins_list(self) -> List[str]:
        return [origin.strip() for origin in self.CORS_ORIGINS.split(",")]

    class Config:
        env_file = ".env"
        env_file_encoding = "utf-8"


settings = Settings()
