const SERVER = 'http://localhost:8080'
let accessToken: string | null = null
let inflightRefresh: Promise<boolean> | null = null
export type Profile = {login: string; roles: string[]}
export type Credentials = {login: string; password: string}
export type Signup = Credentials & {confirmPassword: string}
export const setAccessToken = (value: string | null) => { accessToken = value }
export const getAccessToken = () => accessToken

async function renew(): Promise<boolean> {
  try {
    const res = await fetch(`${SERVER}/auth/refresh`, {method: 'POST', credentials: 'include'})
    if (!res.ok) {
      if (accessToken) window.dispatchEvent(new Event('vzoo-auth-expired'))
      accessToken = null
      return false
    }
    const data: {accessToken: string} = await res.json()
    accessToken = data.accessToken
    return true
  } catch {
    if (accessToken) window.dispatchEvent(new Event('vzoo-auth-expired'))
    accessToken = null
    return false
  }
}
export function refreshAccessToken(): Promise<boolean> {
  if (!inflightRefresh) inflightRefresh = renew().finally(() => { inflightRefresh = null })
  return inflightRefresh
}
export async function authorizedFetch(url: string, options: RequestInit = {}): Promise<Response> {
  const execute = () => {
    const headers = new Headers(options.headers)
    if (accessToken) headers.set('Authorization', `Bearer ${accessToken}`)
    return fetch(url, {...options, headers, credentials: 'include'})
  }
  let response = await execute()
  if (response.status === 401 && await refreshAccessToken()) response = await execute()
  return response
}
async function post<T>(path: string, data: unknown): Promise<T> {
  const response = await fetch(`${SERVER}${path}`, {
    method: 'POST', credentials: 'include',
    headers: {'Content-Type': 'application/json'}, body: JSON.stringify(data),
  })
  if (!response.ok) throw new Error(response.status === 401 ? 'Неверный логин или пароль' : `Ошибка запроса (${response.status})`)
  return response.json() as Promise<T>
}
export const authApi = {
  async login(data: Credentials) {
    const res = await post<{accessToken: string}>('/auth/login', data)
    accessToken = res.accessToken
  },
  signup: (data: Signup) => post<Profile>('/auth/signup', data),
  async whoami(): Promise<Profile> {
    const response = await authorizedFetch(`${SERVER}/auth/whoami`)
    if (!response.ok) throw new Error(`Ошибка авторизации: ${response.status}`)
    return response.json() as Promise<Profile>
  },
  async logout() {
    try { await fetch(`${SERVER}/auth/logout`, {method: 'POST', credentials: 'include'}) }
    finally { accessToken = null }
  },
}
