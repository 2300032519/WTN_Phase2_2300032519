import { Link } from 'react-router-dom'
import { useState } from 'react'
import { CalendarCheck, CheckCircle2, Clock, IndianRupee, Stethoscope, Users } from 'lucide-react'
import { Avatar, Head, confirmBox, toast } from './ui'
import { Cell, Legend, Pie, PieChart, Bar, BarChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { http, Load, Table, errorText, money, session, useLoad, when } from './lib'

const Stat = ({ label, value, icon: I }) => <div className="card stat">{I && <span className="icon"><I /></span>}<div><span>{label}</span><b>{value}</b></div></div>
const COLORS = { BOOKED: '#F59E0B', CHECKED_IN: '#3B82F6', COMPLETED: '#0D9488', CANCELLED: '#EF4444' }
const StatusChart = ({ rows }) => <div className="card"><h3>Appointment status</h3>{!rows.length ? <p className="muted">No data yet.</p> :
  <ResponsiveContainer height={220}><PieChart><Pie data={count(rows, a => a.status)} dataKey="value" innerRadius={55} outerRadius={80}>{count(rows, a => a.status).map(x => <Cell key={x.name} fill={COLORS[x.name]} />)}</Pie><Tooltip /><Legend /></PieChart></ResponsiveContainer>}</div>
const isToday = a => new Date(a.slotStart).toDateString() === new Date().toDateString()
function Queue({ rows }) {
  const list = rows.filter(a => isToday(a) && a.status !== 'CANCELLED').sort((a, b) => a.slotStart.localeCompare(b.slotStart))
  return <div className="card"><h3>Today’s queue</h3>{!list.length ? <p className="muted">No patients scheduled today.</p> : list.map((a, i) =>
    <div className="qrow" key={a.id}><b className="token">{i + 1}</b><span>{a.slotStart.slice(11, 16)} · {a.patientName}</span><span className={'badge ' + a.status}>{a.status}</span></div>)}</div>
}
const Chart = ({ title, data }) => <div className="card"><h3>{title}</h3>{!data.length ? <p className="muted">No data yet.</p> :
  <ResponsiveContainer height={220}><BarChart data={data}><XAxis dataKey="name" /><YAxis allowDecimals={false} /><Tooltip /><Bar dataKey="value" fill="#0D9488" radius={[6, 6, 0, 0]} /></BarChart></ResponsiveContainer>}</div>
const count = (rows, key) => Object.entries(rows.reduce((m, r) => ({ ...m, [key(r)]: (m[key(r)] || 0) + 1 }), {})).sort().map(([name, value]) => ({ name, value }))

function AdminStats({ appts }) {
  const patients = useLoad('/patients'), doctors = useLoad('/doctors'), depts = useLoad('/doctors/departments'), bills = useLoad('/billing/invoices'), log = useLoad('/notifications/activity')
  return <Load q={patients}>{p => <Load q={doctors}>{d => <Load q={bills}>{b => <>
    <div className="grid"><Stat icon={Users} label="Patients" value={p.length} /><Stat icon={Stethoscope} label="Doctors" value={d.length} /><Stat icon={CalendarCheck} label="Appointments" value={appts.length} /><Stat icon={IndianRupee} label="Simulated revenue" value={money(b.filter(i => i.status === 'PAID').reduce((s, i) => s + i.amount, 0))} /></div>
    <div className="two"><StatusChart rows={appts} /><Chart title="Paid amount by invoice date (₹)" data={Object.entries(b.filter(i => i.status === 'PAID').reduce((m, i) => ({ ...m, [i.createdAt.slice(0, 10)]: (m[i.createdAt.slice(0, 10)] || 0) + i.amount }), {})).sort().map(([name, value]) => ({ name, value }))} /><Chart title="Appointments by date" data={count(appts, a => a.slotStart.slice(0, 10))} />
      <Load q={depts}>{dp => <Chart title="Doctors by department" data={count(d.filter(x => x.departmentId), x => dp.find(y => y.id === x.departmentId)?.name || 'Other')} />}</Load></div>
    <Load q={log}>{l => <div className="card"><h3>Recent activity</h3>{!l.length ? <p className="muted">No activity yet.</p> : l.slice(0, 8).map((x, i) => <p key={i}>{x.type} <span className="muted">{when(x.createdAt)}</span></p>)}</div>}</Load>
  </>}</Load>}</Load>}</Load>
}

export function Dashboard() {
  const me = session(), q = useLoad('/appointments')
  return <><Head title={`Welcome, ${me.name}`} sub="Here is what is happening today." /><Load q={q}>{all => {
    const next = all.filter(a => ['BOOKED', 'CHECKED_IN'].includes(a.status) && new Date(a.slotStart) > new Date()).reverse()
    if (me.role === 'ADMIN') return <AdminStats appts={all} />
    const today = new Date().toDateString()
    return <><div className="grid">
      {me.role === 'DOCTOR' && <Stat icon={Clock} label="Today" value={all.filter(a => a.status !== 'CANCELLED' && new Date(a.slotStart).toDateString() === today).length} />}
      <Stat icon={CalendarCheck} label="Upcoming" value={next.length} /><Stat icon={CheckCircle2} label="Completed" value={all.filter(a => a.status === 'COMPLETED').length} />
      <Stat icon={Users} label={me.role === 'DOCTOR' ? 'Patients' : 'Total visits'} value={me.role === 'DOCTOR' ? new Set(all.map(a => a.patientId)).size : all.length} /></div>
      <div className="two">{me.role === 'DOCTOR' ? <Queue rows={all} /> : <StatusChart rows={all} />}<div className="card"><h3>Next appointment</h3>{next[0] ? <p>{when(next[0].slotStart)} with {me.role === 'DOCTOR' ? next[0].patientName : next[0].doctorName}</p> : <p className="muted">No upcoming appointment.</p>}
        <div className="row">{(me.role === 'PATIENT' ? [['doctors', 'Book appointment'], ['records', 'Prescriptions'], ['billing', 'Invoices']] : [['appointments', 'Open consultations'], ['schedule', 'Set availability']]).map(([p, t]) => <Link key={p} className="btn" to={'/app/' + p}>{t}</Link>)}</div></div></div></>
  }}</Load></>
}

function Week({ rows }) {
  const [shift, setShift] = useState(0)
  const start = new Date(); start.setHours(0, 0, 0, 0); start.setDate(start.getDate() - ((start.getDay() + 6) % 7) + shift * 7)
  const days = [...Array(7)].map((_, i) => { const d = new Date(start); d.setDate(d.getDate() + i); return d })
  return <div className="card"><div className="row"><button className="ghost" onClick={() => setShift(shift - 1)}>Previous</button><button className="ghost" onClick={() => setShift(0)}>This week</button><button className="ghost" onClick={() => setShift(shift + 1)}>Next</button></div>
    <div className="scroll"><div className="week">{days.map(d => { const list = rows.filter(a => a.status !== 'CANCELLED' && new Date(a.slotStart).toDateString() === d.toDateString()).sort((a, b) => a.slotStart.localeCompare(b.slotStart))
      return <div key={+d} className={d.toDateString() === new Date().toDateString() ? 'today' : ''}><b>{d.toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric', month: 'short' })}</b>
        {!list.length && <small className="muted">Free</small>}{list.map(a => <div className={'slot ' + a.status} key={a.id}><b>{a.slotStart.slice(11, 16)}</b><br />{a.patientName}<br /><small>Dr. {a.doctorName}</small></div>)}</div> })}</div></div></div>
}

export function Appointments() {
  const me = session(), q = useLoad('/appointments'), [tab, setTab] = useState('ALL'), [view, setView] = useState('list')
  const act = async (id, what) => {
    if (what === 'cancel' && !await confirmBox('Cancel this appointment?')) return
    http.patch(`/appointments/${id}/${what}`).then(() => { toast('Appointment updated'); q.reload() }, e => toast(errorText(e), true))
  }
  return <><Head title="Appointments"><div className="tabs">{['list', 'calendar'].map(v => <button key={v} className={view === v ? 'on' : ''} onClick={() => setView(v)}>{v === 'list' ? 'List' : 'Week'}</button>)}</div></Head>
    <Load q={q}>{rows => view === 'calendar' ? <Week rows={rows} /> : <>
      <div className="tabs">{['ALL', 'BOOKED', 'CHECKED_IN', 'COMPLETED', 'CANCELLED'].map(t => <button key={t} className={tab === t ? 'on' : ''} onClick={() => setTab(t)}>{t.replace('_', ' ')} ({t === 'ALL' ? rows.length : rows.filter(r => r.status === t).length})</button>)}</div>
      <Table rows={rows.filter(r => tab === 'ALL' || r.status === tab)} empty="No appointments here." cols={[
        ['When', a => when(a.slotStart)], ['Patient', a => <span className="who"><Avatar name={a.patientName} />{a.patientName}</span>], ['Doctor', a => a.doctorName], ['Reason', a => a.reason || '—'], ['Status', a => <span className={'badge ' + a.status}>{a.status}</span>],
        ['Actions', a => <div className="row">
          {me.role !== 'DOCTOR' && a.status === 'BOOKED' && new Date(a.slotStart) > new Date() && <button className="ghost" onClick={() => act(a.id, 'cancel')}>Cancel</button>}
          {me.role === 'DOCTOR' && a.status === 'BOOKED' && <button onClick={() => act(a.id, 'check-in')}>Check in</button>}
          {me.role === 'DOCTOR' && a.status === 'CHECKED_IN' && <Link className="btn" to={'/app/consult/' + a.id}>Consult</Link>}
        </div>]]} /></>}</Load></>
}
