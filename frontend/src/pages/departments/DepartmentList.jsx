import { useCallback, useEffect, useMemo, useState } from 'react';
import { ArrowRight, Building2, Eye, Pencil, Plus, Search, Trash2, Users } from 'lucide-react';
import { departmentApi } from '../../api/departmentApi';
import { employeeApi } from '../../api/employeeApi';
import { getApiError } from '../../api/axiosConfig';
import { ConfirmDialog, EmptyState, InlineError, Loading, Modal } from '../../components/common/Feedback';
import DepartmentForm from './DepartmentForm';
import { notifyEvent } from '../../App';

export default function DepartmentList() {
  const [departments, setDepartments] = useState([]);
  const [search, setSearch] = useState('');
  const [counts, setCounts] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [selected, setSelected] = useState(null);
  const [deleting, setDeleting] = useState(null);
  const [deleteBusy, setDeleteBusy] = useState(false);
  const [detailBusy, setDetailBusy] = useState(false);

  const load = useCallback(async () => {
    setLoading(true); setError('');
    try {
      const rows = await departmentApi.list();
      const safe = Array.isArray(rows) ? rows : [];
      setDepartments(safe);
      const details = await Promise.allSettled(safe.map((d) => departmentApi.details(d.id)));
      setCounts(Object.fromEntries(details.map((item, index) => [safe[index].id,
        item.status === 'fulfilled' ? (item.value?.employees?.length || 0) : 0])));
    } catch (e) { setError(getApiError(e)); }
    finally { setLoading(false); }
  }, []);
  useEffect(() => { load(); }, [load]);
  const filtered = useMemo(() => departments.filter((d) => `${d.name} ${d.description}`.toLowerCase().includes(search.toLowerCase())), [departments, search]);
  const save = async (payload) => {
    if (editing) await departmentApi.update(editing.id, payload); else await departmentApi.create(payload);
    setFormOpen(false); setEditing(null); await load();
    notifyEvent.dispatchEvent(new CustomEvent('notify', { detail: { type: 'success', message: editing ? 'Department updated.' : 'Department created.' } }));
  };
  const remove = async () => {
    if (!deleting) return;
    setDeleteBusy(true);
    try { await departmentApi.remove(deleting.id); setDeleting(null); await load(); notifyEvent.dispatchEvent(new CustomEvent('notify', { detail: { type: 'success', message: 'Department deleted.' } })); }
    catch (e) { setError(getApiError(e)); setDeleting(null); }
    finally { setDeleteBusy(false); }
  };
  const viewDepartment = async (department) => {
    setDetailBusy(true); setSelected({ ...department, employees: [] });
    try {
      const details = await departmentApi.details(department.id);
      const employees = Array.isArray(details?.employees) ? details.employees : await employeeApi.byDepartmentId(department.id);
      setSelected({ ...department, ...details, employees });
    } catch (e) { setSelected({ ...department, employees: [], detailError: getApiError(e) }); }
    finally { setDetailBusy(false); }
  };

  return <>
    <div className="page-heading"><div><div className="eyebrow">ORGANIZATION</div><h1>Departments</h1><p>Manage teams and see how your organization is structured.</p></div><button className="btn btn-primary" onClick={() => { setEditing(null); setFormOpen(true); }}><Plus size={17} /> Add department</button></div>
    {error && <InlineError message={error} onRetry={load} />}
    <section className="surface-card department-card">
      <div className="table-toolbar"><div className="record-count"><div className="tiny-icon"><Building2 size={17} /></div><strong>{loading ? '—' : filtered.length}</strong><span>departments</span></div><div className="search-input-wrap department-search"><Search size={16} /><input className="form-control" placeholder="Search departments…" value={search} onChange={(e) => setSearch(e.target.value)} /></div></div>
      {loading ? <Loading label="Loading departments" /> : filtered.length === 0 ? <EmptyState title={search ? 'No matching departments' : 'No departments yet'} description={search ? 'Try a different department name or description.' : 'Add a department to organize your employees into teams.'} /> :
        <div className="department-grid">{filtered.map((department, index) => <article className="department-tile" key={department.id}>
          <div className="department-tile-top"><div className={`department-icon dept-icon-${index % 4}`}><Building2 size={20} /></div><div className="department-actions"><button className="icon-button" title="View details" aria-label={`View ${department.name}`} onClick={() => viewDepartment(department)}><Eye size={16} /></button><button className="icon-button" title="Edit" aria-label={`Edit ${department.name}`} onClick={() => { setEditing(department); setFormOpen(true); }}><Pencil size={16} /></button><button className="icon-button danger-hover" title="Delete" aria-label={`Delete ${department.name}`} onClick={() => setDeleting(department)}><Trash2 size={16} /></button></div></div>
          <div className="dept-id">DEPARTMENT · {String(department.id).padStart(3, '0')}</div><h2>{department.name}</h2><p className="dept-description">{department.description || 'No description provided.'}</p>
          <div className="department-tile-footer"><span><Users size={15} /> {counts[department.id] ?? 0} employees</span><button className="link-quiet" onClick={() => viewDepartment(department)}>View team <ArrowRight size={14} /></button></div>
        </article>)}</div>}
    </section>
    {formOpen && <DepartmentForm department={editing} onClose={() => { setFormOpen(false); setEditing(null); }} onSaved={save} />}
    {deleting && <ConfirmDialog title="Delete department?" message={`This will remove ${deleting.name}. Departments with assigned employees may be protected by the backend.`} busy={deleteBusy} onCancel={() => setDeleting(null)} onConfirm={remove} />}
    {selected && <Modal title={selected.name} subtitle="Department overview and team members" onClose={() => setSelected(null)} size="modal-wide">
      <div className="department-overview"><div className="dept-detail-icon"><Building2 size={21} /></div><div><span>DEPARTMENT · {String(selected.id).padStart(3, '0')}</span><p>{selected.description || 'No description provided.'}</p></div></div>
      <div className="team-section"><div className="section-heading"><div><h2>Team members</h2><p>{detailBusy ? 'Loading employees…' : `${selected.employees?.length || 0} employees in this department`}</p></div></div>
        {detailBusy ? <Loading label="Loading team" /> : selected.detailError ? <InlineError message={selected.detailError} /> : selected.employees?.length ? <div className="team-member-list">{selected.employees.map((person) => <div className="team-member" key={person.id}><div className="person-initials">{person.name?.split(' ').map((n) => n[0]).slice(0, 2).join('').toUpperCase()}</div><div><strong>{person.name}</strong><small>{person.designation || 'Employee'}</small></div><span>{person.email}</span></div>)}</div> : <EmptyState title="No employees assigned" description="Employees assigned to this department will appear here." />}
      </div>
      <div className="modal-actions"><button className="btn btn-light" onClick={() => setSelected(null)}>Close</button></div>
    </Modal>}
  </>;
}
