import { MainLayout } from './app/layout/MainLayout'
import { AboutPage } from './app/pages/AboutPage'
import { AnimalEditPage } from './app/pages/AnimalEditPage'
import { AnimalsPage } from './app/pages/AnimalsPage'
import { ContactsPage } from './app/pages/ContactsPage'
import { MainPage } from './app/pages/MainPage'
import { NotFoundPage } from './app/pages/NotFoundPage'
import { TicketsPage } from './app/pages/TicketsPage'
import { AuthPage } from './app/pages/AuthPage'
import { AccountPage } from './app/pages/AccountPage'
import { AdminUsersPage } from './app/pages/AdminUsersPage'
import { AuthProvider, useAuth } from './auth/AuthContext'
import { useRouter } from './hooks/useRouter'

function AppContent() {
  const {path, navigate} = useRouter()
  const {user, loading, isAdmin} = useAuth()
  let page
  if (loading) page = <div className="container my-5 alert alert-info">Проверка входа...</div>
  else if (path === '/login') page = user ? <AccountPage/> : <AuthPage mode="login" navigate={navigate}/>
  else if (path === '/signup') page = user ? <AccountPage/> : <AuthPage mode="signup" navigate={navigate}/>
  else if (path === '/admin/users') page = isAdmin ? <AdminUsersPage/> : <div className="container my-5 alert alert-warning">Доступ только для администратора.</div>
  else if (path === '/account') page = user ? <AccountPage/> : <AuthPage mode="login" navigate={navigate}/>
  else if (path === '/') page = <MainPage navigate={navigate}/>
  else if (path === '/animals') page = <AnimalsPage navigate={navigate}/>
  else if (path === '/animals/edit' || /^\/animals\/edit\/[^/]+$/.test(path)) {
    page = isAdmin ? <AnimalEditPage animalId={path === '/animals/edit' ? undefined : path.split('/')[3]} navigate={navigate}/>
      : <div className="container my-5 alert alert-warning">Редактирование животных доступно только администратору.</div>
  }
  else if (path === '/tickets') page = <TicketsPage/>
  else if (path === '/about') page = <AboutPage/>
  else if (path === '/contacts') page = <ContactsPage/>
  else page = <NotFoundPage navigate={navigate}/>
  return <MainLayout path={path} navigate={navigate}>{page}</MainLayout>
}
export default function App() {
  return <AuthProvider><AppContent/></AuthProvider>
}
