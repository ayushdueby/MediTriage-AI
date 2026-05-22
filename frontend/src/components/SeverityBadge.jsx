const config = {
  CRITICAL: { bg: 'bg-red-600', text: 'text-white', label: 'CRITICAL', pulse: true },
  HIGH: { bg: 'bg-orange-500', text: 'text-white', label: 'HIGH' },
  MODERATE: { bg: 'bg-yellow-400', text: 'text-gray-900', label: 'MODERATE' },
  LOW: { bg: 'bg-green-500', text: 'text-white', label: 'LOW' },
}

export default function SeverityBadge({ severity, large = false }) {
  const c = config[severity] || config.MODERATE
  const size = large ? 'px-4 py-2 text-lg font-bold' : 'px-2 py-1 text-xs font-semibold'
  return (
    <span className={`inline-block rounded-full ${size} ${c.bg} ${c.text} ${c.pulse ? 'pulse-critical' : ''}`}>
      {c.label}
    </span>
  )
}
