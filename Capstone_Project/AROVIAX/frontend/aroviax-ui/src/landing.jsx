import { Link } from 'react-router-dom'
import { BellRing, CalendarCheck, Check, ClipboardPlus, HeartPulse, LayoutDashboard, Lock, Receipt, Stethoscope, Users } from 'lucide-react'

const modules = [
  [CalendarCheck, 'Appointment scheduling', 'Live slots from each doctor’s weekly hours and leave, with double booking blocked by the database.'],
  [ClipboardPlus, 'Electronic medical records', 'Notes, diagnoses and prescriptions kept in one patient history.'],
  [Receipt, 'Consultation billing', 'An invoice follows each completed visit. Payments are simulated.'],
  [Stethoscope, 'Doctor management', 'Departments, specialties, consultation fees and schedules.'],
  [BellRing, 'Notifications', 'In-app updates for bookings, prescriptions, invoices and payments.'],
  [LayoutDashboard, 'Hospital dashboard', 'Appointments, departments, revenue and recent activity at a glance.'],
]
const roles = [
  ['For patients', ['Find a doctor by department', 'Book or cancel online', 'View and print prescriptions', 'Track invoices']],
  ['For doctors', ['See today’s queue', 'Check patients in', 'Review past history', 'Write prescriptions']],
  ['For administrators', ['Add and manage doctors', 'View patient directory', 'Monitor appointments', 'Follow billing']],
]
const faqs = [
  ['Who can create an account?', 'Patients can register directly through AROVIAX. Doctor accounts are created and managed by the hospital administrator to keep staff access controlled.'],
  ['How do I book an appointment?', 'Sign in as a patient, browse doctors by department or specialty, choose an available time slot, and confirm your booking. You can then track the appointment status from your account.'],
  ['Can I view my medical records and prescriptions?', 'Yes. Patients can view their own medical history, consultation details, diagnoses, and prescriptions. Doctors can access records for patients they are authorized to treat.'],
  ['How does billing and payment work?', 'An invoice is generated after a consultation is completed. Payments in this AROVIAX are simulated for demonstration; no real money is transferred or charged.'],
  ['How will I receive appointment updates?', 'AROVIAX provides in-app notifications for important activities, including appointment confirmations and prescription-related updates.'],
  ['How is my information protected?', 'The application uses JWT authentication and role-based access control to protect restricted features. Passwords are stored as hashes rather than plain text.'],
]

export default function Landing() {
  return <div className="site">
    <header className="top sticky"><Link to="/" className="brand"><HeartPulse /> AROVIAX</Link>
      <nav className="row"><a className="hide" href="#modules">Modules</a><a className="hide" href="#flow">How it works</a><a className="hide" href="#roles">Roles</a><a className="hide" href="#faq">FAQ</a><Link to="/login">Log in</Link><Link className="btn" to="/register">Get started</Link></nav></header>
    <section className="hero"><div className="heroin">
      <div><span className="pill">Intelligent Hospital Management System</span><h1>Connecting Care.<br /><em>Simplifying Health.</em></h1>
        <p>Every step of a hospital visit—scheduled, diagnosed, prescribed, and billed—in one seamless flow.</p>
        <div className="row"><Link className="btn big" to="/register">Book an appointment</Link><Link className="btn ghost big" to="/login">Staff log in</Link></div>
        <ul className="ticks">{['Role-based access', 'No double booking', 'Printable prescriptions'].map(t => <li key={t}><Check size={16} />{t}</li>)}</ul></div>
      <figure className="preview" aria-label="Illustrative preview of a doctor’s queue">
        <figcaption><b>Today’s queue</b><small>Illustrative preview</small></figcaption>
        {[['1', '09:00', 'Checked in', 'CHECKED_IN'], ['2', '09:30', 'Booked', 'BOOKED'], ['3', '10:00', 'Booked', 'BOOKED'], ['4', '10:30', 'Completed', 'COMPLETED']].map(([n, t, s, c]) =>
          <div className="qrow" key={n}><b className="token">{n}</b><span>{t}</span><span className={'badge ' + c}>{s}</span></div>)}
      </figure></div></section>
    <section id="modules" className="wrap"><h2>Everything the visit needs</h2><p className="lead">Seven connected services behind one simple interface.</p>
      <div className="grid three">{modules.map(([I, t, d]) => <article className="card lift" key={t}><span className="icon"><I /></span><h3>{t}</h3><p className="muted">{d}</p></article>)}</div></section>
    <section id="flow" className="band"><div className="wrap"><h2>How it works</h2><ol className="flow">{[['Register', 'Create a patient account.'], ['Book', 'Pick a doctor and a free slot.'], ['Consult', 'The doctor records the diagnosis.'], ['Settle', 'Review the invoice and pay.']].map(([t, d]) => <li key={t}><h3>{t}</h3><p className="muted">{d}</p></li>)}</ol></div></section>
    <section id="roles" className="wrap"><h2>A workspace for every role</h2><div className="grid three">{roles.map(([t, list]) => <div className="card" key={t}><span className="icon"><Users /></span><h3>{t}</h3><ul className="ticks col">{list.map(x => <li key={x}><Check size={16} />{x}</li>)}</ul></div>)}</div></section>
    <section id="faq" className="wrap narrow"><h2>Questions</h2>{faqs.map(([q, a]) => <details className="card" key={q}><summary>{q}</summary><p className="muted">{a}</p></details>)}</section>
    <section className="cta"><h2>Ready to simplify your healthcare experience?</h2><p>Register as a patient to explore doctors, book appointments, and manage your healthcare journey through AROVIAX.</p><Link className="btn big" to="/register">Create your account</Link></section>
    <footer><div className="heroin foot"><div><div className="brand light"><HeartPulse /> AROVIAX</div><p>Connecting Care. Simplifying Health.</p></div>
      <div><b>Platform</b><a href="#modules">Modules</a><a href="#flow">How it works</a><a href="#faq">FAQ</a></div><div><b>Access</b><Link to="/login">Log in</Link><Link to="/register">Patient registration</Link></div>
      <div><b>Security</b><span><Lock size={14} /> JWT authentication and hashed passwords</span></div></div><p>© 2026 AROVIAX · Academic capstone project · Demonstration data only</p></footer>
  </div>
}
