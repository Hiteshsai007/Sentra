import type { LocationData } from '../services/api'

interface DeviceStatusProps {
  location: LocationData | null
  loading: boolean
}

export default function DeviceStatus({ location, loading }: DeviceStatusProps) {
  if (loading) {
    return (
      <div className="glass-card" style={styles.card}>
        <h3 style={styles.title}>Device Status</h3>
        <div style={styles.grid}>
          {[1, 2, 3, 4].map(i => (
            <div key={i} style={styles.statItem}>
              <div className="skeleton" style={{ width: '60px', height: '14px' }} />
              <div className="skeleton" style={{ width: '40px', height: '22px', marginTop: '6px' }} />
            </div>
          ))}
        </div>
      </div>
    )
  }

  const batteryLevel = location?.battery_pct ?? null
  const connectivity = location?.connectivity ?? 'unknown'
  const accuracy = location?.accuracy_m ?? null
  const source = location?.source ?? 'unknown'
  const lastSeen = location?.recorded_at
    ? formatTimeAgo(new Date(location.recorded_at))
    : '—'

  const batteryColor = batteryLevel !== null
    ? batteryLevel > 50 ? 'var(--status-online)'
      : batteryLevel > 20 ? 'var(--status-warning)'
      : 'var(--status-offline)'
    : 'var(--text-muted)'

  return (
    <div className="glass-card" style={styles.card}>
      <h3 style={styles.title}>Device Status</h3>

      <div style={styles.grid}>
        {/* Battery */}
        <div style={styles.statItem}>
          <span style={styles.statLabel}>Battery</span>
          <div style={styles.statValueRow}>
            <BatteryIcon level={batteryLevel} color={batteryColor} />
            <span style={{ ...styles.statValue, color: batteryColor }}>
              {batteryLevel !== null ? `${batteryLevel}%` : '—'}
            </span>
          </div>
        </div>

        {/* Connectivity */}
        <div style={styles.statItem}>
          <span style={styles.statLabel}>Connection</span>
          <div style={styles.statValueRow}>
            <ConnectivityIcon type={connectivity} />
            <span style={styles.statValue}>{connectivity.toUpperCase()}</span>
          </div>
        </div>

        {/* GPS Accuracy */}
        <div style={styles.statItem}>
          <span style={styles.statLabel}>Accuracy</span>
          <span style={styles.statValue}>
            {accuracy !== null ? `±${accuracy.toFixed(1)}m` : '—'}
          </span>
        </div>

        {/* Source */}
        <div style={styles.statItem}>
          <span style={styles.statLabel}>Source</span>
          <span style={{
            ...styles.statValue,
            textTransform: 'uppercase',
            fontSize: '0.8rem',
          }}>
            {source}
          </span>
        </div>
      </div>

      {/* Last seen */}
      <div style={styles.lastSeen}>
        <span style={styles.statLabel}>Last seen</span>
        <span style={styles.lastSeenValue}>{lastSeen}</span>
      </div>

      {/* Coordinates */}
      {location && (
        <div style={styles.coords}>
          <span style={styles.coordsText}>
            {location.lat.toFixed(6)}, {location.lng.toFixed(6)}
          </span>
          <button
            className="btn-ghost"
            style={styles.copyBtn}
            onClick={() => {
              navigator.clipboard.writeText(`${location.lat}, ${location.lng}`)
            }}
            title="Copy coordinates"
          >
            📋
          </button>
        </div>
      )}
    </div>
  )
}

function BatteryIcon({ level, color }: { level: number | null; color: string }) {
  const fillWidth = level !== null ? Math.max(2, (level / 100) * 16) : 0
  return (
    <svg width="20" height="14" viewBox="0 0 22 14" fill="none">
      <rect x="1" y="1" width="18" height="12" rx="2" stroke={color} strokeWidth="1.5" />
      <rect x="19" y="4" width="2" height="6" rx="1" fill={color} opacity="0.5" />
      <rect x="3" y="3" width={fillWidth} height="8" rx="1" fill={color} />
    </svg>
  )
}

function ConnectivityIcon({ type }: { type: string }) {
  const color = type === 'unknown' || type === 'none' ? 'var(--status-offline)' : 'var(--status-online)'
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke={color} strokeWidth="2" strokeLinecap="round">
      {type === 'wifi' ? (
        <>
          <path d="M5 12.55a11 11 0 0 1 14 0" />
          <path d="M8.53 16.11a6 6 0 0 1 6.95 0" />
          <circle cx="12" cy="20" r="1" fill={color} />
        </>
      ) : (
        <>
          <rect x="9" y="2" width="6" height="20" rx="2" />
          <line x1="12" y1="18" x2="12.01" y2="18" />
        </>
      )}
    </svg>
  )
}

function formatTimeAgo(date: Date): string {
  const seconds = Math.floor((Date.now() - date.getTime()) / 1000)
  if (seconds < 10) return 'Just now'
  if (seconds < 60) return `${seconds}s ago`
  if (seconds < 3600) return `${Math.floor(seconds / 60)}m ago`
  if (seconds < 86400) return `${Math.floor(seconds / 3600)}h ago`
  return date.toLocaleDateString()
}

const styles: Record<string, React.CSSProperties> = {
  card: {
    padding: '20px',
  },
  title: {
    fontSize: '0.8rem',
    fontWeight: 600,
    color: 'var(--text-muted)',
    textTransform: 'uppercase',
    letterSpacing: '0.08em',
    marginBottom: '16px',
  },
  grid: {
    display: 'grid',
    gridTemplateColumns: '1fr 1fr',
    gap: '16px',
  },
  statItem: {
    display: 'flex',
    flexDirection: 'column',
    gap: '4px',
  },
  statLabel: {
    fontSize: '0.75rem',
    color: 'var(--text-muted)',
    fontWeight: 500,
  },
  statValue: {
    fontSize: '0.95rem',
    fontWeight: 600,
    color: 'var(--text-primary)',
  },
  statValueRow: {
    display: 'flex',
    alignItems: 'center',
    gap: '6px',
  },
  lastSeen: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginTop: '16px',
    paddingTop: '14px',
    borderTop: '1px solid var(--border-glass)',
  },
  lastSeenValue: {
    fontSize: '0.85rem',
    color: 'var(--text-secondary)',
    fontWeight: 500,
  },
  coords: {
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginTop: '12px',
    padding: '10px 12px',
    background: 'var(--bg-glass)',
    borderRadius: 'var(--radius-sm)',
  },
  coordsText: {
    fontSize: '0.8rem',
    fontFamily: 'var(--font-mono)',
    color: 'var(--text-secondary)',
  },
  copyBtn: {
    padding: '4px 8px',
    fontSize: '0.8rem',
    border: 'none',
    background: 'transparent',
    cursor: 'pointer',
  },
}
