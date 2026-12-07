import { readSession } from './session'

const BASE = import.meta.env.VITE_API_BASE || '/api'

async function request(path, method = 'GET', body) {
  const { token } = readSession()
  if (!token) throw new Error('请先登录')
  const response = await fetch(`${BASE}/favorites${path}`, {
    method,
    headers: { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  })
  const result = await response.json()
  if (!response.ok || result.code !== 200) {
    throw new Error(result.message || '收藏操作失败')
  }
  return result.data
}

export const getFavorites = () => request('/my')
export const addFavorite = productId => request('', 'POST', { productId })
export const deleteFavorite = id => request(`/${id}`, 'DELETE')
