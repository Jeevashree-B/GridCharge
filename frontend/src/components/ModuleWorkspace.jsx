import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import axios from 'axios'
import {
  Activity,
  AlertTriangle,
  CheckCircle2,
  Clock,
  Loader2,
  Play,
  Plus,
  RefreshCw,
  Square,
  X,
  Zap,
} from 'lucide-react'
import { API_BASE_URL } from '../data/navigation'
import StatePanel from './StatePanel'

const INITIAL_FORM_STATE = {
  vehicleId: '',
  stationId: '',
  targetCharge: '',
  chargingPower: '',
}

const POLL_INTERVAL_MS = 4000

const formCardStyle = {
  border: '2px solid var(--gc-dark-navy)',
  borderRadius: '8px',
  backgroundColor: 'var(--gc-ice-white)',
  boxShadow: '3px 3px 0 var(--gc-dark-navy)',
  padding: '18px 20px',
  display: 'flex',
  flexDirection: 'column',
  gap: '14px',
}

const progressCardStyle = {
  border: '2px solid var(--gc-dark-navy)',
  borderRadius: '8px',
  backgroundColor: 'var(--gc-white)',
  boxShadow: '4px 4px 0 var(--gc-dark-navy)',
  padding: '18px 20px',
  display: 'flex',
  flexDirection: 'column',
  gap: '14px',
}

const progressStatsGridStyle = {
  display: 'grid',
  gridTemplateColumns: 'repeat(auto-fit, minmax(160px, 1fr))',
  gap: '10px',
}

const progressStatTileStyle = {
  padding: '10px 12px',
  borderRadius: '6px',
  border: '1.5px solid #cfd9e6',
  backgroundColor: 'var(--gc-ice-white)',
  display: 'flex',
  flexDirection: 'column',
  gap: '3px',
}

const formGridStyle = {
  display: 'grid',
  gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))',
  gap: '14px',
}

const fieldGroupStyle = {
  display: 'flex',
  flexDirection: 'column',
  gap: '6px',
}

const labelStyle = {
  fontFamily: 'var(--font-heading)',
  fontSize: '0.78rem',
  fontWeight: 700,
  letterSpacing: '0.04em',
  textTransform: 'uppercase',
  color: 'var(--gc-dark-navy)',
}

const inputStyle = {
  width: '100%',
  padding: '9px 11px',
  borderRadius: '6px',
  border: '2px solid var(--gc-dark-navy)',
  backgroundColor: 'var(--gc-white)',
  color: 'var(--gc-dark-navy)',
  fontFamily: 'var(--font-body)',
  fontSize: '0.9rem',
  fontWeight: 500,
}

const hintStyle = {
  fontSize: '0.76rem',
  color: 'var(--gc-slate-grey)',
  fontWeight: 500,
}

const bannerBaseStyle = {
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'space-between',
  gap: '10px',
  padding: '11px 14px',
  borderRadius: '6px',
  border: '2px solid var(--gc-dark-navy)',
  fontSize: '0.86rem',
  fontWeight: 600,
}

const compactBtnStyle = {
  padding: '6px 10px',
  fontSize: '0.78rem',
}

function extractBackendError(error) {
  const responseData = error?.response?.data
  if (responseData && typeof responseData === 'object') {
    if (typeof responseData.error === 'string' && responseData.error.trim()) {
      return responseData.error
    }
    const fieldMessages = Object.entries(responseData)
      .filter(([, val]) => typeof val === 'string' && val.trim())
      .map(([field, val]) => `${field}: ${val}`)
    if (fieldMessages.length > 0) {
      return fieldMessages.join(' · ')
    }
  }
  if (typeof responseData === 'string' && responseData.trim()) {
    return responseData
  }
  return error?.message || 'Request failed. Please verify backend connectivity and try again.'
}

function safeNumber(value, fallback = 0) {
  if (value === null || value === undefined || value === '') {
    return fallback
  }
  const parsed = Number(value)
  return Number.isFinite(parsed) ? parsed : fallback
}

function formatDecimal(value, digits = 1) {
  if (value === null || value === undefined || value === '') {
    return '—'
  }
  const parsed = Number(value)
  return Number.isFinite(parsed) ? parsed.toFixed(digits) : '—'
}

function formatDuration(secondsValue) {
  if (secondsValue === null || secondsValue === undefined || secondsValue === '') {
    return '—'
  }
  const numeric = Number(secondsValue)
  if (!Number.isFinite(numeric)) {
    return '—'
  }
  const total = Math.max(0, Math.floor(numeric))
  const hours = Math.floor(total / 3600)
  const minutes = Math.floor((total % 3600) / 60)
  const seconds = total % 60

  if (hours > 0) {
    return `${hours}h ${minutes}m ${seconds}s`
  }
  if (minutes > 0) {
    return `${minutes}m ${seconds}s`
  }
  return `${seconds}s`
}

