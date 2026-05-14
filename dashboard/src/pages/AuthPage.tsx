import { useState, useRef, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { authenticateDashboard } from '../services/api'

export default function AuthPage() {
  const { token } = useParams<{ token: string }>()
  const navigate = useNavigate()
  const [pin, setPin] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [attempts, setAttempts] = useState(0)
  const inputRef = useRef<HTMLInputElement>(null)

  useEffect(() => {
    inputRef.current?.focus()
  }, [])

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    if (pin.length !== 6 || !token) return

    setLoading(true)
    setError('')

    try {
      const jwt = await authenticateDashboard(token, pin)
      // Parse JWT to get device_id
      const payload = JSON.parse(atob(jwt.split('.')[1]))
      sessionStorage.setItem('sentra_jwt', jwt)
      sessionStorage.setItem('sentra_device_id', payload.device_id)
      sessionStorage.setItem('sentra_event_id', payload.event_id)
      navigate('/dashboard')
    } catch (err: any) {
      setAttempts(prev => prev + 1)
      setError(err.message)
      setPin('')
      inputRef.current?.focus()
    } finally {
      setLoading(false)
    }
  }

  const handlePinChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value.replace(/\D/g, '').slice(0, 6)
    setPin(value)
    setError('')
  }

  const isExpired = error.includes('expired') || error.includes('revoked')

  return (
    <div style={styles.container}>
      {/* Background gradient orbs */}
      <div style={styles.orbTop} />
      <div style={styles.orbBottom} />

      <div style={styles.content} className="slide-up">
        {/* Logo */}
        <div style={styles.logoContainer}>
          <div style={styles.logoIcon}>
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
            </svg>
          </div>
          <h1 style={styles.logoText}>Sentra</h1>
        </div>

        {/* Card */}
        <div className="glass-card" style={styles.card}>
          {isExpired ? (
            <div style={styles.expiredContainer}>
              <div style={styles.expiredIcon}>⏱</div>
              <h2 style={styles.expiredTitle}>Link Expired</h2>
              <p style={styles.expiredText}>
                This tracking link is no longer active. It may have expired or been revoked by the device owner.
              </p>
            </div>
          ) : (
            <>
              <div style={styles.cardHeader}>
                <div style={styles.alertBadge}>
                  <span style={styles.alertDot} />
                  THEFT ALERT
                </div>
                <h2 style={styles.cardTitle}>Enter Access PIN</h2>
                <p style={styles.cardSubtitle}>
                  A 6-digit PIN was sent to you separately via SMS
                </p>
              </div>

              <form onSubmit={handleSubmit} style={styles.form}>
                <input
                  ref={inputRef}
                  id="pin-input"
                  type="text"
                  inputMode="numeric"
                  autoComplete="one-time-code"
                  className="input input-pin"
                  placeholder="• • • • • •"
                  value={pin}
                  onChange={handlePinChange}
                  disabled={loading}
                  style={error ? { borderColor: 'var(--status-offline)' } : {}}
                />

                {error && !isExpired && (
                  <div style={styles.errorBox}>
                    <span>⚠</span> {error}
                  </div>
                )}

                <button
                  id="submit-pin"
                  type="submit"
                  className="btn btn-primary"
                  disabled={pin.length !== 6 || loading}
                  style={styles.submitBtn}
                >
                  {loading ? (
                    <span style={styles.spinner} />
                  ) : (
                    'Access Dashboard'
                  )}
                </button>

                {attempts > 0 && (
                  <p style={styles.attemptsText}>
                    {3 - attempts > 0
                      ? `${3 - attempts} attempt${3 - attempts !== 1 ? 's' : ''} remaining`
                      : 'Access has been locked'}
                  </p>
                )}
              </form>
            </>
          )}
        </div>

        {/* Footer */}
        <p style={styles.footer}>
          Sentra Anti-Theft Protection · End-to-end encrypted
        </p>
      </div>
    </div>
  )
}

