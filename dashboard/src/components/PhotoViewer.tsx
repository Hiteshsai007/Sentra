import { useState } from 'react'

interface PhotoViewerProps {
  eventId: string | null
}

export default function PhotoViewer({ eventId }: PhotoViewerProps) {
  const [blurred, setBlurred] = useState(true)
  const [expanded, setExpanded] = useState(false)

  // In production, fetch photo URL from API using eventId
  // For MVP/demo, show a placeholder
  const hasPhoto = false // Will be true when connected to real events

  return (
    <div className="glass-card" style={styles.card}>
      <div style={styles.header}>
        <h3 style={styles.title}>Captured Evidence</h3>
        {hasPhoto && (
          <button
            className="btn-ghost"
            style={styles.blurToggle}
            onClick={() => setBlurred(!blurred)}
          >
            {blurred ? '👁 Reveal' : '🔒 Blur'}
          </button>
        )}
      </div>

      {hasPhoto ? (
        <div
          style={{
            ...styles.photoContainer,
            cursor: 'pointer',
          }}
          onClick={() => setExpanded(!expanded)}
        >
          <img
            src=""
            alt="Captured evidence"
            style={{
              ...styles.photo,
              filter: blurred ? 'blur(20px)' : 'none',
            }}
          />
          <div style={styles.photoOverlay}>
            <span style={styles.photoTime}>
              {new Date().toLocaleTimeString()}
            </span>
          </div>
        </div>
      ) : (
        <div style={styles.placeholder}>
          <div style={styles.placeholderIcon}>📷</div>
          <p style={styles.placeholderText}>
            Photo evidence will appear here when captured
          </p>
          <span style={styles.placeholderSubtext}>
            Front camera · Encrypted · Auto-captured on trigger
          </span>
        </div>
      )}
    </div>
  )
}

const styles: Record<string, React.CSSProperties> = {
  card: {
    padding: '20px',
    overflow: 'hidden',
  },
  header: {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: '14px',
  },
  title: {
    fontSize: '0.8rem',
    fontWeight: 600,
    color: 'var(--text-muted)',
    textTransform: 'uppercase',
    letterSpacing: '0.08em',
  },
  blurToggle: {
    padding: '4px 10px',
    fontSize: '0.75rem',
    borderRadius: '6px',
  },
  photoContainer: {
    position: 'relative',
    borderRadius: 'var(--radius-md)',
    overflow: 'hidden',
  },
  photo: {
    width: '100%',
    height: '200px',
    objectFit: 'cover',
    borderRadius: 'var(--radius-md)',
    transition: 'filter var(--transition-slow)',
  },
  photoOverlay: {
    position: 'absolute',
    bottom: 0,
    left: 0,
    right: 0,
    padding: '12px',
    background: 'linear-gradient(transparent, rgba(0,0,0,0.7))',
  },
  photoTime: {
    fontSize: '0.75rem',
    color: 'rgba(255,255,255,0.8)',
    fontFamily: 'var(--font-mono)',
  },
  placeholder: {
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    justifyContent: 'center',
    padding: '28px 16px',
    borderRadius: 'var(--radius-md)',
    border: '1px dashed var(--border-glass)',
    textAlign: 'center',
    gap: '8px',
  },
  placeholderIcon: {
    fontSize: '2rem',
    marginBottom: '4px',
    opacity: 0.5,
  },
  placeholderText: {
    fontSize: '0.85rem',
    color: 'var(--text-secondary)',
  },
  placeholderSubtext: {
    fontSize: '0.7rem',
    color: 'var(--text-muted)',
  },
}
