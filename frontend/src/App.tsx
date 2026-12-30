import { useState, type FormEvent } from 'react'
import { Activity, ArrowDownRight, BatteryCharging, Bolt, Lightbulb, LockKeyhole, RefreshCw } from 'lucide-react'
import './App.css'

type DeviceUsage = {
  id: number
  name: string
  type: string
  location: string
  energyConsumed: number
}

type UsageResponse = {
  userId: number
  devices: DeviceUsage[] | null
}

type InsightResponse = {
  tips: string
  energyUsage: number
}

type DashboardData = {
  devices: DeviceUsage[]
  overview: InsightResponse | null
  savingTips: InsightResponse | null
}

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL ?? ''

async function getJson<T>(path: string, token: string): Promise<T> {
  const response = await fetch(`${apiBaseUrl}${path}`, {
    headers: {
      Accept: 'application/json',
      Authorization: `Bearer ${token}`,
    },
  })

  if (!response.ok) {
    if (response.status === 401 || response.status === 403) {
      throw new Error('Your access token is missing, invalid, or not authorized for this request.')
    }

    throw new Error(`The service returned ${response.status} ${response.statusText}.`)
  }

  return response.json() as Promise<T>
}

function formatEnergy(value: number) {
  return `${value.toFixed(2)} kWh`
}

