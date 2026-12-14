import {
  Activity,
  BatteryCharging,
  CalendarClock,
  Car,
  Gauge,
  LayoutDashboard,
  Plug,
  X,
  Zap,
} from 'lucide-react'
import { NAV_ITEMS } from '../data/navigation'

const NAV_ICONS = {
  overview: LayoutDashboard,
  vehicles: Car,
  stations: Plug,
  grid: Gauge,
  sessions: BatteryCharging,
  optimizer: CalendarClock,
  monitoring: Activity,
}

function Sidebar({ activePage, onSelectPage, isOpen, onClose }) {
  return (
    <>
      <div
        className={`gc-sidebar-backdrop ${isOpen ? 'is-open' : ''}`}
        onClick={onClose}
        aria-hidden="true"
      />

      <aside className={`gc-sidebar ${isOpen ? 'is-open' : ''}`} aria-label="Main navigation">
        <div>
          <div className="gc-sidebar-header">
            <div className="gc-brand">
              <div className="gc-brand-icon" aria-hidden="true">
                <Zap size={22} strokeWidth={2.5} />
              </div>
              <div>
                <div className="gc-brand-title">GridCharge</div>
                <div className="gc-brand-sub">Fleet Control</div>
              </div>
            </div>

            <button
              type="button"
              className="gc-mobile-close"
              onClick={onClose}
              aria-label="Close navigation menu"
            >
              <X size={18} />
            </button>
          </div>

          <div className="gc-nav-group-label">Control Modules</div>

          <nav className="gc-nav-list">
            {NAV_ITEMS.map((item) => {
              const Icon = NAV_ICONS[item.id] || LayoutDashboard
              const isActive = activePage === item.id

              return (
                <button
                  key={item.id}
                  type="button"
                  className={`gc-nav-item ${isActive ? 'is-active' : ''}`}
                  onClick={() => {
                    onSelectPage(item.id)
                    onClose()
                  }}
                  aria-current={isActive ? 'page' : undefined}
                >
                  <Icon size={18} strokeWidth={isActive ? 2.4 : 2} />
                  <span>{item.label}</span>
                </button>
              )
            })}
          </nav>
        </div>

        <div className="gc-sidebar-footer">
          <div className="gc-sidebar-footer-title">Frontend Shell v0.1</div>
          <p className="gc-sidebar-footer-text">
            Awaiting live Spring Boot API connection. No simulated figures are shown as backend data.
          </p>
        </div>
      </aside>
    </>
  )
}

export default Sidebar
