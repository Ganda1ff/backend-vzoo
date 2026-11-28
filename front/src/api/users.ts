import { authorizedFetch } from './auth'
const BASE = 'http://localhost:8080/api/1.0/user'
export type UserRow = { login: string; roles: string[]; blocked: boolean }
export type UserPage = { content: UserRow[]; totalPages: number; totalElements: number }
async function request<T>(url: string, options: RequestInit = {}): Promise<T> {
  const response = await authorizedFetch(url, options)
  if (!response.ok) {
    const text = await response.text()
    let message = ''
    try { message = (JSON.parse(text) as {message?: string}).message ?? '' } catch { message = text }
    throw new Error(`Ошибка HTTP: ${response.status}${message ? ` - ${message}` : ''}`)
  }
  return response.json() as Promise<T>
}
export const usersApi = {
  getPage: (page: number) => request<UserPage>(`${BASE}?page=${page + 1}&size=10`),
  setBlocked: (login: string, blocked: boolean) => request<UserRow>(
    `${BASE}/${encodeURIComponent(login)}/${blocked ? 'block' : 'unblock'}`,
    {method: 'PATCH'}),
}
