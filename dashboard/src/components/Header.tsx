interface HeaderProps {
  lastUpdate: Date | null
}

export default function Header({ lastUpdate }: HeaderProps) {
  return (
    <header style={styles.header}>
      <div style={styles.left}>
        {/* Logo */}
        <div style={styles.logoIcon}>
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
            <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
          </svg>
        </div>
        <span style={styles.logoText}>Sentra</span>
        <span style={styles.divider}>|</span>
        <span style={styles.pageTitle}>Live Tracking</span>
      </div>

      <div style={styles.right}>
        {/* Live indicator */}
        <div style={styles.liveIndicator}>
          <span style={styles.liveDot} />
          <span style={styles.liveText}>LIVE</span>
        </div>

        {lastUpdate && (
          <span style={styles.updateText}>
            Updated {lastUpdate.toLocaleTimeString()}
          </span>
        )}
      </div>
    </header>
  )
}

const styles: Record<string, React.CSSProperties> = {
  header: {
    height: '64px',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'space-between',
    padding: '0 20px',
    borderBottom: '1px solid var(--border-glass)',
    background: 'rgba(10, 10, 15, 0.9)',
    backdropFilter: 'blur(20px)',
    WebkitBackdropFilter: 'blur(20px)',
    zIndex: 100,
  },
  left: {
    display: 'flex',
    alignItems: 'center',
    gap: '10px',
  },
  logoIcon: {
    width: '36px',
    height: '36px',
    borderRadius: '10px',
    background: 'var(--accent-gradient)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    color: 'white',
    boxShadow: '0 0 20px rgba(255, 77, 77, 0.3)',
  },
  logoText: {
    fontSize: '1.1rem',
    fontWeight: 800,
    background: 'var(--accent-gradient)',
    WebkitBackgroundClip: 'text',
    WebkitTextFillColor: 'transparent',
  },
  divider: {
    color: 'var(--border-glass)',
    fontSize: '1.2rem',
    fontWeight: 300,
  },
  pageTitle: {
    fontSize: '0.9rem',
    color: 'var(--text-secondary)',
    fontWeight: 500,
  },
  right: {
    display: 'flex',
    alignItems: 'center',
    gap: '16px',
  },
  liveIndicator: {
    display: 'flex',
    alignItems: 'center',
    gap: '6px',
    padding: '5px 12px',
    borderRadius: '100px',
    background: 'rgba(34, 197, 94, 0.12)',
  },
  liveDot: {
    width: '7px',
    height: '7px',
    borderRadius: '50%',
    background: 'var(--status-online)',
    boxShadow: '0 0 8px rgba(34, 197, 94, 0.6)',
    animation: 'pulse 2s infinite',
  },
  liveText: {
    fontSize: '0.7rem',
    fontWeight: 700,
    color: 'var(--status-online)',
    letterSpacing: '0.08em',
  },
  updateText: {
    fontSize: '0.8rem',
    color: 'var(--text-muted)',
  },
}
