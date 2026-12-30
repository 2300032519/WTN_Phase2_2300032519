import { useEffect, useState } from 'react'
import { Link, NavLink, Navigate, Route, Routes, useNavigate } from 'react-router-dom'
import { Activity, Bell, CalendarDays, ClipboardList, CreditCard, HeartPulse, LayoutDashboard, Menu, Stethoscope, User, Users } from 'lucide-react'
import { Form, http, logout, session, when } from './lib'
import { Dashboard, Appointments } from './dashboard'
import Landing from './landing'
import { Overlay, Avatar } from './ui'
import { Doctors, Records, Billing, Profile, Schedule, Consult, Manage } from './pages'

const Brand = () => <Link to="/" className="brand"><HeartPulse /> AROVIAX</Link>

function Auth({ register }) {
  const go = useNavigate()
  const submit = async v => {
    if (register) { await http.post('/auth/register', v) }
    const { data } = await http.post('/auth/login', { email: v.email, password: v.password })
    localStorage.setItem('aroviax', JSON.stringify(data)); go('/app')
  }
  return <div className="split"><div className="promo"><h2>Connecting Care.<br />Simplifying Health.</h2><p>Appointments, records, prescriptions and billing in one secure place.</p></div><div className="center"><div className="card auth"><Brand /><h2>{register ? 'Create your patient account' : 'Welcome back'}</h2>
    <Form key={String(register)} submit={submit} label={register ? 'Register' : 'Log in'} fields={[...(register ? [['name', 'Full name']] : []), ['email', 'Email', 'email'], ['password', 'Password', 'password']]} />
    <Link to={register ? '/login' : '/register'}>{register ? 'Already registered? Log in' : 'New patient? Register'}</Link></div></div></div>
}

function Notifications() {
  const [list, set] = useState([]), [open, setOpen] = useState(false)
  const load = () => http.get('/notifications').then(r => set(r.data), () => {})
  useEffect(() => { load(); const t = setInterval(load, 8000); return () => clearInterval(t) }, [])
  const unread = list.filter(n => !n.read).length
  return <div className="drop"><button className="ghost" aria-label="Notifications" onClick={() => setOpen(!open)}><Bell size={18} />{unread > 0 && <span className="count">{unread}</span>}</button>
    {open && <div className="card menu">{!list.length && <p className="muted">No notifications yet.</p>}{list.map(n => <button key={n.id} className={'note' + (n.read ? '' : ' unread')} onClick={() => http.patch(`/notifications/${n.id}/read?value=${!n.read}`).then(load)}>{n.message}<small>{when(n.createdAt)}</small></button>)}</div>}</div>
}

const nav = {
  PATIENT: [['', 'Dashboard', LayoutDashboard], ['doctors', 'Find doctors', Stethoscope], ['appointments', 'Appointments', CalendarDays], ['records', 'Medical records', ClipboardList], ['billing', 'Billing', CreditCard], ['profile', 'My profile', User]],
  DOCTOR: [['', 'Dashboard', LayoutDashboard], ['appointments', 'Appointments', CalendarDays], ['schedule', 'Schedule', Activity], ['profile', 'My profile', User]],
  ADMIN: [['', 'Dashboard', LayoutDashboard], ['manage', 'Doctors & patients', Users], ['appointments', 'Appointments', CalendarDays], ['billing', 'Billing', CreditCard]],
}

function Shell() {
  const me = session(), [open, setOpen] = useState(false)
  if (!me) return <Navigate to="/login" />
  const pages = { doctors: <Doctors />, appointments: <Appointments />, records: <Records />, billing: <Billing />, profile: <Profile />, schedule: <Schedule />, manage: <Manage /> }
  return <div className="shell">
    <aside className={open ? 'open' : ''} onClick={() => setOpen(false)}><Brand />{nav[me.role].map(([p, t, I]) => <NavLink end key={p} to={'/app/' + p}><I size={18} />{t}</NavLink>)}</aside>
    <main><header className="top"><button className="ghost burger" aria-label="Menu" onClick={() => setOpen(!open)}><Menu size={18} /></button><span className="muted hide">{new Date().toLocaleDateString('en-IN', { dateStyle: 'full' })}</span><div className="row"><Avatar name={me.name} /><span className="hide"><b>{me.name}</b><small>{me.role.toLowerCase()}</small></span><Notifications /><button className="ghost" onClick={logout}>Log out</button></div></header>
      <div className="content"><Routes>
        <Route index element={<Dashboard />} />
        {nav[me.role].filter(n => n[0]).map(([p]) => <Route key={p} path={p} element={pages[p]} />)}
        {me.role === 'DOCTOR' && <Route path="consult/:id" element={<Consult />} />}
        <Route path="*" element={<Navigate to="/app" />} />
      </Routes></div></main>
  </div>
}

export default function App() {
  return <><Overlay /><Routes><Route path="/" element={<Landing />} /><Route path="/login" element={<Auth />} /><Route path="/register" element={<Auth register />} /><Route path="/app/*" element={<Shell />} /><Route path="*" element={<Navigate to="/" />} /></Routes></>
}
