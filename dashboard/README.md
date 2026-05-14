# Sentra

**Sentra** is an Android-based anti-theft and emergency response system designed to detect suspicious device access attempts, silently capture evidence, notify trusted contacts, and provide real-time device tracking through a secure web dashboard.

The project consists of three major components:

* Android Application (Kotlin + Jetpack)
* Backend API (Python FastAPI)
* Web Dashboard (React + TypeScript)

---

# Features

## Android Application

* Wrong password attempt detection
* Automatic theft trigger system
* Front camera image capture
* GPS location tracking
* SMS alerts to trusted contacts
* Offline event queue with retry support
* AES-256 encrypted local storage
* Device Admin integration
* WorkManager background processing

---

## Backend API

* Device registration system
* Secure event storage
* JWT-based dashboard authentication
* Dashboard session management
* Location tracking endpoints
* Secure media upload support
* Rate limiting and token revocation

---

## Web Dashboard

* Live device location tracking
* Interactive map visualization
* Captured photo viewer
* Device status monitoring
* PIN-protected access
* Mobile-friendly responsive design

---

# Tech Stack

| Layer          | Technology                                                |
| -------------- | --------------------------------------------------------- |
| Android        | Kotlin, Jetpack Compose, CameraX, Room, WorkManager, Hilt |
| Backend        | Python, FastAPI, SQLAlchemy, PostgreSQL                   |
| Dashboard      | React, TypeScript, Vite, Leaflet.js                       |
| Database       | PostgreSQL / Supabase                                     |
| Storage        | S3-Compatible Storage                                     |
| Authentication | JWT + Device API Keys                                     |

---

# Project Architecture

```text id="13rck1"
Android App
   ↓
FastAPI Backend
   ↓
PostgreSQL + Storage
   ↓
React Dashboard
```

---

# Core Workflow

1. User enters incorrect password multiple times.
2. DeviceAdminReceiver detects suspicious activity.
3. Sentra triggers:

   * Camera capture
   * GPS tracking
   * SMS alerts
4. Event data uploads to backend API.
5. Trusted contacts receive secure dashboard link.
6. Dashboard displays:

   * Live location
   * Captured photo
   * Device status

---

# Folder Structure

```text id="78kqw2"
sentra/
├── android/       # Android application
├── backend/       # FastAPI backend server
├── dashboard/     # React dashboard
└── docs/          # Documentation
```

---

# Backend Structure

```text id="bvxr22"
backend/
├── app/
│   ├── api/
│   ├── core/
│   ├── db/
│   ├── schemas/
│   └── services/
├── alembic/
└── requirements.txt
```

---

# Dashboard Structure

```text id="jlwmf4"
dashboard/
├── src/
│   ├── pages/
│   ├── components/
│   ├── hooks/
│   ├── services/
│   └── styles/
└── package.json
```

---

# Android Structure

```text id="lxxh7m"
android/
├── receiver/
├── service/
├── camera/
├── worker/
├── security/
├── data/
└── ui/
```

---

# Security Features

* AES-256-GCM encryption
* Android Keystore integration
* JWT authentication
* Secure PIN validation
* Token expiration and revocation
* Encrypted local storage
* Rate limiting on authentication endpoints

---

# MVP Functionalities

* Wrong password detection
* SMS alert system
* Photo capture
* GPS tracking
* Secure dashboard login
* Live location monitoring
* Event upload and synchronization

---

# API Endpoints

| Endpoint                 | Method | Description              |
| ------------------------ | ------ | ------------------------ |
| `/devices/register`      | POST   | Register device          |
| `/events`                | POST   | Upload alert event       |
| `/dashboard/auth`        | POST   | Dashboard authentication |
| `/devices/{id}/location` | GET    | Fetch latest location    |
| `/dashboard/revoke`      | DELETE | Revoke dashboard access  |

---

# Installation

## Backend

```bash
cd backend
pip install -r requirements.txt
uvicorn app.main:app --reload
```

---

## Dashboard

```bash
cd dashboard
npm install
npm run dev
```

---

## Android

```bash
Open the android/ folder in Android Studio
Build and run the application
```

---

# Development Roadmap

## Sprint 1

* Backend API
* Database setup
* Dashboard authentication

## Sprint 2

* Live map integration
* Android trigger logic
* Camera capture system

## Sprint 3

* SMS alerts
* Event synchronization
* Trusted contact management

## Sprint 4

* Optimization
* Testing
* Documentation

---

# Verification & Testing

* API testing using pytest
* Dashboard testing with browser automation
* Android build and lint verification
* End-to-end trigger testing
* GPS accuracy testing
* Dashboard performance testing

---

# Future Enhancements

* Real-time WebSocket tracking
* Push notifications
* Multi-device management
* Cloud backup support
* AI-based threat analysis
* Emergency siren mode
* Wearable integration

---

# Legal Notice

Certain features such as silent camera capture and deception-layer interfaces may have legal restrictions depending on jurisdiction. These features are gated and disabled in the MVP release until legal review is completed.

---

# License

This project is intended for educational and research purposes. Ensure compliance with local privacy and surveillance laws before deployment.
