import { useEffect, useState } from 'react';
import { ArrowLeft, Mail, UserRound } from 'lucide-react';
import { Link, useParams } from 'react-router-dom';
import { employeeApi } from '../../api/employeeApi';
import { getApiError } from '../../api/axiosConfig';
import { EmptyState, InlineError, Loading } from '../../components/common/Feedback';
export default function ManagerMemberPage() {
  const { id } = useParams(); const [person, setPerson] = useState(null); const [loading, setLoading] = useState(true); const [error, setError] = useState('');
  useEffect(() => { const controller = new AbortController(); setLoading(true); setError(''); setPerson(null); employeeApi.managerMember(id, controller.signal).then(setPerson).catch((e) => { if (e.name !== 'CanceledError') setError(getApiError(e)); }).finally(() => { if (!controller.signal.aborted) setLoading(false); }); return () => controller.abort(); }, [id]);
  if (loading) return <Loading label="Loading team member" />;
  if (error) return <><InlineError message={error} /><Link to="/manager/team">Back to my team</Link></>;
  if (!person) return <EmptyState title="Team member not found" />;
  return <><Link className="profile-back" to="/manager/team"><ArrowLeft size={16} /> My team</Link><section className="surface-card profile-hero"><div className="profile-photo-wrap">{person.profilePhotoUrl ? <img className="profile-photo" src={person.profilePhotoUrl} alt={`${person.name} profile`} /> : <div className="profile-photo fallback"><UserRound size={36} /></div>}</div><div className="profile-hero-copy"><div className="profile-code">{person.employeeCode}</div><h1>{person.name}</h1><p>{person.designation} · {person.departmentName}</p><span className={`status-badge status-${(person.employmentStatus || 'ACTIVE').toLowerCase()}`}>{(person.employmentStatus || 'ACTIVE').replace('_', ' ')}</span></div></section><section className="surface-card profile-section manager-member-data"><h2>Team information</h2><div className="profile-data-grid"><div className="profile-data"><span>Email</span><strong><Mail size={15} /> <a href={`mailto:${person.email}`}>{person.email}</a></strong></div><div className="profile-data"><span>Designation</span><strong>{person.designation || 'Not set'}</strong></div><div className="profile-data"><span>Department</span><strong>{person.departmentName || 'Not set'}</strong></div><div className="profile-data"><span>Reporting manager</span><strong>{person.managerName || 'Not set'}</strong></div></div></section></>;
}
