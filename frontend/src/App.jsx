import { useCallback, useEffect, useMemo, useState } from 'react'
import axios from 'axios'
import './App.css'
import HeroPanel from './components/HeroPanel'
import ModuleWorkspace from './components/ModuleWorkspace'
import OverviewDashboard from './components/OverviewDashboard'
import Sidebar from './components/Sidebar'
import TopBar from './components/TopBar'
import { API_BASE_URL, NAV_ITEMS } from './data/navigation'

const INITIAL_DATA = {
  vehicles: [],
  stations: [],
  sessions: [],
  gridCapacities: [],
  schedule: [],
}

function formatDepotDateTime(date) {
  return new Intl.DateTimeFormat('en-IN', {
    dateStyle: 'medium',
    timeStyle: 'medium',
  }).format(date)
}

function App() {
  const [activePage, setActivePage] = useState('overview')
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const [notificationsOpen, setNotificationsOpen] = useState(false)
  const [now, setNow] = useState(() => new Date())

  const [connectionState, setConnectionState] = useState('loading')
  const [errorMessage, setErrorMessage] = useState('')
  const [fleetData, setFleetData] = useState(INITIAL_DATA)

  const activeItem = useMemo(
    () => NAV_ITEMS.find((item) => item.id === activePage) || NAV_ITEMS[0],
    [activePage],
  )

  useEffect(() => {
    const timer = setInterval(() => {
      setNow(new Date())
    }, 1000)

    return () => clearInterval(timer)
  }, [])

  const loadFleetData = useCallback(async (signal) => {
    try {
      const client = axios.create({
        baseURL: API_BASE_URL,
        timeout: 2500,
      })

      const [vehiclesRes, stationsRes, sessionsRes, gridRes, scheduleRes] = await Promise.all([
        client.get('/api/vehicles', { signal }),
        client.get('/api/stations', { signal }),
        client.get('/api/charging-sessions', { signal }),
        client.get('/api/grid-capacity', { signal }),
        client.get('/api/charging-schedule', { signal }),
      ])

      if (signal?.aborted) {
        return
      }

      setFleetData({
        vehicles: Array.isArray(vehiclesRes.data) ? vehiclesRes.data : [],
        stations: Array.isArray(stationsRes.data) ? stationsRes.data : [],
        sessions: Array.isArray(sessionsRes.data) ? sessionsRes.data : [],
        gridCapacities: Array.isArray(gridRes.data) ? gridRes.data : [],
        schedule: Array.isArray(scheduleRes.data) ? scheduleRes.data : [],
      })
      setErrorMessage('')
      setConnectionState('connected')
    } catch (error) {
      if (axios.isCancel(error) || signal?.aborted) {
        return
      }
      setFleetData(INITIAL_DATA)
      setConnectionState('error')
      setErrorMessage(
        `Backend API at ${API_BASE_URL} is currently unreachable or CORS is not yet configured. Metrics remain marked unavailable until connected.`,
      )
    }
  }, [])

  const handleRefresh = useCallback(() => {
    setConnectionState('loading')
    setErrorMessage('')
    loadFleetData()
  }, [loadFleetData])

  useEffect(() => {
    const controller = new AbortController()
    const timer = setTimeout(() => {
      loadFleetData(controller.signal)
    }, 0)

    return () => {
      clearTimeout(timer)
      controller.abort()
    }
  }, [loadFleetData])

  const notifications = useMemo(() => {
    if (connectionState === 'error') {
      return [
        {
          id: 'backend-offline',
          message: `Cannot reach Spring Boot backend at ${API_BASE_URL}. Metrics are withheld until live API connection succeeds.`,
          source: 'API Connectivity Monitor',
        },
      ]
    }

    if (connectionState === 'loading') {
      return [
        {
          id: 'backend-checking',
          message: `Checking live backend status at ${API_BASE_URL}...`,
          source: 'API Connectivity Monitor',
        },
      ]
    }

    return []
  }, [connectionState])

  const heroSystemStatus =
    connectionState === 'connected'
      ? 'CONNECTED · LIVE TELEMETRY'
      : connectionState === 'loading'
        ? 'CHECKING BACKEND API'
        : 'SHELL READY · BACKEND UNAVAILABLE'

  return (
    <div className="gc-shell">
      <Sidebar
        activePage={activePage}
        onSelectPage={(pageId) => {
          setActivePage(pageId)
          setNotificationsOpen(false)
        }}
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
      />

      <div className="gc-main-wrapper">
        <TopBar
          activeItem={activeItem}
          connectionState={connectionState}
          onOpenMenu={() => setSidebarOpen(true)}
          onRefresh={handleRefresh}
          notificationsOpen={notificationsOpen}
          onToggleNotifications={() => setNotificationsOpen((prev) => !prev)}
          notifications={notifications}
        />

        <main className="gc-content">
          <HeroPanel
            category={activeItem.category}
            title={activeItem.title}
            description={activeItem.description}
            systemStatus={heroSystemStatus}
            formattedDateTime={formatDepotDateTime(now)}
          />

          {activePage === 'overview' ? (
            <OverviewDashboard
              connectionState={connectionState}
              errorMessage={errorMessage}
              data={fleetData}
              onRetry={handleRefresh}
              onNavigate={setActivePage}
            />
          ) : (
            <ModuleWorkspace
              pageItem={activeItem}
              connectionState={connectionState}
              errorMessage={errorMessage}
              data={fleetData}
              onRetry={handleRefresh}
            />
          )}
        </main>
      </div>
    </div>
  )
}

export default App
