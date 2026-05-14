"""Sentra Backend — Photo blob storage abstraction."""

import os
import uuid
import base64
import aiofiles

from app.core.config import settings


class StorageBackend:
    """Local filesystem storage for captured photos. Swap to S3/Supabase in production."""

    def __init__(self):
        self.base_path = settings.STORAGE_PATH
        os.makedirs(self.base_path, exist_ok=True)

    async def save_photo(self, photo_b64: str) -> str:
        """
        Save a base64-encoded JPEG photo to disk.
        Returns the blob key (filename) for retrieval.
        """
        blob_key = f"{uuid.uuid4().hex}.jpg"
        file_path = os.path.join(self.base_path, blob_key)

        photo_bytes = base64.b64decode(photo_b64)
        async with aiofiles.open(file_path, "wb") as f:
            await f.write(photo_bytes)

        return blob_key

    async def get_photo(self, blob_key: str) -> bytes:
        """Read a photo from disk by its blob key."""
        file_path = os.path.join(self.base_path, blob_key)
        if not os.path.exists(file_path):
            raise FileNotFoundError(f"Photo not found: {blob_key}")

        async with aiofiles.open(file_path, "rb") as f:
            return await f.read()

    def get_photo_path(self, blob_key: str) -> str:
        """Get the filesystem path for a photo blob key."""
        return os.path.join(self.base_path, blob_key)


storage = StorageBackend()
