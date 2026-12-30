import { useEffect, useState } from 'react'

let show
export const confirmBox = text => new Promise(done => show({ kind: 'confirm', text, done }))
export const toast = (text, bad) => show({ kind: 'toast', text, bad })

export function Overlay() {
  const [ask, setAsk] = useState(null), [note, setNote] = useState(null)
  show = x => x.kind === 'confirm' ? setAsk(x) : setNote(x)
  useEffect(() => { if (note) { const t = setTimeout(() => setNote(null), 4000); return () => clearTimeout(t) } }, [note])
  const answer = v => { ask.done(v); setAsk(null) }
  return <>{ask && <div className="modal"><div className="card" role="dialog" aria-modal="true"><h3>Please confirm</h3><p>{ask.text}</p>
    <div className="row end"><button className="ghost" onClick={() => answer(false)}>Go back</button><button autoFocus onClick={() => answer(true)}>Confirm</button></div></div></div>}
    {note && <div className={'toast' + (note.bad ? ' bad' : '')} role="status">{note.text}</div>}</>
}

export const Avatar = ({ name = '?' }) => <span className="avatar">{name.split(' ').filter(Boolean).slice(0, 2).map(w => w[0].toUpperCase()).join('')}</span>
export const Head = ({ title, sub, children }) => <div className="head"><div><h1>{title}</h1>{sub && <p className="muted">{sub}</p>}</div>{children}</div>
