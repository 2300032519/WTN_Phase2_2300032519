import { Link } from 'react-router-dom'
import { Bar, BarChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { http, Load, Table, errorText, money, session, useLoad, when } from './lib'

const Stat = ({ label, value }) => <div className="card stat"><span>{label}</span><b>{value}</b></div>
const Chart = ({ title, data }) => <div className="card"><h3>{title}</h3>{!data.length ? <p className="muted">No data yet.</p> :
  <ResponsiveContainer height={220}><BarChart data={data}><XAxis dataKey="name" /><YAxis allowDecimals={false} /><Tooltip /><Bar dataKey="value" fill="#0D9488" radius={[6, 6, 0, 0]} /></BarChart></ResponsiveContainer>}</div>
const count = (rows, key) => Object.entries(rows.reduce((m, r) => ({ ...m, [key(r)]: (m[key(r)] || 0) + 1 }), {})).sort().map(([name, value]) => ({ name, value }))

function AdminStats({ appts }) {
  const patients = useLoad('/patients'), doctors = useLoad('/doctors'), depts = useLoad('/doctors/departments'), bills = useLoad('/billing/invoices'), log = useLoad('/notifications/activity')
  return <Load q={patients}>{p => <Load q={doctors}>{d => <Load q={bills}>{b => <>
    <div className="grid"><Stat label="Patients" value={p.length} /><Stat label="Doctors" value={d.length} /><Stat label="Appointments" value={appts.length} /><Stat label="Simulated revenue" value={money(b.filter(i => i.status === 'PAID').reduce((s, i) => s + i.amount, 0))} /></div>
    <div className="two"><Chart title="Appointments by date" data={count(appts, a => a.slotStart.slice(0, 10))} />
      <Load q={depts}>{dp => <Chart title="Doctors by department" data={count(d.filter(x => x.departmentId), x => dp.find(y => y.id === x.departmentId)?.name || 'Other')} />}</Load></div>
    <Load q={log}>{l => <div className="card"><h3>Recent activity</h3>{!l.length ? <p className="muted">No activity yet.</p> : l.slice(0, 8).map((x, i) => <p key={i}>{x.type} <span className="muted">{when(x.createdAt)}</span></p>)}</div>}</Load>
  </>}</Load>}</Load>}</Load>
}

export function Dashboard() {
  const me = session(), q = useLoad('/appointments')
  return <><h1>Welcome, {me.name}</h1><Load q={q}>{all => {
    const next = all.filter(a => ['BOOKED', 'CHECKED_IN'].includes(a.status) && new Date(a.slotStart) > new Date()).reverse()
    if (me.role === 'ADMIN') return <AdminStats appts={all} />
    const today = new Date().toDateString()
    return <><div className="grid">
      {me.role === 'DOCTOR' && <Stat label="Today" value={all.filter(a => a.status !== 'CANCELLED' && new Date(a.slotStart).toDateString() === today).length} />}
      <Stat label="Upcoming" value={next.length} /><Stat label="Completed" value={all.filter(a => a.status === 'COMPLETED').length} />
      <Stat label={me.role === 'DOCTOR' ? 'Patients' : 'Total visits'} value={me.role === 'DOCTOR' ? new Set(all.map(a => a.patientId)).size : all.length} /></div>
      <div className="card"><h3>Next appointment</h3>{next[0] ? <p>{when(next[0].slotStart)} with {me.role === 'DOCTOR' ? next[0].patientName : next[0].doctorName}</p> : <p className="muted">No upcoming appointment.</p>}
        <div className="row">{(me.role === 'PATIENT' ? [['doctors', 'Book appointment'], ['records', 'Prescriptions'], ['billing', 'Invoices']] : [['appointments', 'Open consultations'], ['schedule', 'Set availability']]).map(([p, t]) => <Link key={p} className="btn" to={'/app/' + p}>{t}</Link>)}</div></div></>
  }}</Load></>
}

export function Appointments() {
  const me = session(), q = useLoad('/appointments')
  const act = (id, what) => (what !== 'cancel' || window.confirm('Cancel this appointment?')) && http.patch(`/appointments/${id}/${what}`).then(q.reload, e => window.alert(errorText(e)))
  return <><h1>Appointments</h1><Load q={q}>{rows => <Table rows={rows} empty="No appointments yet." cols={[
    ['When', a => when(a.slotStart)], ['Patient', a => a.patientName], ['Doctor', a => a.doctorName], ['Reason', a => a.reason || '—'], ['Status', a => <span className={'badge ' + a.status}>{a.status}</span>],
    ['Actions', a => <div className="row">
      {me.role !== 'DOCTOR' && a.status === 'BOOKED' && new Date(a.slotStart) > new Date() && <button className="ghost" onClick={() => act(a.id, 'cancel')}>Cancel</button>}
      {me.role === 'DOCTOR' && a.status === 'BOOKED' && <button onClick={() => act(a.id, 'check-in')}>Check in</button>}
      {me.role === 'DOCTOR' && a.status === 'CHECKED_IN' && <Link className="btn" to={'/app/consult/' + a.id}>Consult</Link>}
    </div>]]} />}</Load></>
}
