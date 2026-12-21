import { useEffect, useState } from 'react';
import { BrowserRouter, Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import MainLayout from './components/layout/MainLayout';
import ManagerLayout from './components/layout/ManagerLayout';
import EmployeeLayout from './components/layout/EmployeeLayout';
import { ToastViewport } from './components/common/Feedback';
import Dashboard from './pages/Dashboard';
import EmployeeList from './pages/employees/EmployeeList';
import DepartmentList from './pages/departments/DepartmentList';
import EmployeeProfile from './pages/employees/EmployeeProfile';
import EmployeeRouteForm from './pages/employees/EmployeeRouteForm';
import UserAccountsPage from './pages/admin/UserAccountsPage';
import ManagerDashboardPage from './pages/manager/ManagerDashboardPage';
import ManagerTeamPage from './pages/manager/ManagerTeamPage';
import ManagerMemberPage from './pages/manager/ManagerMemberPage';
import EmployeeDashboardPage from './pages/employee/EmployeeDashboardPage';
import EmployeeSelfProfilePage from './pages/employee/EmployeeSelfProfilePage';
import EmployeeSecurityPage from './pages/employee/EmployeeSecurityPage';
import LoginPage from './pages/auth/LoginPage';
import ForgotPasswordPage from './pages/auth/ForgotPasswordPage';
import VerifyOtpPage from './pages/auth/VerifyOtpPage';
import ResetPasswordPage from './pages/auth/ResetPasswordPage';
import { AuthProvider, useAuth } from './auth/AuthContext';
import ProtectedRoute, { roleHome } from './auth/ProtectedRoute';

export const notifyEvent = new EventTarget();

function RoleRedirect() {
  const { user, loading } = useAuth();
  if (loading) return <div className="auth-loading">Restoring your secure session…</div>;
  return <Navigate to={user ? roleHome(user.role) : '/login'} replace />;
}

function UnauthorizedPage() {
  const { user, logout } = useAuth(); const navigate = useNavigate();
  return <main className="auth-page"><section className="auth-card auth-card-small"><div className="auth-eyebrow">ACCESS RESTRICTED</div><h1>That panel isn’t available to this account</h1><p>Sign in with an account that has the appropriate role, or return to your workspace.</p><div className="unauthorized-actions"><button className="btn btn-primary" onClick={() => navigate(roleHome(user?.role || 'EMPLOYEE'))}>Go to my panel</button><button className="btn btn-light" onClick={async () => { await logout(); navigate('/login', { replace: true }); }}>Sign in with another account</button></div></section></main>;
}

function AppRoutes() {
  const [toast, setToast] = useState(null);
  useEffect(() => {
    const showToast = (event) => { setToast(event.detail); window.setTimeout(() => setToast(null), 3600); };
    notifyEvent.addEventListener('notify', showToast);
    return () => notifyEvent.removeEventListener('notify', showToast);
  }, []);
  return <>
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/forgot-password" element={<ForgotPasswordPage />} />
      <Route path="/verify-otp" element={<VerifyOtpPage />} />
      <Route path="/reset-password" element={<ResetPasswordPage />} />
      <Route path="/unauthorized" element={<UnauthorizedPage />} />
      <Route path="/dashboard" element={<RoleRedirect />} />
      <Route element={<ProtectedRoute roles={['HR_ADMIN']} />}>
        <Route element={<MainLayout />}>
          <Route path="admin/dashboard" element={<Dashboard />} />
          <Route path="admin/employees" element={<EmployeeList />} />
          <Route path="admin/departments" element={<DepartmentList />} />
          <Route path="admin/users" element={<UserAccountsPage />} />
          <Route path="employees" element={<EmployeeList />} />
          <Route path="employees/new" element={<EmployeeRouteForm />} />
          <Route path="employees/:id" element={<EmployeeProfile />} />
          <Route path="employees/:id/edit" element={<EmployeeRouteForm edit />} />
          <Route path="employees/:id/history" element={<EmployeeProfile initialTab="history" />} />
          <Route path="departments" element={<DepartmentList />} />
        </Route>
      </Route>
      <Route element={<ProtectedRoute roles={['MANAGER']} />}>
        <Route element={<ManagerLayout />}>
          <Route path="manager/dashboard" element={<ManagerDashboardPage />} />
          <Route path="manager/team" element={<ManagerTeamPage />} />
          <Route path="manager/team/:id" element={<ManagerMemberPage />} />
          <Route path="manager/settings" element={<EmployeeSecurityPage />} />
        </Route>
      </Route>
      <Route element={<ProtectedRoute roles={['EMPLOYEE']} />}>
        <Route element={<EmployeeLayout />}>
          <Route path="employee/dashboard" element={<EmployeeDashboardPage />} />
          <Route path="employee/profile" element={<EmployeeSelfProfilePage />} />
          <Route path="employee/settings" element={<EmployeeSecurityPage />} />
        </Route>
      </Route>
      <Route path="/" element={<RoleRedirect />} />
      <Route path="*" element={<RoleRedirect />} />
    </Routes>
    <ToastViewport toast={toast} onDismiss={() => setToast(null)} />
  </>;
}

export default function App() { return <BrowserRouter><AuthProvider><AppRoutes /></AuthProvider></BrowserRouter>; }
