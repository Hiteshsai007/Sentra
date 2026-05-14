const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8000/v1';

export async function authenticateDashboard(token: string, pin: string): Promise<string> {
  const res = await fetch(`${API_BASE}/dashboard/auth`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ token, pin }),
  });

  if (res.status === 401) {
    const data = await res.json();
    throw new Error(data.detail || 'Wrong PIN');
  }
  if (res.status === 410) {
    throw new Error('This link has expired or been revoked');
  }
  if (!res.ok) {
    throw new Error('Authentication failed');
  }

  const data = await res.json();
  return data.session_jwt;
}

export interface LocationData {
  lat: number;
  lng: number;
  accuracy_m: number | null;
  source: string | null;
  battery_pct: number | null;
  connectivity: string | null;
  recorded_at: string;
}

export async function fetchLocation(deviceId: string, jwt: string): Promise<LocationData> {
  const res = await fetch(`${API_BASE}/devices/${deviceId}/location`, {
    headers: { 'Authorization': `Bearer ${jwt}` },
  });

  if (res.status === 401) {
    throw new Error('Session expired');
  }
  if (res.status === 404) {
    throw new Error('No location data available');
  }
  if (!res.ok) {
    throw new Error('Failed to fetch location');
  }

  return res.json();
}

export async function getPhotoUrl(blobKey: string): Promise<string> {
  return `${API_BASE}/photos/${blobKey}`;
}
