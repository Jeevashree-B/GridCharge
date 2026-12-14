import { Activity, BatteryCharging, Car, Gauge, Plug } from 'lucide-react'
import KpiCard from './KpiCard'
import StatePanel from './StatePanel'

function OverviewDashboard({ connectionState, errorMessage, data, onRetry, onNavigate }) {
  const isConnected = connectionState === 'connected'
  const isLoading = connectionState === 'loading'

  const vehicles = data.vehicles || []
  const stations = data.stations || []
  const sessions = data.sessions || []
  const gridCapacities = data.gridCapacities || []

  const availableStationsCount = stations.filter(
    (station) => String(station.status || '').toUpperCase() === 'AVAILABLE',
  ).length

  const activeSessions = sessions.filter(
    (session) => String(session.status || '').toUpperCase() === 'IN_PROGRESS',
  )

  const maxGridCapacity =
    gridCapacities.length > 0 ? Number(gridCapacities[0].maximumCapacity || 0) : 0
  const activePowerLoad = activeSessions.reduce(
    (sum, session) => sum + Number(session.chargingPower || 0),
    0,
  )
  const hasGridLimit = isConnected && maxGridCapacity > 0
  const gridUtilizationPercent = hasGridLimit
    ? Math.min(100, Math.round((activePowerLoad / maxGridCapacity) * 1000) / 10)
    : null

  const recentSessions = [...sessions].slice(-5).reverse()

  return (
    <>
      <section className="gc-kpi-grid" aria-label="Fleet key metrics">
        <KpiCard
          label="Total Vehicles"
          value={vehicles.length}
          unavailable={!isConnected}
          statusBadge={isConnected ? 'Live' : isLoading ? 'Loading' : 'Unavailable'}
          footNote={isConnected ? 'Registered EV fleet' : 'Awaiting backend API'}
          icon={Car}
        />

        <KpiCard
          label="Available Stations"
          value={`${availableStationsCount}/${stations.length}`}
          unavailable={!isConnected}
          statusBadge={isConnected ? 'Live' : isLoading ? 'Loading' : 'Unavailable'}
          footNote={isConnected ? 'Ready for dispatch' : 'Awaiting backend API'}
          icon={Plug}
          accent
        />

        <KpiCard
          label="Active Sessions"
          value={activeSessions.length}
          unavailable={!isConnected}
          statusBadge={isConnected ? 'Live' : isLoading ? 'Loading' : 'Unavailable'}
          footNote={isConnected ? 'Currently IN_PROGRESS' : 'Awaiting backend API'}
          icon={BatteryCharging}
        />

        <KpiCard
          label="Grid Utilization"
          value={gridUtilizationPercent}
          unit="%"
          unavailable={!hasGridLimit}
          statusBadge={hasGridLimit ? 'Live' : isLoading ? 'Loading' : 'Unavailable'}
          footNote={
            hasGridLimit
              ? `${activePowerLoad.toFixed(1)} / ${maxGridCapacity.toFixed(1)} kW`
              : isConnected
                ? 'No GridCapacity record'
                : 'Awaiting backend API'
          }
          icon={Gauge}
          accent
        />
      </section>

      <section className="gc-section-grid" aria-label="Operations summary">
        <article className="gc-card gc-panel">
          <div className="gc-panel-header">
            <div>
              <h2 className="gc-panel-title">Charging Activity</h2>
              <p className="gc-panel-sub">
                Live charging power draw and session state distribution
              </p>
            </div>
            <button
              type="button"
              className="gc-btn gc-btn-secondary"
              onClick={() => onNavigate('monitoring')}
            >
              <Activity size={15} />
              <span>Monitor</span>
            </button>
          </div>

          {isLoading ? (
            <StatePanel
              state="loading"
              title="Loading charging activity"
              description="Querying active and scheduled charging sessions from the Spring Boot backend."
            />
          ) : !isConnected ? (
            <StatePanel
              state="error"
              title="Charging activity unavailable"
              description={errorMessage}
              onRetry={onRetry}
            />
          ) : sessions.length === 0 ? (
            <StatePanel
              state="empty"
              title="No charging activity recorded"
              description="Create and start a charging session in the backend to view live power and SoC activity."
            />
          ) : (
            <div className="gc-mini-list">
              <div className="gc-mini-row">
                <span>Active Load (IN_PROGRESS)</span>
                <strong className="tabular-nums">{activePowerLoad.toFixed(1)} kW</strong>
              </div>
              <div className="gc-mini-row">
                <span>Scheduled Queue</span>
                <strong className="tabular-nums">
                  {
                    sessions.filter(
                      (s) => String(s.status || '').toUpperCase() === 'SCHEDULED',
                    ).length
                  }{' '}
                  sessions
                </strong>
              </div>
              <div className="gc-mini-row">
                <span>Completed Sessions</span>
                <strong className="tabular-nums">
                  {
                    sessions.filter(
                      (s) => String(s.status || '').toUpperCase() === 'COMPLETED',
                    ).length
                  }{' '}
                  sessions
                </strong>
              </div>
            </div>
          )}
        </article>

        <article className="gc-card gc-panel">
          <div className="gc-panel-header">
            <div>
              <h2 className="gc-panel-title">Station Availability</h2>
              <p className="gc-panel-sub">Charger bays and rated kW capacity</p>
            </div>
            <button
              type="button"
              className="gc-btn gc-btn-secondary"
              onClick={() => onNavigate('stations')}
            >
              <Plug size={15} />
              <span>Stations</span>
            </button>
          </div>

          {isLoading ? (
            <StatePanel
              state="loading"
              title="Loading station availability"
              description="Fetching charging station statuses from /api/stations."
            />
          ) : !isConnected ? (
            <StatePanel
              state="error"
              title="Station data unavailable"
              description={errorMessage}
              onRetry={onRetry}
            />
          ) : stations.length === 0 ? (
            <StatePanel
              state="empty"
              title="No charging stations found"
              description="Register charging stations via /api/stations to monitor bay availability."
            />
          ) : (
            <div className="gc-mini-list">
              {stations.slice(0, 5).map((station) => (
                <div key={station.id} className="gc-mini-row">
                  <div>
                    <strong>{station.stationName}</strong>
                    <div style={{ fontSize: '0.78rem', color: 'var(--gc-slate-grey)' }}>
                      {station.connectorType} · {station.powerCapacity} kW
                    </div>
                  </div>
                  <span
                    className={`gc-badge ${
                      String(station.status || '').toUpperCase() === 'AVAILABLE'
                        ? 'gc-badge-cyan'
                        : 'gc-badge-blue'
                    }`}
                  >
                    {station.status}
                  </span>
                </div>
              ))}
            </div>
          )}
        </article>
      </section>

      <section className="gc-card gc-panel" aria-label="Recent charging sessions">
        <div className="gc-panel-header">
          <div>
            <h2 className="gc-panel-title">Recent Sessions</h2>
            <p className="gc-panel-sub">Latest charging sessions returned by /api/charging-sessions</p>
          </div>
          <button
            type="button"
            className="gc-btn gc-btn-cyan"
            onClick={() => onNavigate('sessions')}
          >
            <BatteryCharging size={15} />
            <span>View All Sessions</span>
          </button>
        </div>

        {isLoading ? (
          <StatePanel
            state="loading"
            title="Loading recent sessions"
            description="Retrieving charging session records from the backend."
          />
        ) : !isConnected ? (
          <StatePanel
            state="error"
            title="Recent sessions unavailable"
            description={errorMessage}
            onRetry={onRetry}
          />
        ) : recentSessions.length === 0 ? (
          <StatePanel
            state="empty"
            title="No charging sessions yet"
            description="No records exist in /api/charging-sessions. Schedule a session to begin tracking."
          />
        ) : (
          <div className="gc-table-wrap">
            <table className="gc-table">
              <thead>
                <tr>
                  <th>Session</th>
                  <th>Vehicle</th>
                  <th>Station</th>
                  <th>Power</th>
                  <th>Charge</th>
                  <th>Energy</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {recentSessions.map((session) => (
                  <tr key={session.id}>
                    <td className="tabular-nums">#{session.id}</td>
                    <td>{session.vehicle?.vehicleNumber || '—'}</td>
                    <td>{session.chargingStation?.stationName || '—'}</td>
                    <td className="tabular-nums">{session.chargingPower} kW</td>
                    <td className="tabular-nums">
                      {(session.currentCharge ?? session.startingCharge ?? 0).toFixed(1)}% →{' '}
                      {session.targetCharge}%
                    </td>
                    <td className="tabular-nums">
                      {Number(session.energyDelivered || 0).toFixed(2)} kWh
                    </td>
                    <td>
                      <span className="gc-badge gc-badge-blue">{session.status}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  )
}

export default OverviewDashboard
