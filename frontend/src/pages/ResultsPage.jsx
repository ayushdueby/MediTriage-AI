import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getAnalysisById, getNearbyDoctors } from '../services/api'
import SeverityBadge from '../components/SeverityBadge'
import SeverityCircle from '../components/SeverityCircle'

export default function ResultsPage() {
  const { id } = useParams()
  const [data, setData] = useState(null)
  const [doctors, setDoctors] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getAnalysisById(id).then(({ data: d }) => {
      setData(d)
      if (d.recommendedSpecialty && d.userLatitude && d.userLongitude) {
        getNearbyDoctors(d.recommendedSpecialty, d.userLatitude, d.userLongitude)
          .then(({ data: doc }) => setDoctors(doc))
          .catch(() => {})
      }
    }).finally(() => setLoading(false))
  }, [id])

  if (loading) return (
    <div className="flex items-center justify-center min-h-screen">
      <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-700" />
    </div>
  )

  if (!data) return (
    <div className="flex items-center justify-center min-h-screen">
      <p className="text-gray-500">Analysis not found.</p>
    </div>
  )

  const severityColors = {
    CRITICAL: 'bg-red-50 border-red-200',
    HIGH: 'bg-orange-50 border-orange-200',
    MODERATE: 'bg-yellow-50 border-yellow-200',
    LOW: 'bg-green-50 border-green-200',
  }

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <div className="flex items-center gap-4 mb-8">
        <Link to="/" className="text-blue-700 hover:underline text-sm">← New Analysis</Link>
        <Link to="/history" className="text-blue-700 hover:underline text-sm">View History</Link>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        {/* Left column */}
        <div className="space-y-5">
          {/* Severity header */}
          <div className={`rounded-2xl border p-6 ${severityColors[data.severity] || 'bg-gray-50 border-gray-200'}`}>
            <div className="flex items-center justify-between flex-wrap gap-4">
              <div>
                <p className="text-sm text-gray-500 font-medium mb-1">Triage Result</p>
                <SeverityBadge severity={data.severity} large />
              </div>
              <SeverityCircle score={data.severityScore} />
            </div>
          </div>

          {/* Specialty */}
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
            <h3 className="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-1">Recommended Specialist</h3>
            <p className="text-xl font-bold text-gray-900">{data.recommendedSpecialty}</p>
            {data.specialtyReason && <p className="text-sm text-gray-500 mt-1">{data.specialtyReason}</p>}
          </div>

          {/* Urgency */}
          <div className="bg-blue-50 border border-blue-200 rounded-2xl p-6">
            <h3 className="text-xs font-semibold text-blue-400 uppercase tracking-wider mb-2">What to do now</h3>
            <p className="text-blue-900 font-medium">{data.urgencyMessage}</p>
          </div>

          {/* Red Flags */}
          {data.redFlags && data.redFlags.length > 0 && (
            <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
              <h3 className="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-3">Warning Signs</h3>
              <ul className="space-y-2">
                {data.redFlags.map((flag, i) => (
                  <li key={i} className="flex items-start gap-2 text-red-700">
                    <span className="mt-0.5 text-red-500 text-sm">⚠</span>
                    <span className="text-sm">{flag}</span>
                  </li>
                ))}
              </ul>
            </div>
          )}

          {/* Suggested Tests */}
          {data.suggestedTests && data.suggestedTests.length > 0 && (
            <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
              <h3 className="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-3">Suggested Tests</h3>
              <ul className="space-y-2">
                {data.suggestedTests.map((test, i) => (
                  <li key={i} className="flex items-center gap-2 text-gray-700">
                    <span className="text-blue-500">🔬</span>
                    <span className="text-sm">{test}</span>
                  </li>
                ))}
              </ul>
            </div>
          )}

          {/* Home Remedies */}
          {data.homeRemedies && data.homeRemedies.length > 0 && (
            <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
              <h3 className="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-3">Home Care Tips</h3>
              <ul className="space-y-2">
                {data.homeRemedies.map((remedy, i) => (
                  <li key={i} className="flex items-center gap-2 text-gray-700">
                    <span className="text-green-500">🌿</span>
                    <span className="text-sm">{remedy}</span>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>

        {/* Right column — Doctor finder */}
        <div className="space-y-5">
          <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6 sticky top-20">
            <h3 className="text-lg font-bold text-gray-900 mb-4">Find Nearby {data.recommendedSpecialty}s</h3>

            <div className="bg-gray-100 rounded-xl flex items-center justify-center h-48 mb-4 relative overflow-hidden">
              <div className="text-center">
                <div className="text-5xl mb-2">📍</div>
                <p className="text-gray-500 text-sm">Map placeholder</p>
                {data.userLatitude && (
                  <p className="text-xs text-gray-400 mt-1">{data.userLatitude}, {data.userLongitude}</p>
                )}
              </div>
            </div>

            {doctors ? (
              <a
                href={doctors.googleMapsUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="block w-full bg-blue-700 hover:bg-blue-800 text-white text-center font-semibold py-3 rounded-xl transition-colors"
              >
                Open in Google Maps →
              </a>
            ) : (
              <a
                href={`https://www.google.com/maps/search/${encodeURIComponent(data.recommendedSpecialty + ' near me')}`}
                target="_blank"
                rel="noopener noreferrer"
                className="block w-full bg-blue-700 hover:bg-blue-800 text-white text-center font-semibold py-3 rounded-xl transition-colors"
              >
                Find {data.recommendedSpecialty}s near me →
              </a>
            )}

            <div className="mt-4 pt-4 border-t border-gray-100 space-y-2">
              <p className="text-xs text-gray-500">
                <span className="font-medium">Analyzed on:</span> {new Date(data.createdAt).toLocaleString()}
              </p>
              <p className="text-xs text-gray-500">
                <span className="font-medium">Session:</span> {data.sessionId?.slice(0, 8)}...
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
