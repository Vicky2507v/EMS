import { useEffect, useMemo, useState } from 'react';
import { ArrowLeft, CalendarDays, Camera, Clock3, Edit3, Mail, MapPin, Phone, Trash2, Upload, UserRound, Users } from 'lucide-react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { employeeApi } from '../../api/employeeApi';
import { getApiError } from '../../api/axiosConfig';
import { ConfirmDialog, EmptyState, InlineError, Loading } from '../../components/common/Feedback';
import { notifyEvent } from '../../App';

const initials = (name = '') => name.split(' ').map((part) => part[0]).slice(0, 2).join('').toUpperCase() || '—';
const displayDate = (date) => date ? new Date(`${date}T00:00:00`).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' }) : 'Not set';
const money = (value) => value == null ? 'Not set' : new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(Number(value));
const tabs = ['overview', 'personal', 'employment', 'team', 'history'];

export default function EmployeeProfile({ initialTab = 'overview' }) {
  const { id } = useParams();
  const navigate = useNavigate();
  const [employee, setEmployee] = useState(null);
  const [team, setTeam] = useState([]);
  const [history, setHistory] = useState([]);
  const [people, setPeople] = useState([]);
  const [tab, setTab] = useState(initialTab);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notFound, setNotFound] = useState(false);
  const [busy, setBusy] = useState(false);
  const [pendingStatus, setPendingStatus] = useState(null);
  const [photoFile, setPhotoFile] = useState(null);
  const [removePhoto, setRemovePhoto] = useState(false);
  const preview = useMemo(() => photoFile ? URL.createObjectURL(photoFile) : '', [photoFile]);

  useEffect(() => () => { if (preview) URL.revokeObjectURL(preview); }, [preview]);
  useEffect(() => setTab(initialTab), [initialTab, id]);
  useEffect(() => {
    const controller = new AbortController();
    setLoading(true); setError(''); setNotFound(false); setEmployee(null); setTeam([]); setHistory([]);
    Promise.all([
      employeeApi.profile(id, controller.signal), employeeApi.team(id, controller.signal),
      employeeApi.history(id, controller.signal),
    ]).then(([profile, directReports, changes]) => {
      setEmployee(profile); setTeam(directReports); setHistory(changes);
    }).catch((e) => { if (e.name !== 'CanceledError') { setNotFound(e?.response?.status === 404); setError(getApiError(e)); } })
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [id]);
  useEffect(() => {
    if (!employee?.departmentId) { setPeople([]); return; }
    const controller = new AbortController();
    employeeApi.managersByDepartment(employee.departmentId, controller.signal).then(setPeople)
      .catch((e) => { if (e.name !== 'CanceledError') setError(getApiError(e)); });
    return () => controller.abort();
  }, [employee?.departmentId]);

  const reload = async () => {
    const [profile, directReports, changes] = await Promise.all([employeeApi.profile(id), employeeApi.team(id), employeeApi.history(id)]);
    setEmployee(profile); setTeam(directReports); setHistory(changes);
  };
  const feedback = (message) => notifyEvent.dispatchEvent(new CustomEvent('notify', { detail: { type: 'success', message } }));
  const changeStatus = async (event) => {
    const status = event.target.value;
    if (status === 'RESIGNED' || status === 'TERMINATED') { setPendingStatus(status); return; }
    await saveStatus(status, event.target);
  };
  const saveStatus = async (status, control) => {
    setBusy(true);
    try { await employeeApi.updateStatus(id, { status }); await reload(); feedback('Employment status updated.'); }
    catch (e) { setError(getApiError(e)); if (control) control.value = employee.employmentStatus || 'ACTIVE'; }
    finally { setBusy(false); }
  };
  const changeManager = async (event) => {
    const value = event.target.value;
    setBusy(true);
    try { if (value) await employeeApi.assignManager(id, value); else await employeeApi.removeManager(id); await reload(); feedback('Reporting manager updated.'); }
    catch (e) { setError(getApiError(e)); }
    finally { setBusy(false); }
  };
  const choosePhoto = (event) => {
    const file = event.target.files?.[0];
    event.target.value = '';
    if (!file) return;
    if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type) || file.size > 5 * 1024 * 1024) {
      setError('Choose a JPG, PNG, or WEBP image up to 5 MB.'); return;
    }
    setError(''); setPhotoFile(file);
  };
  const uploadPhoto = async () => {
    setBusy(true);
    try { await employeeApi.uploadPhoto(id, photoFile); setPhotoFile(null); await reload(); feedback('Profile photo updated.'); }
    catch (e) { setError(getApiError(e)); }
    finally { setBusy(false); }
  };
  const deletePhoto = async () => {
    setBusy(true);
    try { await employeeApi.removePhoto(id); setRemovePhoto(false); setPhotoFile(null); await reload(); feedback('Profile photo removed.'); }
    catch (e) { setError(getApiError(e)); setRemovePhoto(false); }
    finally { setBusy(false); }
  };

  if (loading) return <Loading label="Loading employee profile" />;
  if (notFound) return <EmptyState title="Employee not found" description="This employee may have been removed or the URL may be incorrect." />;
  if (error && !employee) return <div className="route-error"><InlineError message={error} /><Link className="btn btn-light" to="/employees">Back to employees</Link></div>;
  if (!employee) return <EmptyState title="Employee not found" description="This employee may have been removed or the URL may be incorrect." />;

  const status = employee.employmentStatus || 'ACTIVE';
  const photo = preview || employee.profilePhotoUrl;
  const field = (label, value) => <div className="profile-data" key={label}><span>{label}</span><strong>{value || 'Not set'}</strong></div>;
  return <>
    <div className="profile-back"><Link to="/employees"><ArrowLeft size={16} /> Employees</Link></div>
    {error && <InlineError message={error} />}
    <section className="surface-card profile-hero">
      <div className="profile-photo-wrap">{photo ? <img className="profile-photo" src={photo} alt={`${employee.name} profile`} /> : <div className="profile-photo fallback"><UserRound size={38} aria-hidden="true" /><span>{initials(employee.name)}</span></div>}</div>
      <div className="profile-hero-copy"><div className="profile-code">{employee.employeeCode || `EMP-${String(employee.id).padStart(4, '0')}`}</div><h1>{employee.name}</h1><p>{employee.designation || 'Employee'} <span>·</span> {employee.departmentName || employee.department || 'No department'}</p><div className="profile-tags"><span className={`status-badge status-${status.toLowerCase()}`}>{status.replace('_', ' ')}</span><span className="department-pill">{(employee.employmentType || 'FULL_TIME').replace('_', ' ')}</span></div></div>
      <div className="profile-hero-actions"><Link className="btn btn-primary" to={`/employees/${id}/edit`}><Edit3 size={16} /> Edit profile</Link><label className="btn btn-outline-secondary photo-pick"><Camera size={16} /> {employee.profilePhotoUrl ? 'Change photo' : 'Upload photo'}<input aria-label="Upload or replace profile photo" type="file" accept="image/jpeg,image/png,image/webp" onChange={choosePhoto} disabled={busy} /></label>{employee.profilePhotoUrl && <button className="btn btn-light" onClick={() => setRemovePhoto(true)} disabled={busy}><Trash2 size={15} /> Remove photo</button>}</div>
      {photoFile && <div className="photo-preview-actions"><span>Preview: {photoFile.name}</span><button className="btn btn-primary btn-sm" onClick={uploadPhoto} disabled={busy}><Upload size={14} /> {busy ? 'Uploading…' : 'Save photo'}</button><button className="text-button" onClick={() => setPhotoFile(null)} disabled={busy}>Cancel</button></div>}
    </section>
    <nav className="profile-tabs" aria-label="Employee profile sections">{tabs.map((item) => <button key={item} className={tab === item ? 'active' : ''} onClick={() => setTab(item)}>{item === 'personal' ? 'Personal information' : item === 'employment' ? 'Employment' : item === 'team' ? 'Manager & team' : item[0].toUpperCase() + item.slice(1)}</button>)}</nav>
    {tab === 'overview' && <div className="profile-grid"><section className="surface-card profile-section"><h2>Contact</h2><div className="contact-summary"><Mail size={17} /><a href={`mailto:${employee.email}`}>{employee.email}</a></div><div className="contact-summary"><Phone size={17} /><a href={`tel:${employee.phone}`}>{employee.phone}</a></div><div className="contact-summary"><MapPin size={17} /><span>{employee.address || 'Address not added'}</span></div></section><section className="surface-card profile-section"><h2>Employment at a glance</h2>{field('Joining date', displayDate(employee.joiningDate))}{field('Probation ends', displayDate(employee.probationEndDate))}{field('Salary', money(employee.salary))}{field('Reporting manager', employee.managerName || 'No manager assigned')}</section><section className="surface-card profile-section"><h2>Employment status</h2><label className="profile-label" htmlFor="profile-status">Current status</label><select id="profile-status" className="form-select status-select" value={status} onChange={changeStatus} disabled={busy || status === 'RESIGNED' || status === 'TERMINATED'}><option value="ACTIVE">Active</option><option value="ON_LEAVE">On leave</option><option value="RESIGNED">Resigned</option><option value="TERMINATED">Terminated</option></select><small>Departed employees cannot be reactivated in this phase.</small></section><section className="surface-card profile-section"><h2>Recent history</h2>{history.length ? history.slice(0, 3).map((item) => <div className="history-item" key={item.id || `${item.fieldName}${item.changedAt}`}><Clock3 size={16} /><div><strong>{item.fieldName}</strong><span>{item.oldValue || '—'} → {item.newValue || '—'}</span></div></div>) : <p className="muted-copy">No profile changes recorded yet.</p>}<button className="text-button" onClick={() => setTab('history')}>View all history</button></section></div>}
    {tab === 'personal' && <section className="surface-card profile-section"><h2>Personal information</h2><div className="profile-data-grid">{field('Full name', employee.name)}{field('Email', employee.email)}{field('Phone', employee.phone)}{field('Date of birth', displayDate(employee.dateOfBirth))}{field('Age', employee.age)}{field('Gender', employee.gender)}{field('Address', employee.address)}{field('Emergency contact', employee.emergencyContact)}</div></section>}
    {tab === 'employment' && <section className="surface-card profile-section"><h2>Professional information</h2><div className="profile-data-grid">{field('Employee code', employee.employeeCode)}{field('Department', employee.departmentName || employee.department)}{field('Designation', employee.designation)}{field('Salary', money(employee.salary))}{field('Employment type', employee.employmentType?.replace('_', ' '))}{field('Status', status.replace('_', ' '))}{field('Joining date', displayDate(employee.joiningDate))}{field('Probation end date', displayDate(employee.probationEndDate))}{field('Exit date', displayDate(employee.exitDate))}</div></section>}
    {tab === 'team' && <div className="profile-grid"><section className="surface-card profile-section"><h2>Reporting manager</h2><label className="profile-label" htmlFor="profile-manager">Assign or change manager</label><select id="profile-manager" className="form-select" value={employee.managerId || ''} onChange={changeManager} disabled={busy}><option value="">No reporting manager</option>{people.filter((person) => person.id !== employee.id && person.employmentStatus === 'ACTIVE').map((person) => <option key={person.id} value={person.id}>{person.name} · {person.designation || person.employeeCode}</option>)}</select>{employee.managerName && <p className="manager-current">Currently reports to <strong>{employee.managerName}</strong></p>}</section><section className="surface-card profile-section"><h2>Direct reports <span className="count-badge">{team.length}</span></h2>{team.length ? <div className="team-list">{team.map((person) => <Link className="team-person" to={`/employees/${person.id}`} key={person.id}><div className="person-initials">{initials(person.name)}</div><span><strong>{person.name}</strong><small>{person.designation || person.employeeCode}</small></span></Link>)}</div> : <EmptyState title="No direct reports" description="Employees assigned to this manager appear here." />}</section></div>}
    {tab === 'history' && <section className="surface-card profile-section"><h2>Employee history</h2>{history.length ? <div className="history-timeline">{history.map((item, index) => <article className="timeline-entry" key={item.id || `${item.fieldName}-${item.changedAt}-${index}`}><div className="timeline-dot" /><div className="timeline-content"><header><strong>{item.fieldName}</strong><time>{item.changedAt ? new Date(item.changedAt).toLocaleString() : 'Time unavailable'}</time></header><p><span>{item.oldValue || '—'}</span><b>→</b><span>{item.newValue || '—'}</span></p><small>Changed by {item.changedBy || 'system'}</small></div></article>)}</div> : <EmptyState title="No history yet" description="Important employee profile changes will be listed here." />}</section>}
    {removePhoto && <ConfirmDialog title="Remove profile photo?" message="The current photo will be removed from this employee profile." busy={busy} onCancel={() => setRemovePhoto(false)} onConfirm={deletePhoto} />}
    {pendingStatus && <ConfirmDialog title={`${pendingStatus === 'RESIGNED' ? 'Mark as resigned' : 'Terminate employee'}?`} message="This records an exit date and locks the employee into a departed status. This action cannot be reversed in this phase." busy={busy} onCancel={() => setPendingStatus(null)} onConfirm={async () => { const next = pendingStatus; setPendingStatus(null); await saveStatus(next); }} />}
  </>;
}
