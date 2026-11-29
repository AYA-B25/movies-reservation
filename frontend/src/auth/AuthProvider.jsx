import { useCallback, useEffect, useMemo, useState } from 'react'
import { api } from '../api'
import { setToken, setUnauthorizedHandler } from '../api/client'
import { AuthContext } from './AuthContext'

const STORAGE_KEY = 'reelseat.session'

// Reads the saved session and drops it if the token has expired.
function readSession() {
  try {
    const session = JSON.parse(localStorage.getItem(STORAGE_KEY))
    if (session && session.expiresAt > Date.now()) {
      setToken(session.token)
      return session
    }
    localStorage.removeItem(STORAGE_KEY)
  } catch {
    // storage is unavailable: the user simply has to sign in again
  }
  return null
}

function writeSession(session) {
  setToken(session?.token ?? null)
  try {
    if (session) localStorage.setItem(STORAGE_KEY, JSON.stringify(session))
    else localStorage.removeItem(STORAGE_KEY)
  } catch {
    // the session then lasts only until the page is reloaded
  }
}

export default function AuthProvider({ children }) {
  const [session, setSession] = useState(readSession)

  const open = useCallback((response) => {
    const next = {
      token: response.accessToken,
      user: response.user,
      expiresAt: Date.now() + response.expiresIn * 1000,
    }
    writeSession(next)
    setSession(next)
  }, [])

  const close = useCallback(() => {
    writeSession(null)
    setSession(null)
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(close)
  }, [close])

  const value = useMemo(
    () => ({
      user: session?.user ?? null,
      login: async (credentials) => open(await api.login(credentials)),
      register: async (details) => open(await api.register(details)),
      logout: close,
    }),
    [session, open, close],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
