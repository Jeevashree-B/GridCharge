import { AlertTriangle, Inbox, Loader2, RefreshCw } from 'lucide-react'

function StatePanel({ state, title, description, onRetry, retryLabel = 'Retry Connection' }) {
  const renderIcon = () => {
    if (state === 'loading') {
      return (
        <div className="gc-state-icon is-loading" aria-hidden="true">
          <Loader2 size={20} className="gc-spin" />
        </div>
      )
    }

    if (state === 'error') {
      return (
        <div className="gc-state-icon is-error" aria-hidden="true">
          <AlertTriangle size={20} />
        </div>
      )
    }

    return (
      <div className="gc-state-icon" aria-hidden="true">
        <Inbox size={20} />
      </div>
    )
  }

  return (
    <div className="gc-state-box" role={state === 'error' ? 'alert' : 'status'}>
      {renderIcon()}
      <div className="gc-state-title">{title}</div>
      <p className="gc-state-desc">{description}</p>
      {onRetry && state !== 'loading' && (
        <button type="button" className="gc-btn gc-btn-primary" onClick={onRetry}>
          <RefreshCw size={14} />
          <span>{retryLabel}</span>
        </button>
      )}
    </div>
  )
}

export default StatePanel
