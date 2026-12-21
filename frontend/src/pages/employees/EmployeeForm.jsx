import { useEffect, useState } from 'react';
import { getApiError } from '../../api/axiosConfig';
import { departmentApi } from '../../api/departmentApi';
import { employeeApi } from '../../api/employeeApi';
import { Modal, Loading, InlineError } from '../../components/common/Feedback';

const blank = { name: '', email: '', phone: '', salary: '', age: '', designation: '', gender: '', departmentId: '', dateOfBirth: '', joiningDate: '', probationEndDate: '', employmentType: 'FULL_TIME', managerId: '', address: '', emergencyContact: '' };

export default function EmployeeForm({ employee, onClose, onSaved }) {
  const [form, setForm] = useState(blank);
  const [departments, setDepartments] = useState([]);
  const [managers, setManagers] = useState([]);
  const [loadingManagers, setLoadingManagers] = useState(false);
  const [loadingDepartments, setLoadingDepartments] = useState(true);
  const [error, setError] = useState('');
  const [fieldError, setFieldError] = useState({});
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    departmentApi.list(controller.signal)
      .then((rows) => { setDepartments(Array.isArray(rows) ? rows : []); })
      .catch((e) => { if (e.name !== 'CanceledError') setError(getApiError(e)); })
      .finally(() => setLoadingDepartments(false));
    if (employee) setForm({ ...blank, ...employee, departmentId: employee.departmentId ?? '', managerId: employee.managerId ?? '' });
    return () => controller.abort();
  }, [employee]);

  useEffect(() => {
    if (!form.departmentId) { setManagers([]); setLoadingManagers(false); return; }
    const controller = new AbortController();
    setLoadingManagers(true);
    employeeApi.managersByDepartment(form.departmentId, controller.signal)
      .then((eligible) => {
        const result = Array.isArray(eligible) ? eligible : [];
        setManagers(result);
        setForm((current) => current.managerId && !result.some((item) => String(item.id) === String(current.managerId))
          ? { ...current, managerId: '' } : current);
      })
      .catch((e) => { if (e.name !== 'CanceledError') { setManagers([]); setError(getApiError(e)); } })
      .finally(() => { if (!controller.signal.aborted) setLoadingManagers(false); });
    return () => controller.abort();
  }, [form.departmentId]);

  const change = (event) => {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value, ...(name === 'departmentId' ? { managerId: '' } : {}) }));
    if (name === 'departmentId') setManagers([]);
    setFieldError((current) => ({ ...current, [name]: '' }));
  };
  const validate = () => {
    const issues = {};
    if (!form.name.trim()) issues.name = 'Enter the employee name.';
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) issues.email = 'Enter a valid email address.';
    if (!form.phone.trim()) issues.phone = 'Enter a phone number.';
    if (!form.salary || Number(form.salary) <= 0) issues.salary = 'Salary must be greater than zero.';
    if (!form.age || Number(form.age) < 18) issues.age = 'Employees must be at least 18 years old.';
    if (form.dateOfBirth && Math.floor((Date.now() - new Date(`${form.dateOfBirth}T00:00:00`).getTime()) / 31557600000) !== Number(form.age)) issues.dateOfBirth = 'Age does not match date of birth.';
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
    payload.managerId = form.managerId ? Number(form.managerId) : null;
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
        {input('Gender', 'gender', 'text', { placeholder: 'Enter gender' })}
        {input('Date of birth', 'dateOfBirth', 'date')}
        {input('Joining date', 'joiningDate', 'date')}
        {input('Probation end date', 'probationEndDate', 'date')}
        <div className="form-field"><label htmlFor="employee-employmentType">Employment type</label><select id="employee-employmentType" name="employmentType" className="form-select" value={form.employmentType || 'FULL_TIME'} onChange={change}><option value="FULL_TIME">Full time</option><option value="PART_TIME">Part time</option><option value="CONTRACT">Contract</option><option value="INTERN">Intern</option></select></div>
        <div className="form-field"><label htmlFor="employee-managerId">Reporting manager</label><select id="employee-managerId" name="managerId" className="form-select" value={form.managerId ?? ''} onChange={change} disabled={!form.departmentId || loadingManagers}><option value="">No reporting manager</option>{managers.filter((person) => person.id !== employee?.id).map((person) => <option value={person.id} key={person.id}>{person.name} · {person.designation || person.employeeCode}</option>)}</select><small className="field-hint">{loadingManagers ? 'Loading managers for this department…' : form.departmentId && managers.length === 0 ? 'No active managers are available in this department.' : 'Only active managers in the selected department are listed.'}</small></div>
        <div className="form-field"><label htmlFor="employee-address">Address</label><textarea id="employee-address" name="address" className="form-control" rows="2" value={form.address || ''} onChange={change} maxLength="1000" /></div>
        {input('Emergency contact', 'emergencyContact', 'tel', { placeholder: 'Name and phone number' })}
        <div className="form-field"><label htmlFor="employee-departmentId">Department<span className="required-mark"> *</span></label><select id="employee-departmentId" name="departmentId" className={`form-select ${fieldError.departmentId ? 'is-invalid' : ''}`} value={form.departmentId} onChange={change}><option value="">Select department</option>{departments.map((d) => <option value={d.id} key={d.id}>{d.name}</option>)}</select>{fieldError.departmentId && <div className="invalid-feedback">{fieldError.departmentId}</div>}{departments.length === 0 && <small className="field-hint">Add a department before creating an employee.</small>}</div>
      </div>
      <div className="modal-actions"><button type="button" className="btn btn-light" onClick={onClose} disabled={busy}>Cancel</button><button type="submit" className="btn btn-primary" disabled={busy || loadingDepartments || departments.length === 0}>{busy ? 'Saving…' : employee ? 'Save changes' : 'Create employee'}</button></div>
    </form>}
  </Modal>;
}
