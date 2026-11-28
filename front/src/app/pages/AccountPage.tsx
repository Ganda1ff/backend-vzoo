import {useState, type FormEvent} from 'react'
import {useAuth} from '../../auth/AuthContext'
import {authorizedFetch} from '../../api/auth'
export function AccountPage() {
  const {user} = useAuth()
  const [oldPassword, setOldPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmNewPassword, setConfirmNewPassword] = useState('')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  if (!user) return <section className="container my-5"><div className="alert alert-warning">Войдите, чтобы открыть профиль.</div></section>
  async function changePassword(e: FormEvent) {
    e.preventDefault();setBusy(true);setMessage('')
    try {
      if (newPassword !== confirmNewPassword) throw new Error('Новые пароли не совпадают')
      const response = await authorizedFetch(`http://localhost:8080/api/1.0/user/${encodeURIComponent(user!.login)}`, {
        method:'PUT',headers:{'Content-Type':'application/json'},
        body: JSON.stringify({oldPassword,newPassword,confirmNewPassword}),
      })
      if (!response.ok) throw new Error('Не удалось изменить пароль. Проверьте текущий пароль.')
      setMessage('Пароль изменён');setOldPassword('');setNewPassword('');setConfirmNewPassword('')
    } catch (e) {setMessage(e instanceof Error ? e.message : 'Ошибка')}
    finally {setBusy(false)}
  }
  return <section className="container my-5" style={{maxWidth: 560}}>
    <h1 className="mb-3">Личный кабинет</h1>
    <p><strong>Логин:</strong> {user.login}</p><p><strong>Роль:</strong> {user.roles.join(', ')}</p>
    <div className="card"><div className="card-body p-4"><h2 className="h5 mb-3">Смена пароля</h2>
      {message && <div className="alert alert-info">{message}</div>}
      <form onSubmit={changePassword}>
        <label htmlFor="old" className="form-label">Текущий пароль</label><input id="old" type="password" className="form-control mb-3" required minLength={5} value={oldPassword} onChange={e=>setOldPassword(e.target.value)}/>
        <label htmlFor="new" className="form-label">Новый пароль</label><input id="new" type="password" className="form-control mb-3" required minLength={5} value={newPassword} onChange={e=>setNewPassword(e.target.value)}/>
        <label htmlFor="confirm" className="form-label">Повтор нового пароля</label><input id="confirm" type="password" className="form-control mb-3" required minLength={5} value={confirmNewPassword} onChange={e=>setConfirmNewPassword(e.target.value)}/>
        <button className="btn btn-success" disabled={busy}>{busy ? 'Сохранение...' : 'Изменить пароль'}</button>
      </form>
    </div></div>
  </section>
}
