import { useEffect, useState } from 'react';
import { getApiError } from '../../api/axiosConfig';
import { departmentApi } from '../../api/departmentApi';
import { Modal, Loading, InlineError } from '../../components/common/Feedback';

const blank = { name: '', email: '', phone: '', salary: '', age: '', designation: '', gender: '', departmentId: '' };

export default function EmployeeForm({ employee, onClose, onSaved }) {
  const [form, setForm] = useState(blank);
  const [departments, setDepartments] = useState([]);
  const [loadingDepartments, setLoadingDepartments] = useState(true);
  const [error, setError] = useState('');
  const [fieldError, setFieldError] = useState({});
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    departmentApi.list().then((rows) => setDepartments(Array.isArray(rows) ? rows : []))
      .catch((e) => setError(getApiError(e))).finally(() => setLoadingDepartments(false));
    if (employee) setForm({ ...blank, ...employee, departmentId: employee.departmentId ?? '' });
  }, [employee]);

  const change = (event) => {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
    setFieldError((current) => ({ ...current, [name]: '' }));
  };
  const validate = () => {
    const issues = {};
    if (!form.name.trim()) issues.name = 'Enter the employee name.';
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) issues.email = 'Enter a valid email address.';
    if (!form.phone.trim()) issues.phone = 'Enter a phone number.';
    if (!form.salary || Number(form.salary) <= 0) issues.salary = 'Salary must be greater than zero.';
    if (!form.age || Number(form.age) < 18) issues.age = 'Employees must be at least 18 years old.';
    if (!form.designation.trim()) issues.designation = 'Enter a designation.';
    if (!form.gender) issues.gender = 'Select a gender.';
    if (!form.departmentId) issues.departmentId = 'Select a department.';
    setFieldError(issues); return Object.keys(issues).length === 0;
  };
  const submit = async (event) => {
    event.preventDefault(); setError('');
    if (!validate()) return;
    setBusy(true);
    const payload = { ...form, name: form.name.trim(), email: form.email.trim(), phone: form.phone.trim(),
      salary: Number(form.salary), age: Number(form.age), departmentId: Number(form.departmentId) };
    try { await onSaved(payload); }
    catch (e) {
      setError(getApiError(e));
      const fieldErrors = e?.response?.data?.fieldErrors;
      if (fieldErrors) setFieldError(Object.fromEntries(Object.entries(fieldErrors).map(([key, value]) => [key, value])));
    } finally { setBusy(false); }
  };
  const input = (label, name, type = 'text', props = {}) => <div className="form-field" key={name}>
    <label htmlFor={`employee-${name}`}>{label}<span className="required-mark"> *</span></label>
    <input id={`employee-${name}`} className={`form-control ${fieldError[name] ? 'is-invalid' : ''}`} name={name} type={type} value={form[name] ?? ''} onChange={change} {...props} />
    {fieldError[name] && <div className="invalid-feedback">{fieldError[name]}</div>}
  </div>;

  return <Modal title={employee ? 'Edit employee' : 'Add employee'} subtitle="Employee details and department assignment" onClose={onClose} size="modal-wide">
    {error && <div className="form-alert"><InlineError message={error} /></div>}
    {loadingDepartments ? <Loading label="Loading departments" /> : <form onSubmit={submit} noValidate>
      <div className="form-grid">
        {input('Full name', 'name', 'text', { autoComplete: 'name', placeholder: 'e.g. Priya Sharma' })}
        {input('Email address', 'email', 'email', { autoComplete: 'email', placeholder: 'name@company.com' })}
        {input('Phone number', 'phone', 'tel', { autoComplete: 'tel', placeholder: '+91 98765 43210' })}
        {input('Salary', 'salary', 'number', { min: '0.01', step: '0.01', placeholder: 'e.g. 65000' })}
        {input('Age', 'age', 'number', { min: '18', max: '100', placeholder: 'e.g. 28' })}
        {input('Designation', 'designation', 'text', { placeholder: 'e.g. Product Designer' })}
        <div className="form-field"><label htmlFor="employee-gender">Gender<span className="required-mark"> *</span></label><select id="employee-gender" name="gender" className={`form-select ${fieldError.gender ? 'is-invalid' : ''}`} value={form.gender} onChange={change}><option value="">Select gender</option><option>Female</option><option>Male</option><option>Non-binary</option><option>Prefer not to say</option></select>{fieldError.gender && <div className="invalid-feedback">{fieldError.gender}</div>}</div>
        <div className="form-field"><label htmlFor="employee-departmentId">Department<span className="required-mark"> *</span></label><select id="employee-departmentId" name="departmentId" className={`form-select ${fieldError.departmentId ? 'is-invalid' : ''}`} value={form.departmentId} onChange={change}><option value="">Select department</option>{departments.map((d) => <option value={d.id} key={d.id}>{d.name}</option>)}</select>{fieldError.departmentId && <div className="invalid-feedback">{fieldError.departmentId}</div>}{departments.length === 0 && <small className="field-hint">Add a department before creating an employee.</small>}</div>
      </div>
      <div className="modal-actions"><button type="button" className="btn btn-light" onClick={onClose} disabled={busy}>Cancel</button><button type="submit" className="btn btn-primary" disabled={busy || loadingDepartments || departments.length === 0}>{busy ? 'Saving…' : employee ? 'Save changes' : 'Create employee'}</button></div>
    </form>}
  </Modal>;
}
