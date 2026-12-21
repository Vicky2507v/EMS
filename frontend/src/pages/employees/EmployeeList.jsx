import { useEffect, useMemo, useState } from 'react';
import { ChevronDown, Download, Eye, Pencil, Plus, Search, Trash2, Users } from 'lucide-react';
import { Link, useSearchParams } from 'react-router-dom';
import { employeeApi } from '../../api/employeeApi';
import { departmentApi } from '../../api/departmentApi';
import { getApiError } from '../../api/axiosConfig';
import { ConfirmDialog, EmptyState, InlineError, Loading } from '../../components/common/Feedback';
import { notifyEvent } from '../../App';

const DEFAULTS = { name: '', employeeCode: '', departmentId: '', designation: '', status: '', employmentType: '', joiningDateFrom: '', joiningDateTo: '', managerId: '' };
const FILTER_KEYS = Object.keys(DEFAULTS);
const initials = (name = '') => name.split(' ').map((part) => part[0]).slice(0, 2).join('').toUpperCase() || '—';
const readFilters = (params) => Object.fromEntries(FILTER_KEYS.map((key) => [key, params.get(key) || '']));

export default function EmployeeList() {
  const [searchParams, setSearchParams] = useSearchParams();
  const query = searchParams.toString();
  const [filters, setFilters] = useState(() => readFilters(searchParams));
  const [departments, setDepartments] = useState([]);
  const [managers, setManagers] = useState([]);
  const [stats, setStats] = useState(null);
  const [showAdvanced, setShowAdvanced] = useState(false);
  const [rows, setRows] = useState([]);
  const [pageInfo, setPageInfo] = useState({ page: 0, size: 10, totalElements: 0, totalPages: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [deleting, setDeleting] = useState(null);
  const [deleteBusy, setDeleteBusy] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    departmentApi.list(controller.signal).then((result) => setDepartments(Array.isArray(result) ? result : [])).catch(() => {});
    employeeApi.managers(controller.signal).then((people) => setManagers(Array.isArray(people) ? people : [])).catch(() => {});
    employeeApi.stats(controller.signal).then(setStats).catch(() => {});
    return () => controller.abort();
  }, []);

  useEffect(() => {
    const controller = new AbortController();
    const params = new URLSearchParams(query);
    setFilters(readFilters(params)); setLoading(true); setError('');
    const request = Object.fromEntries(params.entries());
    request.page = Number(request.page || 0); request.size = Number(request.size || 10);
    employeeApi.filter(request, controller.signal).then((result) => {
      setRows(Array.isArray(result.content) ? result.content : []);
      setPageInfo({ page: result.number ?? request.page, size: result.size ?? request.size, totalElements: result.totalElements ?? 0, totalPages: result.totalPages ?? 0 });
    }).catch((e) => { if (e.name !== 'CanceledError') setError(getApiError(e)); })
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [query]);

  const activeFilterCount = useMemo(() => FILTER_KEYS.filter((key) => searchParams.get(key)).length, [query]);
  const updateFilter = (event) => setFilters((current) => ({ ...current, [event.target.name]: event.target.value }));
  const applyFilters = (event) => {
    event.preventDefault();
    const params = new URLSearchParams();
    FILTER_KEYS.forEach((key) => { if (filters[key]) params.set(key, filters[key]); });
    params.set('page', '0'); params.set('size', searchParams.get('size') || '10'); params.set('sort', searchParams.get('sort') || 'name,asc');
    setSearchParams(params);
  };
  const clearFilters = () => { setFilters(DEFAULTS); setSearchParams({ page: '0', size: searchParams.get('size') || '10', sort: 'name,asc' }); };
  const goToPage = (page) => { const next = new URLSearchParams(query); next.set('page', String(page)); setSearchParams(next); };
  const sortBy = (field) => { const next = new URLSearchParams(query); const current = next.get('sort') || 'name,asc'; const [name, direction = 'asc'] = current.split(','); next.set('sort', name === field && direction === 'asc' ? `${field},desc` : `${field},asc`); next.set('page', '0'); setSearchParams(next); };
  const remove = async () => {
    if (!deleting) return;
    setDeleteBusy(true);
    try { await employeeApi.remove(deleting.id); setDeleting(null); setSearchParams(new URLSearchParams(query)); notifyEvent.dispatchEvent(new CustomEvent('notify', { detail: { type: 'success', message: 'Employee record deleted.' } })); }
    catch (e) { setError(getApiError(e)); setDeleting(null); }
    finally { setDeleteBusy(false); }
  };
  const downloadExcel = async () => {
    try {
      const params = Object.fromEntries(new URLSearchParams(query).entries()); delete params.page; delete params.size; delete params.sort;
      const response = await employeeApi.export(params);
      const url = URL.createObjectURL(response.data); const anchor = document.createElement('a'); anchor.href = url; anchor.download = 'orgnexa-employees.xlsx'; anchor.click(); URL.revokeObjectURL(url);
    } catch (e) { setError(getApiError(e)); }
  };

  return <>
    <div className="page-heading"><div><div className="eyebrow">PEOPLE DIRECTORY</div><h1>Employee Management</h1><p>Find employees, review their profiles, and manage team assignments.</p></div><div className="heading-actions"><button className="btn btn-outline-secondary" onClick={downloadExcel}><Download size={16} /> Export Excel</button><Link className="btn btn-primary" to="/employees/new"><Plus size={17} /> Add employee</Link></div></div>
    <div className="stats-grid employee-stats-grid"><article className="surface-card stat-card"><span>Total employees</span><strong>{stats?.totalEmployees ?? '—'}</strong><div><Users size={16} /> Organization directory</div></article><article className="surface-card stat-card"><span>Active employees</span><strong>{stats?.activeEmployees ?? '—'}</strong><div><span className="stat-dot active" /> Current workforce</div></article><article className="surface-card stat-card"><span>On leave</span><strong>{stats?.onLeaveEmployees ?? '—'}</strong><div><span className="stat-dot leave" /> Temporary leave</div></article><article className="surface-card stat-card"><span>Departments</span><strong>{stats?.departments ?? '—'}</strong><div><Users size={16} /> Across Orgnexa</div></article></div>
    {error && <InlineError message={error} onRetry={() => setSearchParams(new URLSearchParams(query))} />}
    <section className="surface-card table-card">
      <form className="advanced-filters" onSubmit={applyFilters}>
        <div className="filter-heading"><div className="record-count"><div className="tiny-icon"><Users size={17} /></div><strong>{loading ? '—' : pageInfo.totalElements.toLocaleString()}</strong><span>employees</span>{activeFilterCount > 0 && <span className="filter-count">{activeFilterCount} filters</span>}</div><div className="filter-actions"><button type="button" className="text-button" onClick={clearFilters}>Clear filters</button><button type="submit" className="btn btn-outline-secondary filter-search"><Search size={14} /> Apply filters</button></div></div>
        <div className="filter-grid primary-filter-grid">
          <label className="filter-field"><span>Search employees</span><input className="form-control" name="name" value={filters.name} onChange={updateFilter} placeholder="Name" /></label>
          <label className="filter-field"><span>Department</span><select className="form-select" name="departmentId" value={filters.departmentId} onChange={updateFilter}><option value="">All departments</option>{departments.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
          <label className="filter-field"><span>Status</span><select className="form-select" name="status" value={filters.status} onChange={updateFilter}><option value="">All statuses</option><option value="ACTIVE">Active</option><option value="ON_LEAVE">On leave</option><option value="RESIGNED">Resigned</option><option value="TERMINATED">Terminated</option></select></label>
          <label className="filter-field"><span>Reporting manager</span><select className="form-select" name="managerId" value={filters.managerId} onChange={updateFilter}><option value="">Any manager</option>{managers.filter((person) => person.employmentStatus === 'ACTIVE').map((person) => <option value={person.id} key={person.id}>{person.name}</option>)}</select></label>
        </div>
        <button className="advanced-toggle" type="button" aria-expanded={showAdvanced} onClick={() => setShowAdvanced((open) => !open)}>{showAdvanced ? 'Hide additional filters' : 'More filters'} <ChevronDown size={15} className={showAdvanced ? 'rotate' : ''} /></button>
        {showAdvanced && <div className="filter-grid advanced-filter-grid"><label className="filter-field"><span>Employee code</span><input className="form-control" name="employeeCode" value={filters.employeeCode} onChange={updateFilter} placeholder="EMP-0001" /></label><label className="filter-field"><span>Designation</span><input className="form-control" name="designation" value={filters.designation} onChange={updateFilter} placeholder="Any designation" /></label><label className="filter-field"><span>Employment type</span><select className="form-select" name="employmentType" value={filters.employmentType} onChange={updateFilter}><option value="">All types</option><option value="FULL_TIME">Full time</option><option value="PART_TIME">Part time</option><option value="CONTRACT">Contract</option><option value="INTERN">Intern</option></select></label><label className="filter-field"><span>Joining from</span><input type="date" className="form-control" name="joiningDateFrom" value={filters.joiningDateFrom} onChange={updateFilter} /></label><label className="filter-field"><span>Joining to</span><input type="date" className="form-control" name="joiningDateTo" value={filters.joiningDateTo} onChange={updateFilter} /></label></div>}
      </form>
      {loading ? <Loading label="Loading employee records" /> : rows.length === 0 ? <EmptyState title={activeFilterCount ? 'No matching employees' : 'No employees yet'} description={activeFilterCount ? 'Change or clear filters to see more records.' : 'Add an employee to start building your directory.'} /> :
        <div className="table-responsive"><table className="table employee-table align-middle"><thead><tr><th><button className="sort-button" onClick={() => sortBy('id')}>ID ↕</button></th><th><button className="sort-button" onClick={() => sortBy('name')}>EMPLOYEE ↕</button></th><th>DEPARTMENT</th><th>DESIGNATION</th><th>REPORTING MANAGER</th><th>STATUS</th><th className="text-end">ACTIONS</th></tr></thead><tbody>
          {rows.map((person) => <tr key={person.id}><td>{person.id}</td><td><div className="employee-cell">{person.profilePhotoUrl ? <img className="employee-avatar" src={person.profilePhotoUrl} alt={`${person.name} profile`} /> : <div className="person-initials">{initials(person.name)}</div>}<div><Link className="employee-name" to={`/employees/${person.id}`}>{person.name}</Link><small>{person.employeeCode || `EMP-${String(person.id).padStart(4, '0')}`} · {person.email}</small></div></div></td>
            <td><span className="department-pill">{person.departmentName || person.department || '—'}</span></td><td>{person.designation || '—'}</td><td>{person.managerName || <span className="muted-copy">Unassigned</span>}</td><td><span className={`status-badge status-${(person.employmentStatus || 'ACTIVE').toLowerCase()}`}>{(person.employmentStatus || 'ACTIVE').replace('_', ' ')}</span></td><td><div className="row-actions"><Link className="icon-button" aria-label={`View ${person.name}`} title="View profile" to={`/employees/${person.id}`}><Eye size={16} /></Link><Link className="icon-button" aria-label={`Edit ${person.name}`} title="Edit" to={`/employees/${person.id}/edit`}><Pencil size={16} /></Link><button className="icon-button danger-hover" aria-label={`Delete ${person.name}`} title="Delete" onClick={() => setDeleting(person)}><Trash2 size={16} /></button></div></td>
          </tr>)}
        </tbody></table></div>}
      <div className="pagination-row"><span>{pageInfo.totalElements ? `Showing ${pageInfo.page * pageInfo.size + 1}–${Math.min((pageInfo.page + 1) * pageInfo.size, pageInfo.totalElements)} of ${pageInfo.totalElements}` : 'No records'}</span><div className="pagination-actions"><label>Rows <select value={pageInfo.size} onChange={(e) => setSearchParams((old) => { const next = new URLSearchParams(old); next.set('size', e.target.value); next.set('page', '0'); return next; })}><option>10</option><option>20</option><option>50</option></select></label><button className="btn btn-light" disabled={pageInfo.page <= 0 || loading} onClick={() => goToPage(pageInfo.page - 1)}>Previous</button><span>Page {pageInfo.totalPages ? pageInfo.page + 1 : 0} of {pageInfo.totalPages}</span><button className="btn btn-light" disabled={pageInfo.page + 1 >= pageInfo.totalPages || loading} onClick={() => goToPage(pageInfo.page + 1)}>Next</button></div></div>
    </section>
    {deleting && <ConfirmDialog title="Delete employee?" message={`This permanently removes ${deleting.name}'s employee record.`} busy={deleteBusy} onCancel={() => setDeleting(null)} onConfirm={remove} />}
  </>;
}
