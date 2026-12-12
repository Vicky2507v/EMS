import { useCallback, useEffect, useState } from 'react';
import { ArrowDownUp, Eye, Pencil, Plus, Search, Trash2, Users } from 'lucide-react';
import { employeeApi } from '../../api/employeeApi';
import { getApiError } from '../../api/axiosConfig';
import { ConfirmDialog, EmptyState, InlineError, Loading, Modal } from '../../components/common/Feedback';
import EmployeeForm from './EmployeeForm';
import { notifyEvent } from '../../App';

const SEARCH_OPTIONS = [
  ['all', 'All employees'], ['name', 'Name'], ['department', 'Department'], ['email', 'Email'], ['phone', 'Phone'],
  ['salary', 'Salary'], ['age', 'Age'], ['designation', 'Designation'], ['gender', 'Gender'],
];
const currency = (value) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(value || 0));
const personInitials = (name = '') => name.split(' ').map((n) => n[0]).slice(0, 2).join('').toUpperCase();

export default function EmployeeList() {
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchType, setSearchType] = useState('all');
  const [query, setQuery] = useState('');
  const [activeSearch, setActiveSearch] = useState(null);
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [deleting, setDeleting] = useState(null);
  const [deleteBusy, setDeleteBusy] = useState(false);
  const [viewing, setViewing] = useState(null);

  const load = useCallback(async () => {
    setLoading(true); setError('');
    try { const rows = await employeeApi.list(); setEmployees(Array.isArray(rows) ? rows : []); setActiveSearch(null); }
    catch (e) { setError(getApiError(e)); }
    finally { setLoading(false); }
  }, []);
  useEffect(() => { load(); }, [load]);
  const runSearch = async (event) => {
    event.preventDefault();
    if (searchType === 'all' || !query.trim()) { setActiveSearch(null); return load(); }
    setLoading(true); setError(''); setActiveSearch({ type: searchType, query });
    try { setEmployees(await employeeApi.search(searchType, query.trim())); }
    catch (e) {
      if (e?.response?.status === 404) setEmployees([]);
      else setError(getApiError(e));
    } finally { setLoading(false); }
  };
  const save = async (payload) => {
    if (editing) await employeeApi.update(editing.id, payload); else await employeeApi.create(payload);
    await load(); setFormOpen(false); setEditing(null);
    notifyEvent.dispatchEvent(new CustomEvent('notify', { detail: { type: 'success', message: editing ? 'Employee details updated.' : 'Employee added.' } }));
  };
  const remove = async () => {
    if (!deleting) return;
    setDeleteBusy(true);
    try { await employeeApi.remove(deleting.id); await load(); setDeleting(null); notifyEvent.dispatchEvent(new CustomEvent('notify', { detail: { type: 'success', message: 'Employee deleted.' } })); }
    catch (e) { setError(getApiError(e)); setDeleting(null); }
    finally { setDeleteBusy(false); }
  };
  const showAdd = () => { setEditing(null); setFormOpen(true); };
  const showEdit = (employee) => { setEditing(employee); setFormOpen(true); };

  return <>
    <div className="page-heading"><div><div className="eyebrow">PEOPLE DIRECTORY</div><h1>Employees</h1><p>Manage employee records, roles, and team assignments.</p></div>
      <button className="btn btn-primary" onClick={showAdd}><Plus size={17} /> Add employee</button></div>
    {error && <InlineError message={error} onRetry={load} />}
    <section className="surface-card table-card">
      <div className="table-toolbar"><div className="record-count"><div className="tiny-icon"><Users size={17} /></div><strong>{loading ? '—' : employees.length}</strong><span>{activeSearch ? 'matching employees' : 'employees'}</span></div>
        <form className="search-form" onSubmit={runSearch}><select aria-label="Search by" value={searchType} onChange={(e) => setSearchType(e.target.value)} className="form-select search-select">{SEARCH_OPTIONS.map(([value, label]) => <option key={value} value={value}>{label}</option>)}</select>
          <div className="search-input-wrap"><Search size={16} /><input className="form-control" value={query} onChange={(e) => setQuery(e.target.value)} placeholder={searchType === 'all' ? 'Search employees…' : `Search by ${searchType}…`} aria-label="Search employees" /></div>
          <button type="submit" className="btn btn-outline-secondary search-submit">Search</button></form>
      </div>
      {loading ? <Loading label="Loading employees" /> : employees.length === 0 ? <EmptyState title={activeSearch ? 'No matching employees' : 'No employees yet'} description={activeSearch ? 'Check the search value and try again.' : 'Add your first employee to get the directory started.'} /> :
        <div className="table-responsive"><table className="table employee-table align-middle"><thead><tr><th><span className="th-label">EMPLOYEE <ArrowDownUp size={12} /></span></th><th>CONTACT</th><th>DEPARTMENT</th><th>DESIGNATION</th><th>AGE / GENDER</th><th className="text-end">SALARY</th><th className="text-end">ACTIONS</th></tr></thead><tbody>
          {employees.map((employee) => <tr key={employee.id}>
            <td><div className="employee-cell"><div className="person-initials">{personInitials(employee.name)}</div><div><button className="employee-name" onClick={() => setViewing(employee)}>{employee.name}</button><small>EMP-{String(employee.id).padStart(4, '0')}</small></div></div></td>
            <td><div className="contact-cell"><span>{employee.email}</span><small>{employee.phone}</small></div></td>
            <td><span className="department-pill">{employee.departmentName || employee.department || '—'}</span></td>
            <td className="designation-cell">{employee.designation || '—'}</td>
            <td><span>{employee.age ?? '—'}</span><small className="subtle-line">{employee.gender || '—'}</small></td>
            <td className="salary-cell">{currency(employee.salary)}</td>
            <td><div className="row-actions"><button className="icon-button" aria-label={`View ${employee.name}`} title="View" onClick={() => setViewing(employee)}><Eye size={16} /></button><button className="icon-button" aria-label={`Edit ${employee.name}`} title="Edit" onClick={() => showEdit(employee)}><Pencil size={16} /></button><button className="icon-button danger-hover" aria-label={`Delete ${employee.name}`} title="Delete" onClick={() => setDeleting(employee)}><Trash2 size={16} /></button></div></td>
          </tr>)}
        </tbody></table></div>}
      <div className="table-footer">Showing {loading ? '—' : employees.length} {activeSearch ? 'matching ' : ''}employee{employees.length === 1 ? '' : 's'}</div>
    </section>
    {formOpen && <EmployeeForm employee={editing} onClose={() => { setFormOpen(false); setEditing(null); }} onSaved={save} />}
    {deleting && <ConfirmDialog title="Delete employee?" message={`This will permanently remove ${deleting.name}'s employee record.`} busy={deleteBusy} onCancel={() => setDeleting(null)} onConfirm={remove} />}
    {viewing && <Modal title={viewing.name} subtitle={`${viewing.designation || 'Employee'} · ${viewing.departmentName || viewing.department || 'No department'}`} onClose={() => setViewing(null)}>
      <div className="detail-grid">{[['Employee ID', `EMP-${String(viewing.id).padStart(4, '0')}`], ['Email', viewing.email], ['Phone', viewing.phone], ['Age', viewing.age], ['Gender', viewing.gender], ['Salary', currency(viewing.salary)], ['Department', viewing.departmentName || viewing.department]].map(([label, value]) => <div className="detail-item" key={label}><span>{label}</span><strong>{value || '—'}</strong></div>)}</div>
      <div className="modal-actions"><button className="btn btn-light" onClick={() => setViewing(null)}>Close</button><button className="btn btn-primary" onClick={() => { setViewing(null); showEdit(viewing); }}><Pencil size={15} /> Edit employee</button></div>
    </Modal>}
  </>;
}
