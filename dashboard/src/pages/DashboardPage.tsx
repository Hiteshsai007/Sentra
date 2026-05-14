import { useState, useEffect, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import LiveMap from '../components/LiveMap'
import DeviceStatus from '../components/DeviceStatus'
import PhotoViewer from '../components/PhotoViewer'
import Header from '../components/Header'
import { fetchLocation } from '../services/api'
import type { LocationData } from '../services/api'

export default function DashboardPage() {
  const navigate = useNavigate()
  const [location, setLocation] = useState<LocationData | null>(null)
  const [locationHistory, setLocationHistory] = useState<LocationData[]>([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [lastUpdate, setLastUpdate] = useState<Date | null>(null)

  const jwt = sessionStorage.getItem('sentra_jwt')
  const deviceId = sessionStorage.getItem('sentra_device_id')
  const eventId = sessionStorage.getItem('sentra_event_id')

  const pollLocation = useCallback(async () => {
    if (!jwt || !deviceId) return

    try {
      const data = await fetchLocation(deviceId, jwt)
      setLocation(data)
      setLocationHistory(prev => {
        const isDuplicate = prev.some(p => p.recorded_at === data.recorded_at)
        if (isDuplicate) return prev
        return [...prev.slice(-50), data] // Keep last 50 points
      })
      setLastUpdate(new Date())
      setError('')
    } catch (err: any) {
      if (err.message === 'Session expired') {
        sessionStorage.clear()
        navigate('/d/expired')
        return
      }
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }, [jwt, deviceId, navigate])

  useEffect(() => {
    if (!jwt || !deviceId) {
      navigate('/d/demo')
      return
    }

    pollLocation()
    const interval = setInterval(pollLocation, 60000) // Poll every 60s
    return () => clearInterval(interval)
  }, [jwt, deviceId, navigate, pollLocation])

  // Demo mode — show mock data if no real session
  useEffect(() => {
    if (!jwt || !deviceId) {
      setLocation({
        lat: 12.9716,
        lng: 77.5946,
        accuracy_m: 12.5,
        source: 'gps',
        battery_pct: 41,
        connectivity: 'wifi',
        recorded_at: new Date().toISOString(),
      })
      setLoading(false)
    }
  }, [jwt, deviceId])

  return (
    <div style={styles.container}>
      <Header lastUpdate={lastUpdate} />

      <main style={styles.main}>
        {/* Map — takes most of the screen */}
        <div style={styles.mapSection}>
          <LiveMap
            location={location}
            locationHistory={locationHistory}
          />
        </div>

        {/* Side panel */}
        <div style={styles.sidePanel}>
          {/* Alert info */}
          <div className="glass-card" style={styles.alertCard}>
            <div style={styles.alertHeader}>
              <span style={styles.alertDot} />
              <span style={styles.alertLabel}>ACTIVE ALERT</span>
            </div>
            <p style={styles.alertTime}>
              Triggered {location?.recorded_at
                ? new Date(location.recorded_at).toLocaleString()
                : '—'}
            </p>
          </div>

          {/* Device Status */}
          <DeviceStatus location={location} loading={loading} />

          {/* Captured Photo */}
          <PhotoViewer eventId={eventId} />

          {/* Error display */}
          {error && (
            <div className="glass-card" style={styles.errorCard}>
              <span>⚠️</span> {error}
            </div>
          )}
        </div>
      </main>
    </div>
  )
}

const styles: Record<string, React.CSSProperties> = {
  container: {
    minHeight: '100vh',
    display: 'flex',
    flexDirection: 'column',
    background: 'var(--bg-primary)',
  },
  main: {
    flex: 1,
    display: 'grid',
    gridTemplateColumns: '1fr 380px',
    gap: '0',
    height: 'calc(100vh - 64px)',
  },
  mapSection: {
    position: 'relative',
    height: '100%',
  },
  sidePanel: {
    display: 'flex',
    flexDirection: 'column',
    gap: '12px',
    padding: '16px',
    overflowY: 'auto',
    borderLeft: '1px solid var(--border-glass)',
    background: 'var(--bg-secondary)',
  },
  alertCard: {
    padding: '16px 20px',
  },
  alertHeader: {
    display: 'flex',
    alignItems: 'center',
    gap: '8px',
    marginBottom: '6px',
  },
  alertDot: {
    width: '8px',
    height: '8px',
    borderRadius: '50%',
    background: 'var(--accent)',
    boxShadow: '0 0 10px rgba(255, 77, 77, 0.6)',
    animation: 'pulse 2s infinite',
  },
  alertLabel: {
    fontSize: '0.7rem',
    fontWeight: 700,
    color: 'var(--accent)',
    letterSpacing: '0.1em',
  },
  alertTime: {
    fontSize: '0.85rem',
    color: 'var(--text-secondary)',
  },
  errorCard: {
    padding: '14px 18px',
    display: 'flex',
    alignItems: 'center',
    gap: '10px',
    color: 'var(--status-warning)',
    fontSize: '0.85rem',
  },
}
