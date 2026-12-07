export function clearSession() {
  for (const storage of [localStorage, sessionStorage]) {
    for (const key of ['token', 'user', 'username']) {
      storage.removeItem(key)
    }
  }
}

export function saveSession(token, user, remember) {
  clearSession()
  const storage = remember ? localStorage : sessionStorage
  storage.setItem('token', token)
  storage.setItem('user', JSON.stringify(user))
}

export function readSession() {
  const storage = localStorage.getItem('token') ? localStorage : sessionStorage
  const token = storage.getItem('token')
  try {
    return { token, user: JSON.parse(storage.getItem('user')) }
  } catch {
    return { token, user: null }
  }
}

function accountKey(key) {
  const { token, user } = readSession()
  return token && user?.id != null ? `account:${user.id}:${key}` : null
}

export const accountStorage = {
  getItem(key) {
    const scoped = accountKey(key)
    return scoped ? localStorage.getItem(scoped) : null
  },
  setItem(key, value) {
    const scoped = accountKey(key)
    if (scoped) localStorage.setItem(scoped, value)
  },
  removeItem(key) {
    const scoped = accountKey(key)
    if (scoped) localStorage.removeItem(scoped)
  },
}
