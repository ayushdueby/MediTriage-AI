import { useEffect, useState } from 'react'
import { getAnalyticsSummary, getAnalyticsTrends } from '../services/api'
import {
  PieChart, Pie, Cell, Tooltip, ResponsiveContainer,
  BarChart, Bar, XAxis, YAxis, CartesianGrid,
  LineChart, Line
} from 'recharts'

const SEVERITY_COLORS = { CRITICAL: '#dc2626', HIGH: '#f97316', MODERATE: '#eab308', LOW: '#22c55e' }

export default function AnalyticsPage() {
  const [summary, setSummary] = useState(null)
  const [trends, setTrends] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([getAnalyticsSummary(), getAnalyticsTrends()])
      .then(([{ data: s }, { data: t }]) => { setSummary(s); setTrends(t) })
      .finally(() => setLoading(false))
  }, [])

  if (loading) return (
    <div className="flex items-center justify-center min-h-screen">
      <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-700" />
    </div>
  )

  const severityPieData = summary
    ? Object.entries(summary.severityBreakdown || {}).map(([name, value]) => ({ name, value }))
    : []

  const specialtyBarData = summary?.topSpecialties?.map(s => ({
    name: s.specialty.length > 14 ? s.specialty.slice(0, 14) + '…' : s.specialty,
    count: s.count
  })) || []

  const topSpecialty = summary?.topSpecialties?.[0]?.specialty || '—'

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold text-gray-900 mb-8">Analytics Dashboard</h1>

      {/* Summary cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
        {[
          { label: 'Total Analyses', value: summary?.totalAnalyses ?? 0, color: 'text-blue-700' },
          { label: 'Avg Severity Score', value: summary?.averageSeverityScore?.toFixed(1) ?? '0.0', color: 'text-orange-600' },
          { label: 'Red Flag Rate', value: `${((summary?.redFlagRate ?? 0) * 100).toFixed(0)}%`, color: 'text-red-600' },
          { label: 'Top Specialty', value: topSpecialty, color: 'text-green-700', small: true },
        ].map(({ label, value, color, small }) => (
          <div key={label} className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
            <p className="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">{label}</p>
            <p className={`font-bold ${color} ${small ? 'text-lg' : 'text-3xl'}`}>{value}</p>
          </div>
        ))}
      </div>

      <div className="grid lg:grid-cols-2 gap-6 mb-6">
        {/* Severity Pie */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
          <h3 className="text-base font-semibold text-gray-700 mb-4">Severity Breakdown</h3>
          {severityPieData.length > 0 ? (
            <ResponsiveContainer width="100%" height={260}>
              <PieChart>
                <Pie data={severityPieData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={90} label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}>
                  {severityPieData.map((entry) => (
                    <Cell key={entry.name} fill={SEVERITY_COLORS[entry.name] || '#94a3b8'} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          ) : <EmptyChart />}
        </div>

        {/* Specialty Bar */}
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
          <h3 className="text-base font-semibold text-gray-700 mb-4">Top Specialties</h3>
          {specialtyBarData.length > 0 ? (
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={specialtyBarData} margin={{ top: 5, right: 10, left: 0, bottom: 20 }}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} />
                <XAxis dataKey="name" tick={{ fontSize: 11 }} angle={-20} textAnchor="end" />
                <YAxis allowDecimals={false} />
                <Tooltip />
                <Bar dataKey="count" fill="#1d4ed8" radius={[4,4,0,0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : <EmptyChart />}
        </div>
      </div>

      {/* Trend Line */}
      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
        <h3 className="text-base font-semibold text-gray-700 mb-4">Daily Analyses (Last 30 Days)</h3>
        {trends.length > 0 ? (
          <ResponsiveContainer width="100%" height={200}>
            <LineChart data={trends} margin={{ top: 5, right: 20, left: 0, bottom: 5 }}>
              <CartesianGrid strokeDasharray="3 3" vertical={false} />
              <XAxis dataKey="date" tick={{ fontSize: 10 }} tickFormatter={(d) => d.slice(5)} interval={4} />
              <YAxis allowDecimals={false} />
              <Tooltip labelFormatter={(d) => `Date: ${d}`} />
              <Line type="monotone" dataKey="count" stroke="#1d4ed8" strokeWidth={2} dot={false} />
            </LineChart>
          </ResponsiveContainer>
        ) : <EmptyChart />}
      </div>
    </div>
  )
}

function EmptyChart() {
  return (
    <div className="flex items-center justify-center h-40 text-gray-400">
      <p>No data yet. Analyze some symptoms to see charts.</p>
    </div>
  )
}
