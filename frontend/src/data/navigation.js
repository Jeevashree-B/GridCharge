export const NAV_ITEMS = [
  {
    id: 'overview',
    label: 'Overview',
    category: 'Fleet Operations',
    title: 'Depot Charging Overview',
    description:
      'Unified operational view of EV fleet readiness, charger availability, active sessions, and depot grid utilization.',
    endpoint: '/api/vehicles, /api/stations, /api/charging-sessions, /api/grid-capacity',
  },
  {
    id: 'vehicles',
    label: 'Vehicles',
    category: 'Fleet Registry',
    title: 'EV Fleet Management',
    description:
      'Monitor registered electric vehicles, battery capacities, state of charge, target levels, and departure schedules.',
    endpoint: '/api/vehicles',
  },
  {
    id: 'stations',
    label: 'Charging Stations',
    category: 'Charger Infrastructure',
    title: 'Charging Stations',
    description:
      'Inspect charger bays, connector standards, rated kW output capacity, and live availability status.',
    endpoint: '/api/stations',
  },
  {
    id: 'grid',
    label: 'Grid Capacity',
    category: 'Power Envelope',
    title: 'Depot Grid Capacity',
    description:
      'Configure site transformer limits and track real-time kW headroom against active charging demand.',
    endpoint: '/api/grid-capacity',
  },
  {
    id: 'sessions',
    label: 'Charging Sessions',
    category: 'Session Ledger',
    title: 'Charging Sessions',
    description:
      'Create, start, stop, and review scheduled, active, completed, and cancelled charging sessions.',
    endpoint: '/api/charging-sessions',
  },
  {
    id: 'optimizer',
    label: 'Schedule Optimizer',
    category: 'Dispatch Planning',
    title: 'Charging Schedule Optimizer',
    description:
      'Generate grid-aware charging assignments prioritized by departure deadlines and station capacity.',
    endpoint: '/api/charging-schedule',
  },
  {
    id: 'monitoring',
    label: 'Live Monitoring',
    category: 'Telemetry Stream',
    title: 'Live Charging Simulation Monitor',
    description:
      'Track real-time session progress, energy delivered in kWh, elapsed time, and automatic completion events.',
    endpoint: '/api/charging-sessions/active',
  },
]

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/'
