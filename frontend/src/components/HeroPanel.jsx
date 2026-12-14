import { Clock, Server } from 'lucide-react'

function HeroPanel({ category, title, description, systemStatus, formattedDateTime }) {
  return (
    <section className="gc-card gc-hero" aria-label="Page summary">
      <div className="gc-hero-main">
        <div className="gc-category-tag">{category}</div>
        <h1 className="gc-hero-title">{title}</h1>
        <p className="gc-hero-desc">{description}</p>
      </div>

      <div className="gc-hero-meta">
        <div className="gc-meta-box">
          <div className="gc-meta-label">System Status</div>
          <div className="gc-meta-value" style={{ display: 'flex', alignItems: 'center', gap: '7px' }}>
            <Server size={15} />
            <span>{systemStatus}</span>
          </div>
        </div>

        <div className="gc-meta-box">
          <div className="gc-meta-label">Local Depot Clock</div>
          <div
            className="gc-meta-value tabular-nums"
            style={{ display: 'flex', alignItems: 'center', gap: '7px' }}
          >
            <Clock size={15} />
            <span>{formattedDateTime}</span>
          </div>
        </div>
      </div>
    </section>
  )
}

export default HeroPanel
