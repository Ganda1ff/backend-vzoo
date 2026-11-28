import {createContext, useContext, useEffect, useState, type PropsWithChildren} from 'react'
import {authApi, refreshAccessToken, type Credentials, type Profile, type Signup} from '../api/auth'

type AuthState = {
  user: Profile | null; loading: boolean;
  login(data: Credentials): Promise<void>; signup(data: Signup): Promise<void>; logout(): Promise<void>;
  isAdmin: boolean
}
const AuthContext = createContext<AuthState | null>(null)
export function AuthProvider({children}: PropsWithChildren) {
  const [user, setUser] = useState<Profile | null>(null)
  const [loading, setLoading] = useState(true)
  useEffect(() => {
    const expired = () => setUser(null)
    window.addEventListener('vzoo-auth-expired', expired)
    return () => window.removeEventListener('vzoo-auth-expired', expired)
  }, [])
  useEffect(() => {
    let active = true
    void (async () => {
      try {
        if (await refreshAccessToken()) {
          const me = await authApi.whoami()
          if (active) setUser(me)
        }
      } catch { if (active) setUser(null) }
      finally { if (active) setLoading(false) }
    })()
    return () => {active = false}
  }, [])
  async function login(data: Credentials) {
    await authApi.login(data)
    setUser(await authApi.whoami())
  }
  async function signup(data: Signup) {
    await authApi.signup(data)
    await login({login: data.login, password: data.password})
  }
  async function logout() {
    try { await authApi.logout() } finally { setUser(null) }
  }
  return <AuthContext.Provider value={{user, loading, login, signup, logout, isAdmin: user?.roles.includes('ADMIN') ?? false}}>{children}</AuthContext.Provider>
}
export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('AuthProvider отсутствует')
  return context
}
