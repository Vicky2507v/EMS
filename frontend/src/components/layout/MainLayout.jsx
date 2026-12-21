import { useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { Building2, LayoutDashboard, LogOut, Menu, Users, UserCog, X } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../auth/AuthContext';

const items = [
  { to: '/dashboard', label: 'Overview', icon: LayoutDashboard, end: true },
  { to: '/employees', label: 'Employees', icon: Users },
  { to: '/departments', label: 'Departments', icon: Building2 },
  { to: '/admin/users', label: 'User accounts', icon: UserCog },
];

export default function MainLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const location = useLocation();
  const title = location.pathname.startsWith('/employees') ? 'Employees'
    : location.pathname.startsWith('/departments') ? 'Departments'
      : location.pathname.includes('/users') ? 'User accounts' : 'Overview';

  return <div className="app-shell">
    {open && <button className="sidebar-scrim" aria-label="Close navigation" onClick={() => setOpen(false)} />}
    <aside className={`sidebar ${open ? 'sidebar-open' : ''}`}>
      <div className="brand-row">
        <div className="brand-mark"><Users size={19} strokeWidth={2.3} /></div>
        <span className="brand-name">Orgnexa</span>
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
        <div className="topbar-profile"><div className="avatar">{user?.email?.[0]?.toUpperCase() || 'H'}</div><div className="profile-copy"><strong>{user?.employeeName || user?.email}</strong><span>HR Administrator</span></div><button className="icon-button" aria-label="Sign out" title="Sign out" onClick={async () => { await logout(); navigate('/login', { replace: true }); }}><LogOut size={17} /></button></div>
      </header>
      <div className="page-content"><Outlet /></div>
      <footer className="app-footer">Orgnexa <span>·</span> Employee management</footer>
    </main>
  </div>;
}
