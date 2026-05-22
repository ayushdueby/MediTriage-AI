import axios from 'axios'

// For mobile builds, set VITE_API_BASE_URL to your deployed Railway URL before running: npm run build
// e.g. VITE_API_BASE_URL=https://your-app.railway.app npm run build
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://10.0.2.2:8080',
})

export const analyzeSymptoms = (data) => api.post('/api/triage/analyze', data)
export const getHistory = () => api.get('/api/triage/history')
export const getAnalysisById = (id) => api.get(`/api/triage/${id}`)
export const getAnalyticsSummary = () => api.get('/api/analytics/summary')
export const getAnalyticsTrends = () => api.get('/api/analytics/trends')
export const getNearbyDoctors = (specialty, lat, lng) =>
  api.get('/api/doctors/nearby', { params: { specialty, lat, lng } })
