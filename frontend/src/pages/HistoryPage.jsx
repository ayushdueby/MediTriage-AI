import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getHistory } from '../services/api'
import SeverityBadge from '../components/SeverityBadge'

export default function HistoryPage() {
  const [records, setRecords] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getHistory().then(({ data }) => setRecords(data)).finally(() => setLoading(false))
  }, [])

  if (loading) return (
    <div className="flex items-center justify-center min-h-screen">
      <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-700" />
    </div>
  )

  return (
    <div className="max-w-6xl mx-auto px-4 py-8">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Analysis History</h1>
          <p className="text-gray-500 mt-1">{records.length} total analyses</p>
        </div>
        <Link to="/" className="bg-blue-700 hover:bg-blue-800 text-white px-4 py-2 rounded-xl text-sm font-medium transition-colors">
          + New Analysis
        </Link>
      </div>

      {records.length === 0 ? (
        <div className="text-center py-24">
          <div className="text-6xl mb-4">📋</div>
          <p className="text-xl text-gray-500">No analyses yet</p>
          <p className="text-gray-400 mt-2">Start by analyzing your symptoms on the home page.</p>
          <Link to="/" className="inline-block mt-6 bg-blue-700 text-white px-6 py-3 rounded-xl font-medium hover:bg-blue-800 transition-colors">
            Analyze Symptoms
          </Link>
        </div>
      ) : (
        <div className="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-50">
                <tr>
                  {['Date', 'Symptoms', 'Specialty', 'Severity', 'Score', 'Actions'].map(h => (
                    <th key={h} className="text-left px-6 py-4 text-xs font-semibold text-gray-500 uppercase tracking-wider">
                      {h}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {records.map((r) => (
                  <tr key={r.id} className="hover:bg-gray-50 transition-colors">
                    <td className="px-6 py-4 text-sm text-gray-500 whitespace-nowrap">
                      {new Date(r.createdAt).toLocaleDateString()}<br/>
                      <span className="text-xs text-gray-400">{new Date(r.createdAt).toLocaleTimeString()}</span>
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-700 max-w-xs">
                      <span title={r.symptoms}>
                        {r.symptoms?.length > 50 ? r.symptoms.slice(0, 50) + '…' : r.symptoms}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-700 whitespace-nowrap">{r.recommendedSpecialty}</td>
                    <td className="px-6 py-4"><SeverityBadge severity={r.severity} /></td>
                    <td className="px-6 py-4 text-sm font-semibold text-gray-900">{r.severityScore}/10</td>
                    <td className="px-6 py-4">
                      <Link
                        to={`/results/${r.id}`}
                        className="text-blue-700 hover:underline text-sm font-medium"
                      >
                        View Details →
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  )
}
