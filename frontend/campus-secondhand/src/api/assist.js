const base = import.meta.env.VITE_API_BASE || '/api'

async function request(path, body) {
  const headers = { 'Content-Type': 'application/json' }
  const token = localStorage.getItem('token') || sessionStorage.getItem('token')
  if (token) headers.Authorization = `Bearer ${token}`
  const response = await fetch(`${base}/assist/${path}`, {
    method: body ? 'POST' : 'GET',
    headers,
    body: body ? JSON.stringify(body) : undefined,
    signal: AbortSignal.timeout(2500),
  })
  const result = await response.json()
  if (!response.ok || result.code !== 200) throw new Error(result.message || '服务暂不可用')
  return result.data
}

export const suggestProduct = (title, description) => request('product', { title, description })
export const askFaq = question => request('faq', { question })
export const loadRecommendations = () => request('recommendations')