function getStatusBadgeClass(status) {
  const normalized = String(status || '').toUpperCase()
  if (normalized === 'IN_PROGRESS' || normalized === 'AVAILABLE' || normalized === 'COMPLETED') {
    return 'gc-badge gc-badge-cyan'
  }
  if (normalized === 'SCHEDULED') {
    return 'gc-badge gc-badge-blue'
  }
  return 'gc-badge gc-badge-muted'
}

function ModuleWorkspace({ pageItem, connectionState, errorMessage, data, onRetry }) {
  const isConnected = connectionState === 'connected'
  const isLoading = connectionState === 'loading'
  const isSessionsPage = pageItem.id === 'sessions'
  const isSessionLifecycleView = pageItem.id === 'sessions' || pageItem.id === 'monitoring'

  const [isFormOpen, setIsFormOpen] = useState(false)
  const [formState, setFormState] = useState(INITIAL_FORM_STATE)
  const [formError, setFormError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [successMessage, setSuccessMessage] = useState('')
  const [actionError, setActionError] = useState('')

  const [busyAction, setBusyAction] = useState(null)
  const [progressData, setProgressData] = useState(null)
  const [progressError, setProgressError] = useState('')
  const [isLoadingProgress, setIsLoadingProgress] = useState(false)

  const pollingInFlightRef = useRef(false)

  const vehicles = useMemo(() => data.vehicles || [], [data.vehicles])
  const availableStations = useMemo(
    () =>
      (data.stations || []).filter(
        (station) => String(station.status || '').toUpperCase() === 'AVAILABLE',
      ),
    [data.stations],
  )

  const selectedVehicle = useMemo(
    () => vehicles.find((v) => String(v.id) === String(formState.vehicleId)) || null,
    [vehicles, formState.vehicleId],
  )

  const selectedStation = useMemo(
    () => availableStations.find((s) => String(s.id) === String(formState.stationId)) || null,
    [availableStations, formState.stationId],
  )

  const createApiClient = useCallback(
    () =>
      axios.create({
        baseURL: API_BASE_URL,
        timeout: 5000,
      }),
    [],
  )

  const fetchProgressForSession = useCallback(
    async (sessionId, { silent = false, signal } = {}) => {
      if (!sessionId) {
        return null
      }
      if (!silent) {
        setIsLoadingProgress(true)
        setProgressError('')
      }

      try {
        const client = createApiClient()
        const response = await client.get(`/api/charging-sessions/${sessionId}/progress`, {
          signal,
        })
        if (signal?.aborted) {
          return null
        }
        setProgressData(response.data || null)
        setProgressError('')
        return response.data || null
      } catch (error) {
        if (axios.isCancel(error) || signal?.aborted) {
          return null
        }
        setProgressError(extractBackendError(error))
        return null
      } finally {
        if (!silent && !signal?.aborted) {
          setIsLoadingProgress(false)
        }
      }
    },
    [createApiClient],
  )

  const activeProgressId = progressData?.sessionId ?? null
  const activeProgressStatus = String(progressData?.status || '').toUpperCase()
  const shouldPollProgress =
    isSessionLifecycleView &&
    activeProgressId !== null &&
    activeProgressStatus === 'IN_PROGRESS'

  useEffect(() => {
    if (!shouldPollProgress) {
      return undefined
    }

    const controller = new AbortController()
    const intervalId = setInterval(async () => {
      if (pollingInFlightRef.current) {
        return
      }
      pollingInFlightRef.current = true
      try {
        const latest = await fetchProgressForSession(activeProgressId, {
          silent: true,
          signal: controller.signal,
        })
        const nextStatus = String(latest?.status || '').toUpperCase()
        if (latest && nextStatus !== 'IN_PROGRESS') {
          onRetry()
        }
      } finally {
        pollingInFlightRef.current = false
      }
    }, POLL_INTERVAL_MS)

    return () => {
      clearInterval(intervalId)
      controller.abort()
      pollingInFlightRef.current = false
    }
  }, [shouldPollProgress, activeProgressId, fetchProgressForSession, onRetry])

  const getRowsForPage = () => {
    switch (pageItem.id) {
      case 'vehicles':
        return data.vehicles || []
      case 'stations':
        return data.stations || []
      case 'grid':
        return data.gridCapacities || []
      case 'sessions':
        return data.sessions || []
      case 'monitoring':
        return (data.sessions || []).filter(
          (session) => String(session.status || '').toUpperCase() === 'IN_PROGRESS',
        )
      case 'optimizer':
        return data.schedule || []
      default:
        return []
    }
  }

  const rows = getRowsForPage()

  const handleOpenToggle = () => {
    setFormError('')
    setActionError('')
    if (!isFormOpen) {
      setSuccessMessage('')
      setFormState(INITIAL_FORM_STATE)
    }
    setIsFormOpen((prev) => !prev)
  }

  const handleCancelForm = () => {
    setIsFormOpen(false)
    setFormState(INITIAL_FORM_STATE)
    setFormError('')
  }

  const handleFieldChange = (field, value) => {
    setFormError('')
    setFormState((prev) => ({ ...prev, [field]: value }))
  }

  const validateForm = () => {
    if (!formState.vehicleId || !selectedVehicle) {
      return 'Please select a vehicle.'
    }
    if (!formState.stationId || !selectedStation) {
      return 'Please select an available charging station.'
    }
    if (formState.targetCharge === '' || formState.chargingPower === '') {
      return 'All fields are required.'
    }

    const parsedTarget = Number(formState.targetCharge)
    const parsedPower = Number(formState.chargingPower)

    if (!Number.isFinite(parsedTarget) || !Number.isFinite(parsedPower)) {
      return 'Target charge and charging power must be valid numbers.'
    }

    const vehicleCurrent = Number(selectedVehicle.currentCharge)
    const vehicleTarget = Number(selectedVehicle.targetCharge)

    if (parsedTarget <= vehicleCurrent) {
      return `Target charge must be greater than the selected vehicle's current charge (${vehicleCurrent}%).`
    }

    if (parsedTarget > vehicleTarget) {
      return `Target charge cannot exceed the selected vehicle's configured target charge (${vehicleTarget}%).`
    }

    if (parsedPower <= 0) {
      return 'Charging power must be greater than zero.'
    }

    if (parsedPower < 0.1) {
      return 'Charging power must be at least 0.1 kW.'
    }

    const stationCapacity = Number(selectedStation.powerCapacity)
    if (parsedPower > stationCapacity) {
      return `Charging power cannot exceed the selected station capacity (${stationCapacity} kW).`
    }

    return ''
  }

  const handleSubmitSession = async (event) => {
    event.preventDefault()
    const validationError = validateForm()
    if (validationError) {
      setFormError(validationError)
      return
    }

    setIsSubmitting(true)
    setFormError('')
    setActionError('')

    try {
      const client = createApiClient()

      const response = await client.post('/api/charging-sessions', {
        vehicleId: Number(formState.vehicleId),
        stationId: Number(formState.stationId),
        targetCharge: Number(formState.targetCharge),
        chargingPower: Number(formState.chargingPower),
      })

      const createdId = response?.data?.id
      setSuccessMessage(
        createdId
          ? `Charging session #${createdId} created successfully (SCHEDULED).`
          : 'Charging session created successfully (SCHEDULED).',
      )
      setFormState(INITIAL_FORM_STATE)
      setIsFormOpen(false)
      onRetry()
    } catch (error) {
      setFormError(extractBackendError(error))
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleStartSession = async (sessionId) => {
    if (busyAction) {
      return
    }

    setBusyAction({ sessionId, type: 'start' })
    setActionError('')
    setSuccessMessage('')

    try {
      const client = createApiClient()
      const response = await client.post(`/api/charging-sessions/${sessionId}/start`)
      const updatedStatus = response?.data?.status || 'IN_PROGRESS'

      setSuccessMessage(`Charging session #${sessionId} started (${updatedStatus}).`)

      if (activeProgressId === sessionId) {
        await fetchProgressForSession(sessionId)
      }
      onRetry()
    } catch (error) {
      setActionError(extractBackendError(error))
    } finally {
      setBusyAction(null)
    }
  }

  const handleStopSession = async (sessionId) => {
    if (busyAction) {
      return
    }

    setBusyAction({ sessionId, type: 'stop' })
    setActionError('')
    setSuccessMessage('')

    try {
      const client = createApiClient()
      const response = await client.post(`/api/charging-sessions/${sessionId}/stop`)
      const updatedStatus = response?.data?.status || 'CANCELLED'

      setSuccessMessage(`Charging session #${sessionId} stopped (${updatedStatus}).`)

      if (activeProgressId === sessionId) {
        await fetchProgressForSession(sessionId)
      }
      onRetry()
    } catch (error) {
      setActionError(extractBackendError(error))
    } finally {
      setBusyAction(null)
    }
  }

    const handleCancelScheduledSession = async (sessionId) => {
    if (busyAction) {
      return
    }

    const confirmed = window.confirm(
      `Are you sure you want to cancel scheduled charging session #${sessionId}?`
    )

    if (!confirmed) {
      return
    }

    setBusyAction({ sessionId, type: 'cancel' })
    setActionError('')
    setSuccessMessage('')

    try {
      const client = createApiClient()
      const response = await client.post(`/api/charging-sessions/${sessionId}/cancel`)
      const updatedStatus = response?.data?.status || 'CANCELLED'

      setSuccessMessage(`Charging session #${sessionId} cancelled (${updatedStatus}).`)

      if (activeProgressId === sessionId) {
        await fetchProgressForSession(sessionId)
      }
      onRetry()
    } catch (error) {
      setActionError(extractBackendError(error))
    } finally {
      setBusyAction(null)
    }
  }

  const handleInspectProgress = async (sessionId) => {
    if (busyAction) {
      return
    }

    setBusyAction({ sessionId, type: 'progress' })
    setActionError('')

    try {
      await fetchProgressForSession(sessionId)
    } finally {
      setBusyAction(null)
    }
  }

  const renderCreateSessionForm = () => {
    const missingVehicles = vehicles.length === 0
    const missingStations = availableStations.length === 0
    const cannotCreate = missingVehicles || missingStations

    return (
      <form style={formCardStyle} onSubmit={handleSubmitSession} noValidate>
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            gap: '12px',
            borderBottom: '1px solid #cfd9e6',
            paddingBottom: '10px',
          }}
        >
          <div>
            <h3 style={{ fontSize: '0.98rem', fontWeight: 700 }}>Schedule New Charging Session</h3>
            <p style={hintStyle}>
              Assign an EV to an AVAILABLE station and validate target charge & kW power limits.
            </p>
          </div>
          <button
            type="button"
            className="gc-btn gc-btn-secondary"
            onClick={handleCancelForm}
            disabled={isSubmitting}
          >
            <X size={14} />
            <span>Close</span>
          </button>
        </div>

        {cannotCreate && (
          <div
            role="status"
            style={{
              ...bannerBaseStyle,
              backgroundColor: '#fff8e6',
              color: '#7a4f01',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <AlertTriangle size={16} />
              <span>
                {missingVehicles && missingStations
                  ? 'No registered vehicles or AVAILABLE charging stations exist. Add a vehicle and an available station before creating a session.'
                  : missingVehicles
                    ? 'No registered vehicles exist in the fleet. Register a vehicle first.'
                    : 'No charging stations are currently AVAILABLE. Wait for an occupied bay to finish or mark a station AVAILABLE.'}
              </span>
            </div>
          </div>
        )}

        {formError && (
          <div
            role="alert"
            style={{
              ...bannerBaseStyle,
              backgroundColor: '#feecec',
              color: '#b42318',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <AlertTriangle size={16} />
              <span>{formError}</span>
            </div>
          </div>
        )}

        <div style={formGridStyle}>
          <div style={fieldGroupStyle}>
            <label htmlFor="gc-session-vehicle" style={labelStyle}>
              Vehicle *
            </label>
            <select
              id="gc-session-vehicle"
              style={inputStyle}
              value={formState.vehicleId}
              onChange={(e) => handleFieldChange('vehicleId', e.target.value)}
              disabled={isSubmitting || missingVehicles}
              required
            >
              <option value="">
                {missingVehicles ? 'No vehicles available' : 'Select a vehicle...'}
              </option>
              {vehicles.map((vehicle) => (
                <option key={vehicle.id} value={vehicle.id}>
                  {vehicle.vehicleNumber} — Current: {vehicle.currentCharge}% (Target:{' '}
                  {vehicle.targetCharge}%)
                </option>
              ))}
            </select>
            <span style={hintStyle}>
              {selectedVehicle
                ? `Current: ${selectedVehicle.currentCharge}% · Max Target: ${selectedVehicle.targetCharge}% · Battery: ${selectedVehicle.batteryCapacity} kWh`
                : 'Select an EV from the registered fleet'}
            </span>
          </div>

          <div style={fieldGroupStyle}>
            <label htmlFor="gc-session-station" style={labelStyle}>
              Charging Station (AVAILABLE only) *
            </label>
            <select
              id="gc-session-station"
              style={inputStyle}
              value={formState.stationId}
              onChange={(e) => handleFieldChange('stationId', e.target.value)}
              disabled={isSubmitting || missingStations}
              required
            >
              <option value="">
                {missingStations ? 'No AVAILABLE stations' : 'Select a station...'}
              </option>
              {availableStations.map((station) => (
                <option key={station.id} value={station.id}>
                  {station.stationName} · {station.connectorType} · {station.powerCapacity} kW
                </option>
              ))}
            </select>
            <span style={hintStyle}>
              {selectedStation
                ? `Connector: ${selectedStation.connectorType} · Max Power: ${selectedStation.powerCapacity} kW`
                : 'Only stations with status AVAILABLE are listed'}
            </span>
          </div>

          <div style={fieldGroupStyle}>
            <label htmlFor="gc-session-target" style={labelStyle}>
              Target Charge (%) *
            </label>
            <input
              id="gc-session-target"
              type="number"
              step="0.1"
              min="0"
              max="100"
              style={inputStyle}
              placeholder={
                selectedVehicle
                  ? `> ${selectedVehicle.currentCharge} and <= ${selectedVehicle.targetCharge}`
                  : 'e.g. 80'
              }
              value={formState.targetCharge}
              onChange={(e) => handleFieldChange('targetCharge', e.target.value)}
              disabled={isSubmitting || cannotCreate}
              required
            />
            <span style={hintStyle}>
              {selectedVehicle
                ? `Must be > ${selectedVehicle.currentCharge}% and <= ${selectedVehicle.targetCharge}%`
                : 'Percentage between 0 and 100'}
            </span>
          </div>

          <div style={fieldGroupStyle}>
            <label htmlFor="gc-session-power" style={labelStyle}>
              Charging Power (kW) *
            </label>
            <input
              id="gc-session-power"
              type="number"
              step="0.1"
              min="0.1"
              style={inputStyle}
              placeholder={
                selectedStation ? `0.1 – ${selectedStation.powerCapacity} kW` : 'e.g. 22'
              }
              value={formState.chargingPower}
              onChange={(e) => handleFieldChange('chargingPower', e.target.value)}
              disabled={isSubmitting || cannotCreate}
              required
            />
            <span style={hintStyle}>
              {selectedStation
                ? `Must be > 0 and <= ${selectedStation.powerCapacity} kW`
                : 'Must be greater than 0 kW'}
            </span>
          </div>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'flex-end', gap: '10px' }}>
          <button
            type="button"
            className="gc-btn gc-btn-secondary"
            onClick={handleCancelForm}
            disabled={isSubmitting}
          >
            <span>Cancel</span>
          </button>
          <button
            type="submit"
            className="gc-btn gc-btn-primary"
            disabled={isSubmitting || cannotCreate}
          >
            {isSubmitting ? (
              <>
                <Loader2 size={14} className="gc-spin" />
                <span>Creating...</span>
              </>
            ) : (
              <>
                <Plus size={14} />
                <span>Create Charging Session</span>
              </>
            )}
          </button>
        </div>
      </form>
    )
  }

  const renderLiveProgressPanel = () => {
    if (!progressData && !progressError && !isLoadingProgress) {
      return null
    }

    const startingCharge = safeNumber(progressData?.startingCharge, 0)
    const currentCharge = safeNumber(progressData?.currentCharge, 0)
    const targetCharge = safeNumber(progressData?.targetCharge, 0)
    const barFillPercent = Math.min(100, Math.max(0, currentCharge))
    const progressStatus = String(progressData?.status || '').toUpperCase()
    const isSessionActive = progressStatus === 'IN_PROGRESS'
    const isStoppingThis =
      busyAction?.sessionId === activeProgressId && busyAction?.type === 'stop'

    return (
      <section style={progressCardStyle} aria-label="Live Charging Session Progress">
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            gap: '12px',
            flexWrap: 'wrap',
            borderBottom: '2px solid var(--gc-ice-white)',
            paddingBottom: '12px',
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', flexWrap: 'wrap' }}>
            <span
              style={{
                width: '34px',
                height: '34px',
                borderRadius: '6px',
                border: '2px solid var(--gc-dark-navy)',
                backgroundColor: isSessionActive ? 'var(--gc-cyan)' : 'var(--gc-ice-white)',
                display: 'inline-flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}
              aria-hidden="true"
            >
              <Zap size={18} />
            </span>
            <div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', flexWrap: 'wrap' }}>
                <h3 style={{ fontSize: '1.02rem', fontWeight: 700 }}>
                  Session #{progressData?.sessionId ?? '—'} Live Progress
                </h3>
                <span className={getStatusBadgeClass(progressData?.status)}>
                  {progressData?.status || 'UNKNOWN'}
                </span>
                {isSessionActive && (
                  <span className="gc-badge gc-badge-blue">
                    <Activity size={12} />
                    <span>Auto-refreshing every 4s</span>
                  </span>
                )}
              </div>
              <p style={hintStyle}>
                Vehicle: <strong>{progressData?.vehicleNumber || '—'}</strong> · Station:{' '}
                <strong>{progressData?.stationName || '—'}</strong> · Power:{' '}
                <strong className="tabular-nums">
                  {formatDecimal(progressData?.chargingPower, 1)} kW
                </strong>
              </p>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', flexWrap: 'wrap' }}>
            {activeProgressId !== null && (
              <button
                type="button"
                className="gc-btn gc-btn-secondary"
                style={compactBtnStyle}
                onClick={() => fetchProgressForSession(activeProgressId)}
                disabled={isLoadingProgress || Boolean(busyAction)}
              >
                <RefreshCw size={13} className={isLoadingProgress ? 'gc-spin' : ''} />
                <span>Refresh Progress</span>
              </button>
            )}

            {isSessionActive && activeProgressId !== null && (
              <button
                type="button"
                className="gc-btn gc-btn-primary"
                style={{
                  ...compactBtnStyle,
                  backgroundColor: '#b42318',
                  color: '#ffffff',
                }}
                onClick={() => handleStopSession(activeProgressId)}
                disabled={Boolean(busyAction)}
              >
                {isStoppingThis ? (
                  <>
                    <Loader2 size={13} className="gc-spin" />
                    <span>Stopping...</span>
                  </>
                ) : (
                  <>
                    <Square size={13} />
                    <span>Stop</span>
                  </>
                )}
              </button>
            )}

            <button
              type="button"
              className="gc-btn gc-btn-secondary"
              style={compactBtnStyle}
              onClick={() => {
                setProgressData(null)
                setProgressError('')
              }}
            >
              <X size={13} />
              <span>Close</span>
            </button>
          </div>
        </div>

        {progressError && (
          <div
            role="alert"
            style={{
              ...bannerBaseStyle,
              backgroundColor: '#feecec',
              color: '#b42318',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <AlertTriangle size={16} />
              <span>{progressError}</span>
            </div>
          </div>
        )}

        {progressData && (
          <>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '7px' }}>
              <div
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  fontSize: '0.84rem',
                  fontWeight: 700,
                }}
              >
                <span>
                  Battery State of Charge:{' '}
                  <span className="tabular-nums">{formatDecimal(currentCharge, 2)}%</span>
                </span>
                <span className="tabular-nums" style={{ color: 'var(--gc-slate-grey)' }}>
                  Start {formatDecimal(startingCharge, 1)}% · Target{' '}
                  {formatDecimal(targetCharge, 1)}%
                </span>
              </div>

              <div
                role="progressbar"
                aria-valuenow={Math.round(barFillPercent)}
                aria-valuemin={0}
                aria-valuemax={100}
                style={{
                  width: '100%',
                  height: '18px',
                  borderRadius: '6px',
                  border: '2px solid var(--gc-dark-navy)',
                  backgroundColor: 'var(--gc-ice-white)',
                  overflow: 'hidden',
                }}
              >
                <div
                  style={{
                    width: `${barFillPercent}%`,
                    height: '100%',
                    backgroundColor:
                      progressStatus === 'COMPLETED' ? '#0e9f6e' : 'var(--gc-cyan)',
                    transition: 'width 0.3s ease',
                  }}
                />
              </div>
            </div>

            <div style={progressStatsGridStyle}>
              <div style={progressStatTileStyle}>
                <span style={labelStyle}>Vehicle</span>
                <strong style={{ fontSize: '0.96rem' }}>
                  {progressData.vehicleNumber || '—'}
                </strong>
              </div>

              <div style={progressStatTileStyle}>
                <span style={labelStyle}>Station</span>
                <strong style={{ fontSize: '0.96rem' }}>
                  {progressData.stationName || '—'}
                </strong>
              </div>

              <div style={progressStatTileStyle}>
                <span style={labelStyle}>Starting Charge</span>
                <strong className="tabular-nums" style={{ fontSize: '0.96rem' }}>
                  {formatDecimal(progressData.startingCharge, 1)}%
                </strong>
              </div>

              <div style={progressStatTileStyle}>
                <span style={labelStyle}>Current Charge</span>
                <strong className="tabular-nums" style={{ fontSize: '0.96rem' }}>
                  {formatDecimal(progressData.currentCharge, 2)}%
                </strong>
              </div>

              <div style={progressStatTileStyle}>
                <span style={labelStyle}>Target Charge</span>
                <strong className="tabular-nums" style={{ fontSize: '0.96rem' }}>
                  {formatDecimal(progressData.targetCharge, 1)}%
                </strong>
              </div>

              <div style={progressStatTileStyle}>
                <span style={labelStyle}>Energy Delivered</span>
                <strong className="tabular-nums" style={{ fontSize: '0.96rem' }}>
                  {formatDecimal(progressData.energyDeliveredKWh, 2)} kWh
                </strong>
              </div>

              <div style={progressStatTileStyle}>
                <span style={labelStyle}>Remaining Energy</span>
                <strong className="tabular-nums" style={{ fontSize: '0.96rem' }}>
                  {formatDecimal(progressData.remainingEnergyKWh, 2)} kWh
                </strong>
              </div>

              <div style={progressStatTileStyle}>
                <span style={labelStyle}>Elapsed Time</span>
                <strong
                  className="tabular-nums"
                  style={{ fontSize: '0.96rem', display: 'flex', alignItems: 'center', gap: '5px' }}
                >
                  <Clock size={14} />
                  <span>{formatDuration(progressData.elapsedSeconds)}</span>
                </strong>
              </div>

              <div style={progressStatTileStyle}>
                <span style={labelStyle}>Est. Remaining</span>
                <strong className="tabular-nums" style={{ fontSize: '0.96rem' }}>
                  {formatDuration(progressData.estimatedRemainingSeconds)}
                </strong>
              </div>
            </div>
          </>
        )}
      </section>
    )
  }

  const renderSessionActions = (session) => {
    const status = String(session.status || '').toUpperCase()
    const isRowBusy = busyAction?.sessionId === session.id
    const isAnyBusy = Boolean(busyAction)

    if (status === 'SCHEDULED') {
  const isStarting = isRowBusy && busyAction.type === 'start'
  const isCancelling = isRowBusy && busyAction.type === 'cancel'

  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: '8px', flexWrap: 'wrap' }}>
      <button
        type="button"
        className="gc-btn gc-btn-cyan"
        style={compactBtnStyle}
        onClick={() => handleStartSession(session.id)}
        disabled={isAnyBusy}
      >
        {isStarting ? (
          <>
            <Loader2 size={13} className="gc-spin" />
            <span>Starting...</span>
          </>
        ) : (
          <>
            <Play size={13} />
            <span>Start</span>
          </>
        )}
      </button>

      <button
        type="button"
        className="gc-btn gc-btn-primary"
        style={{
          ...compactBtnStyle,
          backgroundColor: '#b42318',
          color: '#ffffff',
        }}
        onClick={() => handleCancelScheduledSession(session.id)}
        disabled={isAnyBusy}
      >
        {isCancelling ? (
          <>
            <Loader2 size={13} className="gc-spin" />
            <span>Cancelling...</span>
          </>
        ) : (
          <>
            <X size={13} />
            <span>Cancel</span>
          </>
        )}
      </button>
    </div>
  )
}

    if (status === 'IN_PROGRESS') {
      const isLoadingThisProgress = isRowBusy && busyAction.type === 'progress'
      const isStopping = isRowBusy && busyAction.type === 'stop'

      return (
        <div style={{ display: 'flex', alignItems: 'center', gap: '8px', flexWrap: 'wrap' }}>
          <button
            type="button"
            className="gc-btn gc-btn-secondary"
            style={compactBtnStyle}
            onClick={() => handleInspectProgress(session.id)}
            disabled={isAnyBusy}
          >
            {isLoadingThisProgress ? (
              <>
                <Loader2 size={13} className="gc-spin" />
                <span>Loading...</span>
              </>
            ) : (
              <>
                <Activity size={13} />
                <span>Progress</span>
              </>
            )}
          </button>

          <button
            type="button"
            className="gc-btn gc-btn-primary"
            style={{
              ...compactBtnStyle,
              backgroundColor: '#b42318',
              color: '#ffffff',
            }}
            onClick={() => handleStopSession(session.id)}
            disabled={isAnyBusy}
          >
            {isStopping ? (
              <>
                <Loader2 size={13} className="gc-spin" />
                <span>Stopping...</span>
              </>
            ) : (
              <>
                <Square size={13} />
                <span>Stop</span>
              </>
            )}
          </button>
        </div>
      )
    }

    const isLoadingThisProgress = isRowBusy && busyAction.type === 'progress'
    return (
      <button
        type="button"
        className="gc-btn gc-btn-secondary"
        style={compactBtnStyle}
        onClick={() => handleInspectProgress(session.id)}
        disabled={isAnyBusy}
      >
        {isLoadingThisProgress ? (
          <>
            <Loader2 size={13} className="gc-spin" />
            <span>Loading...</span>
          </>
        ) : (
          <>
            <Activity size={13} />
            <span>Progress</span>
          </>
        )}
      </button>
    )
  }

  const renderTable = () => {
    if (pageItem.id === 'vehicles') {
      return (
        <table className="gc-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Vehicle Number</th>
              <th>Battery (kWh)</th>
              <th>Current / Target</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((v) => (
              <tr key={v.id}>
                <td className="tabular-nums">#{v.id}</td>
                <td>{v.vehicleNumber}</td>
                <td className="tabular-nums">{v.batteryCapacity} kWh</td>
                <td className="tabular-nums">
                  {v.currentCharge}% → {v.targetCharge}%
                </td>
                <td>
                  <span className="gc-badge gc-badge-blue">{v.status || 'UNKNOWN'}</span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )
    }

    if (pageItem.id === 'stations') {
      return (
        <table className="gc-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Station Name</th>
              <th>Power Capacity</th>
              <th>Connector</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((s) => (
              <tr key={s.id}>
                <td className="tabular-nums">#{s.id}</td>
                <td>{s.stationName}</td>
                <td className="tabular-nums">{s.powerCapacity} kW</td>
                <td>{s.connectorType}</td>
                <td>
                  <span className="gc-badge gc-badge-cyan">{s.status}</span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )
    }

    if (pageItem.id === 'grid') {
      return (
        <table className="gc-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Depot Name</th>
              <th>Maximum Capacity</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((g) => (
              <tr key={g.id}>
                <td className="tabular-nums">#{g.id}</td>
                <td>{g.depotName}</td>
                <td className="tabular-nums">{g.maximumCapacity} kW</td>
              </tr>
            ))}
          </tbody>
        </table>
      )
    }

    if (pageItem.id === 'optimizer') {
      return (
        <table className="gc-table">
          <thead>
            <tr>
              <th>Vehicle</th>
              <th>Assigned Station</th>
              <th>Allocated Power</th>
              <th>Energy Required</th>
              <th>Est. Minutes</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((item, idx) => (
              <tr key={`${item.vehicleId}-${idx}`}>
                <td>{item.vehicleNumber}</td>
                <td>{item.stationName || 'Unassigned'}</td>
                <td className="tabular-nums">{item.allocatedPower} kW</td>
                <td className="tabular-nums">{Number(item.energyRequiredKWh || 0).toFixed(2)} kWh</td>
                <td className="tabular-nums">{item.estimatedChargingTimeMinutes} min</td>
                <td>
                  <span className="gc-badge gc-badge-blue">{item.status}</span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )
    }

    return (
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
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((s) => {
            const currentPct = safeNumber(s.currentCharge ?? s.startingCharge, 0)
            const targetPct = safeNumber(s.targetCharge, 0)
            const powerKw = safeNumber(s.chargingPower, 0)
            const energyKwh = safeNumber(s.energyDelivered, 0)

            return (
              <tr key={s.id}>
                <td className="tabular-nums">#{s.id}</td>
                <td>{s.vehicle?.vehicleNumber || '—'}</td>
                <td>{s.chargingStation?.stationName || '—'}</td>
                <td className="tabular-nums">{powerKw} kW</td>
                <td className="tabular-nums">
                  {currentPct.toFixed(1)}% → {targetPct}%
                </td>
                <td className="tabular-nums">{energyKwh.toFixed(2)} kWh</td>
                <td>
                  <span className={getStatusBadgeClass(s.status)}>{s.status || 'UNKNOWN'}</span>
                </td>
                <td>{renderSessionActions(s)}</td>
              </tr>
            )
          })}
        </tbody>
      </table>
    )
  }

  return (
    <section className="gc-card gc-panel" aria-label={pageItem.title}>
      <div className="gc-panel-header">
        <div>
          <h2 className="gc-panel-title">{pageItem.label} Workspace</h2>
          <p className="gc-panel-sub">
            Live module shell wired to the Spring Boot REST API without mocked metrics
          </p>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '10px', flexWrap: 'wrap' }}>
          {isSessionsPage && (
            <button
              type="button"
              className="gc-btn gc-btn-cyan"
              onClick={handleOpenToggle}
              disabled={!isConnected}
            >
              {isFormOpen ? <X size={15} /> : <Plus size={15} />}
              <span>{isFormOpen ? 'Close Form' : 'Create Session'}</span>
            </button>
          )}

          <button
            type="button"
            className="gc-btn gc-btn-primary"
            onClick={onRetry}
            disabled={isLoading}
          >
            <RefreshCw size={14} className={isLoading ? 'gc-spin' : ''} />
            <span>Refresh Data</span>
          </button>
        </div>
      </div>

      <div className="gc-endpoint-bar">
        <div>
          <strong>Target API Endpoint:</strong>{' '}
          <code className="gc-endpoint-code">
            {API_BASE_URL}
            {pageItem.endpoint}
          </code>
        </div>
        <span className={`gc-badge ${isConnected ? 'gc-badge-cyan' : 'gc-badge-muted'}`}>
          {isConnected ? `${rows.length} Records` : isLoading ? 'Connecting' : 'Unavailable'}
        </span>
      </div>

      {isSessionLifecycleView && successMessage && (
        <div
          role="status"
          style={{
            ...bannerBaseStyle,
            backgroundColor: '#e6fbfe',
            color: 'var(--gc-dark-navy)',
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <CheckCircle2 size={16} />
            <span>{successMessage}</span>
          </div>
          <button
            type="button"
            className="gc-btn gc-btn-secondary"
            onClick={() => setSuccessMessage('')}
            aria-label="Dismiss success message"
            style={{ padding: '4px 8px' }}
          >
            <X size={14} />
          </button>
        </div>
      )}

      {isSessionLifecycleView && actionError && (
        <div
          role="alert"
          style={{
            ...bannerBaseStyle,
            backgroundColor: '#feecec',
            color: '#b42318',
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <AlertTriangle size={16} />
            <span>{actionError}</span>
          </div>
          <button
            type="button"
            className="gc-btn gc-btn-secondary"
            onClick={() => setActionError('')}
            aria-label="Dismiss error message"
            style={{ padding: '4px 8px' }}
          >
            <X size={14} />
          </button>
        </div>
      )}

      {isSessionsPage && isConnected && isFormOpen && renderCreateSessionForm()}

      {isSessionLifecycleView && isConnected && renderLiveProgressPanel()}

      {isLoading ? (
        <StatePanel
          state="loading"
          title={`Loading ${pageItem.label.toLowerCase()}`}
          description={`Requesting ${pageItem.endpoint} from ${API_BASE_URL}.`}
        />
      ) : !isConnected ? (
        <StatePanel
          state="error"
          title={`${pageItem.label} data unavailable`}
          description={errorMessage}
          onRetry={onRetry}
        />
      ) : rows.length === 0 ? (
        <StatePanel
          state="empty"
          title={`No ${pageItem.label.toLowerCase()} records available`}
          description={`The backend returned zero records for ${pageItem.endpoint}.`}
          onRetry={onRetry}
          retryLabel="Check Again"
        />
      ) : (
        <div className="gc-table-wrap">{renderTable()}</div>
      )}
    </section>
  )
}

export default ModuleWorkspace
