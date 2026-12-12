import { useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { Building2, LayoutDashboard, Menu, Users, X } from 'lucide-react';

const items = [
  { to: '/', label: 'Overview', icon: LayoutDashboard, end: true },
  { to: '/employees', label: 'Employees', icon: Users },
  { to: '/departments', label: 'Departments', icon: Building2 },
];

export default function MainLayout() {
  const [open, setOpen] = useState(false);
  const location = useLocation();
  const title = location.pathname.startsWith('/employees') ? 'Employees'
    : location.pathname.startsWith('/departments') ? 'Departments' : 'Overview';

  return <div className="app-shell">
    {open && <button className="sidebar-scrim" aria-label="Close navigation" onClick={() => setOpen(false)} />}
    <aside className={`sidebar ${open ? 'sidebar-open' : ''}`}>
      <div className="brand-row">
        <div className="brand-mark"><Users size={19} strokeWidth={2.3} /></div>
        <span className="brand-name">People<span>OS</span></span>
        <button className="icon-button sidebar-close" onClick={() => setOpen(false)} aria-label="Close menu"><X size={18} /></button>
      </div>
      <div className="workspace-label">WORKSPACE</div>
      <nav className="side-nav" aria-label="Main navigation">
        {items.map(({ to, label, icon: Icon, end }) => <NavLink key={to} to={to} end={end}
          className={({ isActive }) => `side-link${isActive ? ' active' : ''}`} onClick={() => setOpen(false)}>
          <Icon size={18} strokeWidth={1.9} /><span>{label}</span>
        </NavLink>)}
      </nav>
      <div className="sidebar-footer">
        <div className="footer-badge">HR</div>
        <div><strong>People operations</strong><small>Management workspace</small></div>
      </div>
    </aside>
    <main className="main-column">
      <header className="topbar">
        <button className="icon-button menu-toggle" onClick={() => setOpen(true)} aria-label="Open menu"><Menu size={21} /></button>
        <div className="topbar-crumb"><span>Workspace</span><span className="crumb-divider">/</span><strong>{title}</strong></div>
        <div className="topbar-profile"><div className="avatar">HR</div><div className="profile-copy"><strong>Administrator</strong><span>HR team</span></div></div>
      </header>
      <div className="page-content"><Outlet /></div>
      <footer className="app-footer">PeopleOS <span>·</span> Employee management</footer>
    </main>
  </div>;
}
