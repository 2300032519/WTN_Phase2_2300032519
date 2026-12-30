import axios from 'axios'
import { useCallback, useEffect, useState } from 'react'

export const http = axios.create({ baseURL: 'http://localhost:8090/api' })
export const session = () => JSON.parse(localStorage.getItem('aroviax') || 'null')
export const logout = () => { localStorage.removeItem('aroviax'); location.assign('/login') }
http.interceptors.request.use(c => { const s = session(); if (s) c.headers.Authorization = `Bearer ${s.token}`; return c })
http.interceptors.response.use(r => r, e => { if (e.response?.status === 401 && session()) logout(); return Promise.reject(e) })
export const errorText = e => e.response?.data?.message || 'Cannot reach the server. Check that all services are running.'
export const when = v => v ? new Date(v).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' }) : '—'
export const money = v => `₹${v}`

export function useLoad(url) {
  const [state, set] = useState({ loading: true })
  const reload = useCallback(() => http.get(url).then(r => set({ data: r.data }), e => set({ error: errorText(e) })), [url])
  useEffect(() => { set({ loading: true }); reload() }, [reload])
  return { ...state, reload }
}
export const Load = ({ q, children }) => q.loading ? <p className="muted">Loading…</p> : q.error ? <p className="alert">{q.error}</p> : children(q.data)

export function Table({ rows, cols, empty = 'Nothing here yet.' }) {
  const [page, setPage] = useState(0), [text, setText] = useState('')
  const found = rows.filter(r => JSON.stringify(r).toLowerCase().includes(text.toLowerCase()))
  const pages = Math.max(1, Math.ceil(found.length / 8)), at = Math.min(page, pages - 1)
  return <div className="card">
    <input placeholder="Search…" value={text} onChange={e => { setText(e.target.value); setPage(0) }} />
    {!found.length ? <p className="muted">{empty}</p> : <div className="scroll"><table>
      <thead><tr>{cols.map(c => <th key={c[0]}>{c[0]}</th>)}</tr></thead>
      <tbody>{found.slice(at * 8, at * 8 + 8).map(r => <tr key={r.id}>{cols.map(c => <td key={c[0]}>{c[1](r)}</td>)}</tr>)}</tbody>
    </table></div>}
    {pages > 1 && <div className="row"><button className="ghost" disabled={!at} onClick={() => setPage(at - 1)}>Previous</button><span>{at + 1} / {pages}</span><button className="ghost" disabled={at === pages - 1} onClick={() => setPage(at + 1)}>Next</button></div>}
  </div>
}

// fields: [name, label, type, options]
export function Form({ fields, initial = {}, submit, label = 'Save' }) {
  const [v, set] = useState(initial), [msg, setMsg] = useState(null), [busy, setBusy] = useState(false)
  const send = async e => {
    e.preventDefault(); setBusy(true); setMsg(null)
    try { await submit(v); setMsg({ ok: true, text: 'Saved' }) } catch (x) { setMsg({ text: errorText(x) }) }
    setBusy(false)
  }
  return <form className="form" onSubmit={send}>
    {fields.map(([name, title, type = 'text', options]) => <label key={name}>{title}
      {type === 'select' ? <select required value={v[name] ?? ''} onChange={e => set({ ...v, [name]: e.target.value })}><option value="">Choose…</option>{options.map(([k, t]) => <option key={k} value={k}>{t}</option>)}</select>
        : <input type={type} value={v[name] ?? ''} required={['name', 'email', 'password', 'fee', 'specialty', 'startTime', 'endTime', 'date'].includes(name)} minLength={type === 'password' ? 8 : undefined} onChange={e => set({ ...v, [name]: e.target.value })} />}
    </label>)}
    {msg && <p className={msg.ok ? 'success' : 'alert'}>{msg.text}</p>}
    <button disabled={busy}>{busy ? 'Please wait…' : label}</button>
  </form>
}