function App() {
  const [userId, setUserId] = useState('')
  const [token, setToken] = useState('')
  const [dashboard, setDashboard] = useState<DashboardData | null>(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const loadDashboard = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setError('')
    setDashboard(null)
    setLoading(true)

    try {
      const encodedUserId = encodeURIComponent(userId.trim())
      const usage = await getJson<UsageResponse>(`/api/v1/usage/${encodedUserId}?days=3`, token.trim())
      const devices = usage.devices ?? []

      if (devices.length === 0) {
        setDashboard({ devices, overview: null, savingTips: null })
        return
      }

      const [overview, savingTips] = await Promise.all([
        getJson<InsightResponse>(`/api/v1/insight/overview/${encodedUserId}`, token.trim()),
        getJson<InsightResponse>(`/api/v1/insight/saving-tips/${encodedUserId}`, token.trim()),
      ])

      setDashboard({ devices, overview, savingTips })
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : 'Unable to load energy usage.')
    } finally {
      setLoading(false)
    }
  }

  const totalUsage = dashboard?.devices.reduce((total, device) => total + device.energyConsumed, 0) ?? 0
  const averagePerDay = totalUsage / 3
  const highestDeviceUsage = Math.max(...(dashboard?.devices.map((device) => device.energyConsumed) ?? [0]), 0)

  return (
    <main className="app-shell">
      <header className="topbar">
        <a className="brand" href="/" aria-label="Wattwise home">
          <span className="brand-mark"><Bolt size={20} fill="currentColor" /></span>
          <span>Wattwise</span>
        </a>
        <div className="connection-note"><span className="status-dot" /> Energy insights</div>
      </header>

      <section className="page-heading">
        <div>
          <p className="eyebrow">YOUR HOME, AT A GLANCE</p>
          <h1>Energy overview</h1>
          <p className="subtitle">Understand your usage and find small ways to save.</p>
        </div>
        <span className="period-pill"><Activity size={15} /> Past 3 days</span>
      </section>

      <form className="access-panel" onSubmit={loadDashboard}>
        <div className="access-copy">
          <span className="access-icon"><LockKeyhole size={19} /></span>
          <div>
            <h2>Connect to your account</h2>
            <p>Your access token stays in this tab and is not saved.</p>
          </div>
        </div>
        <label>
          <span>User ID</span>
          <input
            required
            inputMode="numeric"
            pattern="[0-9]+"
            value={userId}
            onChange={(event) => setUserId(event.target.value)}
            placeholder="e.g. 12"
          />
        </label>
        <label className="token-field">
          <span>Gateway access token</span>
          <input
            required
            type="password"
            autoComplete="off"
            value={token}
            onChange={(event) => setToken(event.target.value)}
            placeholder="Paste a valid bearer token"
          />
        </label>
        <button className="load-button" type="submit" disabled={loading}>
          {loading ? <RefreshCw className="spin" size={17} /> : <Activity size={17} />}
          {loading ? 'Loading' : 'Load dashboard'}
        </button>
      </form>

      {error && <div className="notice error-notice" role="alert">{error}</div>}

      {dashboard && (
        dashboard.devices.length === 0 ? (
          <div className="notice empty-notice" role="status">
            No devices or usage data were found for user {userId}. Add a device and check again.
          </div>
        ) : (
          <>
            <section className="summary-grid" aria-label="Usage summary">
              <article className="summary-card">
                <div className="card-icon green"><BatteryCharging size={19} /></div>
                <p className="card-label">Total consumption</p>
                <p className="card-value">{formatEnergy(totalUsage)}</p>
                <p className="card-footnote">Across {dashboard.devices.length} devices</p>
              </article>
              <article className="summary-card">
                <div className="card-icon blue"><Activity size={19} /></div>
                <p className="card-label">Daily average</p>
                <p className="card-value">{formatEnergy(averagePerDay)}</p>
                <p className="card-footnote">Based on the last 3 days</p>
              </article>
              <article className="summary-card">
                <div className="card-icon amber"><ArrowDownRight size={19} /></div>
                <p className="card-label">Highest device usage</p>
                <p className="card-value">{formatEnergy(highestDeviceUsage)}</p>
                <p className="card-footnote">Your biggest opportunity to save</p>
              </article>
            </section>

            <section className="content-grid">
              <article className="panel device-panel">
                <div className="panel-heading">
                  <div>
                    <p className="eyebrow">BREAKDOWN</p>
                    <h2>Device consumption</h2>
                  </div>
                  <span className="unit-label">kWh · 3 days</span>
                </div>
                <div className="device-list">
                  {dashboard.devices.map((device) => {
                    const width = highestDeviceUsage > 0
                      ? Math.max((device.energyConsumed / highestDeviceUsage) * 100, device.energyConsumed > 0 ? 3 : 0)
                      : 0

                    return (
                      <div className="device-row" key={device.id}>
                        <div className="device-meta">
                          <span className="device-symbol"><Bolt size={16} /></span>
                          <div className="device-name">
                            <strong>{device.name || device.type || `Device ${device.id}`}</strong>
                            <span>{device.location || device.type || 'Home device'}</span>
                          </div>
                          <strong className="device-amount">{device.energyConsumed.toFixed(2)} kWh</strong>
                        </div>
                        <div className="usage-track" aria-label={`${device.name || 'Device'} used ${device.energyConsumed.toFixed(2)} kilowatt hours`}>
                          <span style={{ width: `${width}%` }} />
                        </div>
                      </div>
                    )
                  })}
                </div>
              </article>

              <article className="panel insight-panel">
                <div className="panel-heading">
                  <div>
                    <p className="eyebrow">POWERED BY AI</p>
                    <h2>Personal insights</h2>
                  </div>
                  <span className="insight-icon"><Lightbulb size={18} /></span>
                </div>
                <div className="insight-block">
                  <h3>Your overview</h3>
                  <p>{dashboard.overview?.tips || 'No overview is available right now.'}</p>
                </div>
                <div className="insight-block tip-block">
                  <h3>Ideas to save</h3>
                  <p>{dashboard.savingTips?.tips || 'No saving tips are available right now.'}</p>
                </div>
              </article>
            </section>
          </>
        )
      )}

      {!dashboard && !error && !loading && (
        <section className="welcome-panel">
          <div className="welcome-graphic">
            <div className="graphic-orbit orbit-one" />
            <div className="graphic-orbit orbit-two" />
            <div className="graphic-bolt"><Bolt size={37} fill="currentColor" /></div>
          </div>
          <h2>A clearer picture of your energy</h2>
          <p>Enter your user ID and gateway token to load your device usage and tailored saving tips.</p>
        </section>
      )}

      <footer className="footer">
        <span>Wattwise <span className="footer-dot">·</span> Home energy tracker</span>
        <span>Make every watt count.</span>
      </footer>
    </main>
  )
}

export default App
