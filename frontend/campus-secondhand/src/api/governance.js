import { readSession } from './session'

const base = import.meta.env.VITE_API_BASE || '/api'

export async function governance(path, body, method = body ? 'POST' : 'GET') {
  const { token } = readSession()
  const headers = { 'Content-Type': 'application/json' }
  if (token) headers.Authorization = `Bearer ${token}`
  const response = await fetch(`${base}/governance/${path}`, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  })
  const result = await response.json()
  if (!response.ok || result.code !== 200) throw new Error(result.message || '请求失败')
  return result.data
}
