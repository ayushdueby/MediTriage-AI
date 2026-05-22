import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { analyzeSymptoms } from '../services/api'

export default function HomePage() {
  const [symptoms, setSymptoms] = useState('')
  const [lat, setLat] = useState('28.6139')
  const [lng, setLng] = useState('77.2090')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!symptoms.trim()) { setError('Please describe your symptoms.'); return }
    setError('')
    setLoading(true)
    try {
      const { data } = await analyzeSymptoms({ symptoms, latitude: parseFloat(lat), longitude: parseFloat(lng) })
      navigate(`/results/${data.id}`)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to analyze symptoms. Is the backend running?')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-2xl">
        <div className="text-center mb-10">
          <div className="inline-flex items-center justify-center w-20 h-20 rounded-full bg-blue-100 mb-4">
            <span className="text-4xl text-blue-700">+</span>
          </div>
          <h1 className="text-4xl font-bold text-gray-900">MediTriage AI</h1>
          <p className="mt-2 text-gray-500 text-lg">Describe your symptoms and get instant AI-powered triage guidance</p>
        </div>

        <form onSubmit={handleSubmit} className="bg-white rounded-2xl shadow-lg p-8 space-y-6">
          <div>
            <label className="block text-sm font-semibold text-gray-700 mb-2">Describe your symptoms</label>
            <textarea
              value={symptoms}
              onChange={(e) => setSymptoms(e.target.value)}
              rows={5}
              placeholder="e.g. chest pain, shortness of breath, dizziness for the past 2 hours..."
              className="w-full border border-gray-300 rounded-xl px-4 py-3 text-gray-900 placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent resize-none"
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-2">Latitude</label>
              <input
                type="number" step="any" value={lat} onChange={(e) => setLat(e.target.value)}
                className="w-full border border-gray-300 rounded-xl px-4 py-2 text-gray-900 focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
            <div>
              <label className="block text-sm font-semibold text-gray-700 mb-2">Longitude</label>
              <input
                type="number" step="any" value={lng} onChange={(e) => setLng(e.target.value)}
                className="w-full border border-gray-300 rounded-xl px-4 py-2 text-gray-900 focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
          </div>

          {error && (
            <div className="bg-red-50 border border-red-200 rounded-lg px-4 py-3 text-red-700 text-sm">{error}</div>
          )}

          <button
            type="submit" disabled={loading}
            className="w-full bg-blue-700 hover:bg-blue-800 disabled:bg-blue-400 text-white font-semibold py-3 rounded-xl transition-colors flex items-center justify-center gap-3"
          >
            {loading ? (
              <>
                <svg className="animate-spin h-5 w-5 text-white" fill="none" viewBox="0 0 24 24">
                  <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"/>
                  <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                </svg>
                AI is analyzing your symptoms...
              </>
            ) : 'Analyze Symptoms'}
          </button>
        </form>

        <p className="text-center text-xs text-gray-400 mt-6">
          This tool provides general guidance only. Always consult a qualified healthcare professional for medical advice.
        </p>
      </div>
    </div>
  )
}
