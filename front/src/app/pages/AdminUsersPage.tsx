import {useCallback, useEffect, useState} from 'react'
import {usersApi, type UserRow} from '../../api/users'
import {useAuth} from '../../auth/AuthContext'

export function AdminUsersPage() {
  const {user, isAdmin} = useAuth()
  const [page, setPage] = useState(0)
  const [rows, setRows] = useState<UserRow[]>([])
  const [pages, setPages] = useState(0)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState('')
  const reload = useCallback(async () => {
    try {
      const data = await usersApi.getPage(page)
      setRows(data.content)
      setPages(data.totalPages)
      setError('')
    } catch (e) { setError((e as Error).message) }
  }, [page])
  useEffect(() => { void reload() }, [reload])
  if (!isAdmin) return <div className="container my-5 alert alert-warning">Раздел доступен только администратору.</div>
  async function changeBlocked(row: UserRow) {
    if (!window.confirm(`${row.blocked ? 'Разблокировать' : 'Заблокировать'} пользователя ${row.login}?`)) return
    setBusy(row.login)
    try { await usersApi.setBlocked(row.login, !row.blocked); await reload() }
    catch (e) { setError((e as Error).message) }
    finally { setBusy('') }
  }
  return <section className="container my-5">
    <h2>Управление пользователями</h2>
    <p>Заблокированный пользователь не сможет войти или пользоваться ранее выданным JWT.</p>
    {error && <div className="alert alert-danger">{error}</div>}
    <div className="table-responsive"><table className="table table-striped align-middle">
      <thead><tr><th>Логин</th><th>Роль</th><th>Статус</th><th>Действие</th></tr></thead>
      <tbody>{rows.map(row => <tr key={row.login}>
        <td>{row.login}</td><td>{row.roles.join(', ')}</td>
        <td>{row.blocked ? 'Заблокирован' : 'Активен'}</td>
        <td><button className={`btn btn-sm ${row.blocked ? 'btn-success' : 'btn-outline-danger'}`}
          disabled={busy !== '' || row.login.toLowerCase() === user?.login.toLowerCase()}
          onClick={() => void changeBlocked(row)}>
          {row.blocked ? 'Разблокировать' : 'Заблокировать'}
        </button></td>
      </tr>)}</tbody>
    </table></div>
    <div className="d-flex gap-2 align-items-center">
      <button className="btn btn-outline-secondary" disabled={page === 0} onClick={() => setPage(v => v - 1)}>Назад</button>
      <span>Страница {page + 1} из {Math.max(pages,1)}</span>
      <button className="btn btn-outline-secondary" disabled={page + 1 >= pages} onClick={() => setPage(v => v + 1)}>Вперёд</button>
    </div>
  </section>
}
