import { Bell, Menu, RefreshCw } from 'lucide-react'

function TopBar({
  activeItem,
  connectionState,
  onOpenMenu,
  onRefresh,
  notificationsOpen,
  onToggleNotifications,
  notifications,
}) {
  const statusLabel =
    connectionState === 'connected'
      ? 'Backend Connected'
      : connectionState === 'loading'
        ? 'Checking Backend'
        : 'Backend Unavailable'

  const statusTone =
    connectionState === 'connected'
      ? 'is-online'
      : connectionState === 'loading'
        ? 'is-checking'
        : 'is-offline'

  return (
    <header className="gc-topbar">
      <div className="gc-topbar-left">
        <button
          type="button"
          className="gc-menu-toggle"
          onClick={onOpenMenu}
          aria-label="Open navigation menu"
        >
          <Menu size={20} />
        </button>

        <div className="gc-topbar-route">
          <span className="gc-topbar-route-dot" aria-hidden="true" />
          <span>GridCharge</span>
          <span>/</span>
          <span>{activeItem.label}</span>
        </div>
      </div>

      <div className="gc-topbar-actions">
        <div className={`gc-status-pill ${statusTone}`} role="status">
          <span className={`gc-status-dot ${statusTone}`} aria-hidden="true" />
          <span>{statusLabel}</span>
        </div>

        <button
          type="button"
          className="gc-btn gc-btn-secondary"
          onClick={onRefresh}
          disabled={connectionState === 'loading'}
        >
          <RefreshCw size={15} className={connectionState === 'loading' ? 'gc-spin' : ''} />
          <span>Sync</span>
        </button>

        <button
          type="button"
          className="gc-btn gc-btn-cyan gc-btn-icon"
          onClick={onToggleNotifications}
          aria-label="Toggle system notifications"
          aria-expanded={notificationsOpen}
        >
          <Bell size={18} />
          {notifications.length > 0 && (
            <span className="gc-notif-badge tabular-nums">{notifications.length}</span>
          )}
        </button>

        {notificationsOpen && (
          <div className="gc-notif-popover" role="region" aria-label="System notifications">
            <div className="gc-notif-header">
              <span className="gc-notif-title">System Notices</span>
              <span className="gc-badge gc-badge-muted">Live Check</span>
            </div>

            {notifications.length === 0 ? (
              <div className="gc-notif-item">
                No pending system notices. Backend telemetry is operating normally.
              </div>
            ) : (
              notifications.map((notice) => (
                <div key={notice.id} className="gc-notif-item">
                  <div>{notice.message}</div>
                  <div className="gc-notif-item-meta">{notice.source}</div>
                </div>
              ))
            )}
          </div>
        )}
      </div>
    </header>
  )
}

export default TopBar
