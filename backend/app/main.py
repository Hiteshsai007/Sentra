"""Sentra Backend — FastAPI application entry point."""

from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse
from fastapi.staticfiles import StaticFiles

from app.api.v1 import dashboard, devices, events, location, contacts, photos
from app.core.config import settings
from app.core.storage import storage
from app.db.database import init_db


@asynccontextmanager
async def lifespan(app: FastAPI):
    """Startup: create tables. Shutdown: cleanup."""
    await init_db()
    yield


app = FastAPI(
    title="Sentra API",
    description="Anti-theft device protection API — evidence capture, alerts, and real-time tracking.",
    version="1.0.0",
    lifespan=lifespan,
    docs_url="/docs",
    redoc_url="/redoc",
)

# CORS — allow dashboard origin
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_origins_list,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Mount all v1 routers under /v1 prefix
app.include_router(devices.router, prefix="/v1")
app.include_router(events.router, prefix="/v1")
app.include_router(dashboard.router, prefix="/v1")
app.include_router(location.router, prefix="/v1")
app.include_router(contacts.router, prefix="/v1")
app.include_router(photos.router, prefix="/v1")


@app.get("/", tags=["health"])
async def root():
    """Health check endpoint."""
    return {
        "service": "Sentra API",
        "version": "1.0.0",
        "status": "operational",
    }


@app.get("/v1/photos/{blob_key}", tags=["photos"])
async def get_photo(blob_key: str):
    """Serve a captured photo by its blob key. In production, use signed URLs."""
    try:
        path = storage.get_photo_path(blob_key)
        return FileResponse(path, media_type="image/jpeg")
    except FileNotFoundError:
        return {"error": "Photo not found"}
