import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { employeeApi } from '../../api/employeeApi';
import { getApiError } from '../../api/axiosConfig';
import { Loading, InlineError } from '../../components/common/Feedback';
import EmployeeForm from './EmployeeForm';
import { notifyEvent } from '../../App';

export default function EmployeeRouteForm({ edit = false }) {
  const { id } = useParams();
  const navigate = useNavigate();
  const [employee, setEmployee] = useState(null);
  const [loading, setLoading] = useState(edit);
  const [error, setError] = useState('');
  const [notFound, setNotFound] = useState(false);
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    if (!edit) return;
    const controller = new AbortController();
    setLoading(true); setError(''); setNotFound(false); setEmployee(null);
    employeeApi.profile(id, controller.signal).then(setEmployee).catch((e) => {
      if (e.name !== 'CanceledError') { setNotFound(e?.response?.status === 404); setError(getApiError(e)); }
    }).finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [edit, id, attempt]);

  const save = async (payload) => {
    if (edit) await employeeApi.saveProfile(id, payload);
    else await employeeApi.create(payload);
    notifyEvent.dispatchEvent(new CustomEvent('notify', { detail: { type: 'success', message: edit ? 'Employee profile updated.' : 'Employee added successfully.' } }));
    navigate(edit ? `/employees/${id}` : '/employees');
  };

  if (edit && loading) return <Loading label="Loading employee profile" />;
  if (edit && notFound) return <div className="route-error"><p>This employee could not be found.</p><button className="btn btn-light" onClick={() => navigate('/employees')}>Back to employees</button></div>;
  if (edit && error) return <div className="route-error"><InlineError message={error} onRetry={() => setAttempt((current) => current + 1)} /><button className="btn btn-light" onClick={() => navigate('/employees')}>Back to employees</button></div>;
  return <EmployeeForm employee={employee} onClose={() => navigate(edit && id ? `/employees/${id}` : '/employees')} onSaved={save} />;
}
