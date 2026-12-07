const BASE = import.meta.env.VITE_API_BASE || '/api/auth'

async function request(path, options = {}) {
  let res
  try {
    res = await fetch(`${BASE}${path}`, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    })
  } catch (cause) {
    throw new Error('无法连接验收站，请检查当前 Wi-Fi 后重试。', { cause })
  }
  const data = await res.json().catch(() => null)
  if (!res.ok || (typeof data?.code === 'number' && data.code !== 200)) {
    const err = new Error(data?.code != null
      ? (data.message || '操作未成功，请重试。')
      : res.status === 400 ? '请检查填写的信息是否符合要求。' : `服务暂时不可用（HTTP ${res.status}）。`)
    err.response = data
    throw err
  }
  if (data === null) throw new Error('服务器返回异常，请稍后重试。')
  return typeof data.code === 'number' ? data.data : data
}

export async function login({ username, password }) {
  return await request('/login', { method: 'POST', body: JSON.stringify({ username, password }) })
}

export async function register({ username, email, password, confirmPassword }) {
  return await request('/register', { method: 'POST', body: JSON.stringify({ username, email, password, confirmPassword }) })
}

export async function forgotPassword({ email }) {
  const body = new URLSearchParams()
  body.append('email', email)
  return await request('/forgot-password', { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body })
}

export async function logout() {
  return await request('/logout', { method: 'POST' })
}

export default { login, register, forgotPassword, logout }
