import { useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { Avatar, Head, confirmBox, toast } from './ui'
import { http, Form, Load, Table, errorText, money, session, useLoad, when } from './lib'

export function Doctors() {
  const q = useLoad('/doctors'), depts = useLoad('/doctors/departments')
  const [dept, setDept] = useState(''), [text, setText] = useState(''), [pick, setPick] = useState(null)
  return <><Head title="Find a doctor" sub="Choose a department, then pick a free time." /><Load q={depts}>{dp => <Load q={q}>{all => {
    const list = all.filter(d => (!dept || d.departmentId == dept) && `${d.name} ${d.specialty}`.toLowerCase().includes(text.toLowerCase()))
    return <><div className="row"><input placeholder="Name or specialty" value={text} onChange={e => setText(e.target.value)} /><select value={dept} onChange={e => setDept(e.target.value)}><option value="">All departments</option>{dp.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}</select></div>
      {!list.length && <p className="muted">No doctors match.</p>}
      <div className="grid">{list.map(d => <article className="card lift" key={d.id}><Avatar name={d.name} /><h3>Dr. {d.name}</h3><p className="teal">{d.specialty || 'Profile pending'}</p><p className="muted">{dp.find(x => x.id === d.departmentId)?.name}</p><p>{d.bio}</p><p><b>{money(d.fee)}</b> per consultation</p><button onClick={() => setPick(d)}>Check slots</button></article>)}</div>
      {pick && <Book key={pick.id} doctor={pick} />}</>
  }}</Load>}</Load></>
}

function Book({ doctor }) {
  const [date, setDate] = useState(''), [slots, setSlots] = useState(null), [reason, setReason] = useState(''), [msg, setMsg] = useState('')
  const go = useNavigate()
  const load = d => { setDate(d); setMsg(''); setSlots(null); if (d) http.get(`/appointments/slots?doctorId=${doctor.id}&date=${d}`).then(r => setSlots(r.data), e => setMsg(errorText(e))) }
  const book = async s => await confirmBox(`Book ${when(s)} with Dr. ${doctor.name}?`) && http.post('/appointments', { doctorId: doctor.id, slotStart: s, reason }).then(() => { toast('Appointment booked'); go('/app/appointments') }, e => { load(date); setTimeout(() => setMsg(errorText(e))) })
  return <div className="card"><h3>Book Dr. {doctor.name}</h3><div className="row">{[...Array(7)].map((_, i) => { const d = new Date(); d.setDate(d.getDate() + i); const key = d.toLocaleDateString('en-CA'); return <button type="button" key={key} className={date === key ? '' : 'ghost'} onClick={() => load(key)}>{d.toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric' })}</button> })}
    <input type="date" min={new Date().toLocaleDateString('en-CA')} value={date} onChange={e => load(e.target.value)} /><input placeholder="Reason for visit" maxLength={250} value={reason} onChange={e => setReason(e.target.value)} /></div>
    {msg && <p className="alert">{msg}</p>}
    {slots && !slots.length && <p className="muted">No free slots on this date.</p>}
    <div className="row">{slots?.map(s => <button className="ghost" key={s} onClick={() => book(s)}>{s.slice(11, 16)}</button>)}</div></div>
}

export const RecordList = ({ rows }) => !rows.length ? <p className="muted">No medical records yet.</p> : rows.map(r => <article className="card record" key={r.id} id={'rx' + r.id}>
  <h3>{r.diagnosis}</h3><p className="muted">{when(r.createdAt)} · Dr. {r.doctorName} · {r.patientName}</p><p>{r.notes}</p>
  {r.items.length > 0 && <div className="scroll"><table><thead><tr><th>Medicine</th><th>Dosage</th><th>Instructions</th></tr></thead><tbody>{r.items.map(i => <tr key={i.id}><td>{i.medicine}</td><td>{i.dosage}</td><td>{i.instructions}</td></tr>)}</tbody></table></div>}
  <button className="ghost noprint" onClick={() => { const el = document.getElementById('rx' + r.id); el.classList.add('printing'); window.print(); el.classList.remove('printing') }}>Print prescription</button></article>)

export function Records() {
  const q = useLoad('/records')
  return <><h1>Medical records</h1><Load q={q}>{rows => <RecordList rows={rows} />}</Load></>
}

export function Consult() {
  const { id } = useParams(), appt = useLoad('/appointments/' + id)
  return <><h1>Consultation</h1><Load q={appt}>{a => <ConsultForm a={a} />}</Load></>
}
function ConsultForm({ a }) {
  const patient = useLoad('/patients/' + a.patientId), past = useLoad('/records/patient/' + a.patientId), go = useNavigate()
  const [v, set] = useState({ notes: '', diagnosis: '' }), [items, setItems] = useState([]), [msg, setMsg] = useState(''), [busy, setBusy] = useState(false)
  const item = (i, k, x) => setItems(items.map((m, n) => n === i ? { ...m, [k]: x } : m))
  const save = e => { e.preventDefault(); setBusy(true); http.post('/records', { appointmentId: a.id, ...v, items }).then(() => go('/app/appointments'), x => { setMsg(errorText(x)); setBusy(false) }) }
  return <><div className="card"><h3>{a.patientName}</h3><Load q={patient}>{p => <p>DOB {p.dateOfBirth || '—'} · {p.gender || '—'} · Blood group {p.bloodGroup || '—'}</p>}</Load><p className="muted">Reason: {a.reason || '—'}</p></div>
    <form className="card form" onSubmit={save}>
      <label>Consultation notes<textarea required rows={4} maxLength={4000} value={v.notes} onChange={e => set({ ...v, notes: e.target.value })} /></label>
      <label>Diagnosis<input required maxLength={1000} value={v.diagnosis} onChange={e => set({ ...v, diagnosis: e.target.value })} /></label>
      {items.map((m, i) => <div className="row" key={i}>{['medicine', 'dosage', 'instructions'].map(k => <input key={k} placeholder={k} required={k !== 'instructions'} value={m[k]} onChange={e => item(i, k, e.target.value)} />)}<button type="button" className="ghost" onClick={() => setItems(items.filter((_, n) => n !== i))}>Remove</button></div>)}
      <button type="button" className="ghost" onClick={() => setItems([...items, { medicine: '', dosage: '', instructions: '' }])}>Add medicine</button>
      {msg && <p className="alert">{msg}</p>}<button disabled={busy}>Complete consultation</button></form>
    <h2>Patient history</h2><Load q={past}>{rows => <RecordList rows={rows} />}</Load></>
}

export function Billing() {
  const me = session(), q = useLoad('/billing/invoices'), [open, setOpen] = useState(null)
  const pay = async i => await confirmBox(`SIMULATED payment of ${money(i.amount)}. No real money moves. Continue?`)
    && http.post(`/billing/invoices/${i.id}/pay`).then(() => { toast('Simulated payment recorded'); setOpen(null); q.reload() }, e => toast(errorText(e), true))
  const total = (rows, s) => money(rows.filter(i => !s || i.status === s).reduce((t, i) => t + i.amount, 0))
  return <><Head title="Billing" sub="All payments here are simulated." /><Load q={q}>{rows => <>
    <div className="grid">{[['Total billed', total(rows)], ['Paid', total(rows, 'PAID')], ['Outstanding', total(rows, 'UNPAID')]].map(([l, v]) => <div className="card stat" key={l}><div><span>{l}</span><b>{v}</b></div></div>)}</div>
    <Table rows={rows} empty="No invoices yet. One appears shortly after a consultation is completed." cols={[
      ['Invoice', i => '#' + i.id], ['Date', i => when(i.createdAt)], ['Doctor', i => i.doctorName], ['Amount', i => money(i.amount)], ['Status', i => <span className={'badge ' + i.status}>{i.status}</span>],
      ['Action', i => <div className="row"><button className="ghost" onClick={() => setOpen(i)}>View</button>{me.role === 'PATIENT' && i.status === 'UNPAID' && <button onClick={() => pay(i)}>Simulate payment</button>}</div>]]} />
    {open && <div className="modal"><div className="card printing"><h2>AROVIAX</h2><p className="muted">Invoice #{open.id} · {when(open.createdAt)}</p>
      <table><tbody><tr><td>Consultation with Dr. {open.doctorName}</td><td>{money(open.amount)}</td></tr><tr><th>Total</th><th>{money(open.amount)}</th></tr></tbody></table>
      <p><span className={'badge ' + open.status}>{open.status}</span> Simulated billing, not a tax invoice.</p>
      <div className="row end noprint"><button className="ghost" onClick={() => setOpen(null)}>Close</button><button onClick={() => window.print()}>Print</button></div></div></div>}
  </>}</Load></>
}

const doctorFields = dp => [['name', 'Name'], ['specialty', 'Specialty'], ['departmentId', 'Department', 'select', dp.map(d => [d.id, d.name])], ['fee', 'Consultation fee (₹)', 'number'], ['bio', 'About']]

export function Profile() {
  const me = session(), doctor = me.role === 'DOCTOR'
  const q = useLoad(doctor ? '/doctors' : '/patients/me'), depts = useLoad('/doctors/departments')
  return <><h1>My profile</h1><div className="card"><Load q={q}>{d => <Load q={depts}>{dp => doctor
    ? <Form initial={d.find(x => x.id === me.id) || { name: me.name, fee: 500 }} fields={doctorFields(dp)} submit={v => http.put('/doctors/' + me.id, v)} />
    : <Form initial={d} submit={v => http.put('/patients/me', { ...v, dateOfBirth: v.dateOfBirth || null })} fields={[['name', 'Name'], ['phone', 'Phone'], ['dateOfBirth', 'Date of birth', 'date'], ['gender', 'Gender'], ['bloodGroup', 'Blood group'], ['address', 'Address'], ['emergencyName', 'Emergency contact name'], ['emergencyPhone', 'Emergency contact phone']]} />}</Load>}</Load></div></>
}

export function Schedule() {
  const me = session(), q = useLoad(`/doctors/${me.id}/availability`), leave = useLoad('/doctors/me/leave')
  const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']
  return <><h1>Schedule</h1><div className="two"><div className="card"><h3>Weekly hours</h3>
    <Load q={q}>{rows => !rows.length ? <p className="muted">No hours set. Patients cannot book you yet.</p> : rows.map(r => <p key={r.id}>{r.day}: {r.startTime.slice(0, 5)}–{r.endTime.slice(0, 5)}</p>)}</Load>
    <Form fields={[['day', 'Day', 'select', days.map(d => [d, d])], ['startTime', 'From', 'time'], ['endTime', 'To', 'time']]} submit={v => http.put('/doctors/me/availability', v).then(q.reload)} /></div>
    <div className="card"><h3>Leave</h3><Load q={leave}>{rows => rows.map(r => <p key={r.id}>{r.leaveDate}</p>)}</Load>
      <Form label="Add leave" fields={[['date', 'Date', 'date']]} submit={v => http.post('/doctors/me/leave?date=' + v.date).then(leave.reload)} /></div></div></>
}

export function Manage() {
  const users = useLoad('/auth/users'), doctors = useLoad('/doctors'), depts = useLoad('/doctors/departments')
  const [edit, setEdit] = useState(null)
  const addDoctor = async v => { const { data } = await http.post('/auth/doctors', v); await http.put('/doctors/' + data.id, v); users.reload(); doctors.reload() }
  return <><h1>Doctors & patients</h1><Load q={depts}>{dp => <>
    <div className="two"><div className="card"><h3>Add doctor</h3><Form label="Create doctor" initial={{ fee: 500 }} submit={addDoctor} fields={[['email', 'Email', 'email'], ['password', 'Temporary password', 'password'], ...doctorFields(dp)]} /></div>
      <div className="card"><h3>Departments</h3>{dp.map(d => <span className="badge" key={d.id}>{d.name}</span>)}<Form label="Add department" fields={[['name', 'Name']]} submit={v => http.post('/doctors/departments', v).then(depts.reload)} /></div></div>
    <Load q={users}>{rows => <Table rows={rows} cols={[['Name', u => <span className="who"><Avatar name={u.name} />{u.name}</span>], ['Email', u => u.email], ['Role', u => u.role], ['Active', u => u.active ? 'Yes' : 'No'],
      ['Actions', u => u.role !== 'ADMIN' && <div className="row">
        {u.role === 'DOCTOR' && <button className="ghost" onClick={() => setEdit(doctors.data?.find(d => d.id === u.id) || { id: u.id, name: u.name, fee: 500 })}>Edit profile</button>}
        <button className="ghost" onClick={async () => await confirmBox('Change account access?') && http.patch(`/auth/users/${u.id}/active?value=${!u.active}`).then(users.reload, e => toast(errorText(e), true))}>{u.active ? 'Disable' : 'Enable'}</button></div>]]} />}</Load>
    {edit && <div className="card"><h3>Edit Dr. {edit.name}</h3><Form key={edit.id} initial={edit} fields={doctorFields(dp)} submit={v => http.put('/doctors/' + edit.id, v).then(doctors.reload)} /></div>}
  </>}</Load></>
}
