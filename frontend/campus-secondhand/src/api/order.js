const BASE = import.meta.env.VITE_API_BASE || '/api'

async function request(path, options = {}) {
  const token = localStorage.getItem('token') || sessionStorage.getItem('token')
  const headers = { 'Content-Type': 'application/json' }
  if (token) headers.Authorization = `Bearer ${token}`

  const response = await fetch(`${BASE}${path}`, { ...options, headers })
  const data = await response.json()
  if (!response.ok || data.code !== 200) {
    throw new Error(data.message || `HTTP ${response.status}`)
  }
  return data
}

export function getSellerReputation(sellerId, page = 1) {
  return request(`/orders/sellers/${sellerId}/reputation?page=${page}`)
}

export function submitSellerReview(orderId, review) {
  return request(`/orders/${orderId}/review`, {
    method: 'POST',
    body: JSON.stringify(review),
  })
}

export function getOrderList() {
  return request('/orders/my')
}

export function confirmOrder(orderId) {
  return request(`/orders/${orderId}/confirm`, { method: 'PUT' })
}

export function cancelOrder(orderId) {
  return request(`/orders/${orderId}/cancel`, { method: 'PUT' })
}

export function createOrder(productId, quantity = 1) {
  return request('/orders', {
    method: 'POST',
    body: JSON.stringify({ productId, quantity }),
  })
}

export function getSandboxCapabilities() {
  return request('/payments/alipay-sandbox/capabilities')
}

export function startSandboxCheckout(orderId) {
  return request(`/payments/alipay-sandbox/${orderId}/checkout`, { method: 'POST' })
}

export function querySandboxPayment(orderId) {
  return request(`/payments/alipay-sandbox/${orderId}/refresh`, { method: 'POST' })
}
