import { useState } from 'react';
import { getApiError } from '../../api/axiosConfig';
import { Modal, InlineError } from '../../components/common/Feedback';

export default function DepartmentForm({ department, onClose, onSaved }) {
  const [form, setForm] = useState({ name: department?.name || '', description: department?.description || '' });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const submit = async (event) => {
    event.preventDefault(); setError('');
    const next = {};
    if (!form.name.trim()) next.name = 'Department name is required.';
    if (!form.description.trim()) next.description = 'Add a short description.';
    setErrors(next); if (Object.keys(next).length) return;
    setBusy(true);
    try { await onSaved({ name: form.name.trim(), description: form.description.trim() }); }
    catch (e) { setError(getApiError(e)); }
    finally { setBusy(false); }
  };
  return <Modal title={department ? 'Edit department' : 'Add department'} subtitle="Define a team in your organization" onClose={onClose}>
    {error && <div className="form-alert"><InlineError message={error} /></div>}
    <form onSubmit={submit} noValidate>
      <div className="form-field"><label htmlFor="department-name">Department name<span className="required-mark"> *</span></label><input id="department-name" className={`form-control ${errors.name ? 'is-invalid' : ''}`} value={form.name} maxLength={80} placeholder="e.g. Engineering" onChange={(e) => setForm({ ...form, name: e.target.value })} />{errors.name && <div className="invalid-feedback">{errors.name}</div>}</div>
      <div className="form-field mt-3"><label htmlFor="department-description">Description<span className="required-mark"> *</span></label><textarea id="department-description" rows="4" maxLength={300} className={`form-control ${errors.description ? 'is-invalid' : ''}`} value={form.description} placeholder="What does this team do?" onChange={(e) => setForm({ ...form, description: e.target.value })} />{errors.description && <div className="invalid-feedback">{errors.description}</div>}<small className="field-hint">{form.description.length}/300 characters</small></div>
      <div className="modal-actions"><button type="button" className="btn btn-light" disabled={busy} onClick={onClose}>Cancel</button><button className="btn btn-primary" disabled={busy}>{busy ? 'Saving…' : department ? 'Save changes' : 'Create department'}</button></div>
    </form>
  </Modal>;
}