const styles: Record<string, React.CSSProperties> = {
  container: {
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    padding: '20px',
    position: 'relative',
    overflow: 'hidden',
  },
  orbTop: {
    position: 'absolute',
    top: '-20%',
    right: '-10%',
    width: '500px',
    height: '500px',
    borderRadius: '50%',
    background: 'radial-gradient(circle, rgba(255,77,77,0.08) 0%, transparent 70%)',
    pointerEvents: 'none',
  },
  orbBottom: {
    position: 'absolute',
    bottom: '-20%',
    left: '-10%',
    width: '400px',
    height: '400px',
    borderRadius: '50%',
    background: 'radial-gradient(circle, rgba(255,140,66,0.06) 0%, transparent 70%)',
    pointerEvents: 'none',
  },
  content: {
    width: '100%',
    maxWidth: '420px',
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    gap: '24px',
    zIndex: 1,
  },
  logoContainer: {
    display: 'flex',
    alignItems: 'center',
    gap: '12px',
  },
  logoIcon: {
    width: '48px',
    height: '48px',
    borderRadius: '14px',
    background: 'var(--accent-gradient)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    color: 'white',
    boxShadow: 'var(--accent-glow)',
  },
  logoText: {
    fontSize: '1.8rem',
    fontWeight: 800,
    background: 'var(--accent-gradient)',
    WebkitBackgroundClip: 'text',
    WebkitTextFillColor: 'transparent',
    letterSpacing: '-0.02em',
  },
  card: {
    width: '100%',
    padding: '36px 32px',
  },
  cardHeader: {
    textAlign: 'center',
    marginBottom: '28px',
  },
  alertBadge: {
    display: 'inline-flex',
    alignItems: 'center',
    gap: '8px',
    padding: '6px 14px',
    borderRadius: '100px',
    background: 'rgba(255, 77, 77, 0.12)',
    color: 'var(--accent)',
    fontSize: '0.7rem',
    fontWeight: 700,
    letterSpacing: '0.1em',
    marginBottom: '16px',
  },
  alertDot: {
    width: '6px',
    height: '6px',
    borderRadius: '50%',
    background: 'var(--accent)',
    animation: 'pulse 2s infinite',
  },
  cardTitle: {
    fontSize: '1.4rem',
    fontWeight: 700,
    marginBottom: '8px',
    color: 'var(--text-primary)',
  },
  cardSubtitle: {
    fontSize: '0.9rem',
    color: 'var(--text-secondary)',
    lineHeight: 1.5,
  },
  form: {
    display: 'flex',
    flexDirection: 'column',
    gap: '16px',
  },
  errorBox: {
    display: 'flex',
    alignItems: 'center',
    gap: '8px',
    padding: '12px 16px',
    borderRadius: 'var(--radius-sm)',
    background: 'rgba(239, 68, 68, 0.1)',
    border: '1px solid rgba(239, 68, 68, 0.2)',
    color: 'var(--status-offline)',
    fontSize: '0.85rem',
  },
  submitBtn: {
    width: '100%',
    padding: '16px',
    fontSize: '1rem',
    marginTop: '4px',
  },
  attemptsText: {
    textAlign: 'center',
    fontSize: '0.8rem',
    color: 'var(--text-muted)',
  },
  spinner: {
    width: '20px',
    height: '20px',
    border: '2px solid rgba(255,255,255,0.3)',
    borderTopColor: 'white',
    borderRadius: '50%',
    animation: 'spin 0.6s linear infinite',
  },
  expiredContainer: {
    textAlign: 'center',
    padding: '20px 0',
  },
  expiredIcon: {
    fontSize: '3rem',
    marginBottom: '16px',
  },
  expiredTitle: {
    fontSize: '1.3rem',
    fontWeight: 700,
    marginBottom: '12px',
  },
  expiredText: {
    color: 'var(--text-secondary)',
    fontSize: '0.9rem',
    lineHeight: 1.6,
  },
  footer: {
    fontSize: '0.75rem',
    color: 'var(--text-muted)',
    textAlign: 'center',
  },
}
