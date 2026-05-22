export default function SeverityCircle({ score }) {
  const pct = (score / 10) * 100
  const radius = 36
  const circumference = 2 * Math.PI * radius
  const strokeDash = (pct / 100) * circumference
  const color = score >= 8 ? '#dc2626' : score >= 6 ? '#f97316' : score >= 4 ? '#eab308' : '#22c55e'

  return (
    <div className="flex flex-col items-center gap-1">
      <svg width="96" height="96" className="-rotate-90">
        <circle cx="48" cy="48" r={radius} fill="none" stroke="#e5e7eb" strokeWidth="8" />
        <circle
          cx="48" cy="48" r={radius} fill="none"
          stroke={color} strokeWidth="8"
          strokeDasharray={`${strokeDash} ${circumference}`}
          strokeLinecap="round"
        />
      </svg>
      <div className="-mt-16 flex flex-col items-center" style={{ marginTop: '-80px' }}>
        <span className="text-2xl font-bold" style={{ color }}>{score}</span>
        <span className="text-xs text-gray-500">/ 10</span>
      </div>
      <p className="text-sm text-gray-600 mt-14">Severity Score</p>
    </div>
  )
}
