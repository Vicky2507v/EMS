import { useEffect, useMemo, useState } from 'react';
import { ArrowRight, Building2, IndianRupee, Users } from 'lucide-react';
import { Link } from 'react-router-dom';
import { employeeApi } from '../api/employeeApi';
import { departmentApi } from '../api/departmentApi';
import { getApiError } from '../api/axiosConfig';
import { EmptyState, InlineError, Loading } from '../components/common/Feedback';

const money = (value) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(value || 0));

export default function Dashboard() {
  const [employees, setEmployees] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [distribution, setDistribution] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const load = async () => {
    setLoading(true); setError('');
    try {
      const [employeeRows, departmentRows] = await Promise.all([employeeApi.list(), departmentApi.list()]);
      const safeEmployees = Array.isArray(employeeRows) ? employeeRows : [];
      const safeDepartments = Array.isArray(departmentRows) ? departmentRows : [];
      setEmployees(safeEmployees); setDepartments(safeDepartments);
      const detailResults = await Promise.allSettled(safeDepartments.map((d) => departmentApi.details(d.id)));
      const counts = new Map(detailResults.map((result, index) => [
        String(safeDepartments[index].id), result.status === 'fulfilled' ? (result.value?.employees?.length || 0) : 0,
      ]));
      const fromEmployees = new Map();
      safeEmployees.forEach((employee) => {
        const key = String(employee.departmentId ?? employee.departmentName ?? employee.department ?? 'Unassigned');
        fromEmployees.set(key, (fromEmployees.get(key) || 0) + 1);
      });
      setDistribution(safeDepartments.map((d) => ({
        id: d.id, name: d.name, count: counts.get(String(d.id)) || fromEmployees.get(String(d.id)) || 0,
      })).sort((a, b) => b.count - a.count));
    } catch (e) { setError(getApiError(e)); }
    finally { setLoading(false); }
  };
  useEffect(() => { load(); }, []);
  const recent = useMemo(() => [...employees].sort((a, b) => Number(b.id) - Number(a.id)).slice(0, 5), [employees]);
  const maxCount = Math.max(1, ...distribution.map((d) => d.count));
  const averageSalary = employees.length ? employees.reduce((sum, e) => sum + Number(e.salary || 0), 0) / employees.length : 0;

  return <>
    <div className="page-heading"><div><div className="eyebrow">PEOPLE OPERATIONS</div><h1>Overview</h1><p>A clear view of your workforce and organization.</p></div>
      <Link className="btn btn-primary" to="/employees">Manage employees <ArrowRight size={16} /></Link></div>
    {loading ? <Loading label="Loading your workspace" /> : error ? <InlineError message={error} onRetry={load} /> : <>
      <section className="stats-grid">
        <article className="stat-card"><div className="stat-label">Total employees</div><div className="stat-value">{employees.length.toLocaleString()}</div><div className="stat-foot">Across your organization</div><div className="stat-icon navy"><Users size={19} /></div></article>
        <article className="stat-card"><div className="stat-label">Departments</div><div className="stat-value">{departments.length.toLocaleString()}</div><div className="stat-foot">Active teams</div><div className="stat-icon blue"><Building2 size={19} /></div></article>
        <article className="stat-card"><div className="stat-label">Average salary</div><div className="stat-value stat-money">{money(averageSalary)}</div><div className="stat-foot">Based on employee records</div><div className="stat-icon green"><IndianRupee size={19} /></div></article>
      </section>
      <section className="dashboard-grid">
        <article className="surface-card distribution-card"><div className="section-heading"><div><h2>Employees by department</h2><p>Workforce distribution across teams</p></div><Link to="/departments" className="link-quiet">View departments <ArrowRight size={14} /></Link></div>
          {distribution.length ? <div className="distribution-list">{distribution.slice(0, 7).map((item, index) => <div className="distribution-row" key={item.id}>
            <div className="distribution-meta"><span>{item.name}</span><strong>{item.count}</strong></div><div className="bar-track"><div className={`bar-fill bar-${index % 4}`} style={{ width: `${Math.max(item.count ? 5 : 0, item.count / maxCount * 100)}%` }} /></div>
          </div>)}</div> : <EmptyState title="No departments yet" description="Add departments to see how your workforce is organized." />}
        </article>
        <article className="surface-card recent-card"><div className="section-heading"><div><h2>Recently added</h2><p>Latest employee records</p></div><Link to="/employees" className="link-quiet">View all <ArrowRight size={14} /></Link></div>
          {recent.length ? <div className="recent-list">{recent.map((person) => <div className="recent-person" key={person.id}>
            <div className="person-initials">{person.name?.split(' ').map((n) => n[0]).slice(0, 2).join('').toUpperCase() || '—'}</div>
            <div className="recent-person-info"><strong>{person.name}</strong><span>{person.designation || 'Employee'} · {person.departmentName || person.department || 'No department'}</span></div>
            <span className="person-id">#{person.id}</span>
          </div>)}</div> : <EmptyState title="No employees yet" description="Your latest employee records will appear here." />}
        </article>
      </section>
      <div className="dashboard-note"><span className="note-dot" /> Data is synced from your employee management system.</div>
    </>}
  </>;
}
