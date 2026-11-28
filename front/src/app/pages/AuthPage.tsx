import {useState, type FormEvent} from 'react'
import {useAuth} from '../../auth/AuthContext'

type Props = {mode: 'login' | 'signup'; navigate: (path: string) => void}
export function AuthPage({mode, navigate}: Props) {
  const {login, signup} = useAuth()
  const [form, setForm] = useState({login: '', password: '', confirmPassword: ''})
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const registration = mode === 'signup'
  async function submit(e: FormEvent) {
    e.preventDefault()
    if (registration && form.password !== form.confirmPassword) {setError('Пароли не совпадают'); return}
    setBusy(true);setError('')
    try {
      if (registration) await signup(form)
      else await login(form)
      navigate('/animals')
    } catch (e) {setError(e instanceof Error ? e.message : 'Не удалось выполнить запрос')}
    finally {setBusy(false)}
  }
  return <section className="container my-5" style={{maxWidth: 480}}>
    <div className="card shadow-sm"><div className="card-body p-4 p-md-5">
      <h1 className="h3 mb-4">{registration ? 'Регистрация' : 'Вход в V-ZOO'}</h1>
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      <form onSubmit={submit}>
        <label className="form-label" htmlFor="login">Логин</label>
        <input id="login" className="form-control mb-3" autoComplete="username" minLength={2} maxLength={20} required value={form.login} onChange={e => setForm({...form, login:e.target.value})}/>
        <label className="form-label" htmlFor="password">Пароль</label>
        <input id="password" type="password" className="form-control mb-3" autoComplete={registration ? 'new-password' : 'current-password'} minLength={5} required value={form.password} onChange={e => setForm({...form, password:e.target.value})}/>
        {registration && <><label className="form-label" htmlFor="password2">Повторите пароль</label>
          <input id="password2" type="password" className="form-control mb-3" autoComplete="new-password" minLength={5} required value={form.confirmPassword} onChange={e => setForm({...form, confirmPassword:e.target.value})}/></>}
        <button className="btn btn-success w-100" disabled={busy}>{busy ? 'Отправка...' : registration ? 'Зарегистрироваться' : 'Войти'}</button>
      </form>
      <div className="mt-3 text-center">{registration ? 'Уже есть аккаунт?' : 'Ещё нет аккаунта?'}{' '}
        <button className="btn btn-link p-0" onClick={() => navigate(registration ? '/login' : '/signup')}>{registration ? 'Войти' : 'Зарегистрироваться'}</button>
      </div>
    </div></div>
  </section>
}
