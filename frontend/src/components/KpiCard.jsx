function KpiCard({ label, value, unavailable, unit, statusBadge, footNote, icon: Icon, accent }) {
  return (
    <article className="gc-card gc-kpi-card">
      <div className="gc-kpi-top">
        <span className="gc-kpi-label">{label}</span>
        <span className={`gc-kpi-icon ${accent ? 'is-cyan' : ''}`} aria-hidden="true">
          <Icon size={18} strokeWidth={2.2} />
        </span>
      </div>

      <div className={`gc-kpi-value tabular-nums ${unavailable ? 'is-unavailable' : ''}`}>
        {unavailable ? 'Unavailable' : `${value}${unit ? ` ${unit}` : ''}`}
      </div>

      <div className="gc-kpi-foot">
        <span>{footNote}</span>
        <span className={`gc-badge ${unavailable ? 'gc-badge-muted' : 'gc-badge-cyan'}`}>
          {statusBadge}
        </span>
      </div>
    </article>
  )
}

export default KpiCard
