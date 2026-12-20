import { useEffect, useState } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import MainLayout from './components/layout/MainLayout';
import { ToastViewport } from './components/common/Feedback';
import Dashboard from './pages/Dashboard';
import EmployeeList from './pages/employees/EmployeeList';
import DepartmentList from './pages/departments/DepartmentList';
import EmployeeProfile from './pages/employees/EmployeeProfile';
import EmployeeRouteForm from './pages/employees/EmployeeRouteForm';

export const notifyEvent = new EventTarget();

function AppRoutes() {
  const [toast, setToast] = useState(null);
  useEffect(() => {
    const showToast = (event) => {
      setToast(event.detail);
      window.setTimeout(() => setToast(null), 3600);
    };
    notifyEvent.addEventListener('notify', showToast);
    return () => notifyEvent.removeEventListener('notify', showToast);
  }, []);
  return <>
    <Routes><Route element={<MainLayout />}>
      <Route index element={<Navigate to="/dashboard" replace />} />
      <Route path="dashboard" element={<Dashboard />} />
      <Route path="employees" element={<EmployeeList />} />
      <Route path="employees/new" element={<EmployeeRouteForm />} />
      <Route path="employees/:id" element={<EmployeeProfile />} />
      <Route path="employees/:id/edit" element={<EmployeeRouteForm edit />} />
      <Route path="employees/:id/history" element={<EmployeeProfile initialTab="history" />} />
      <Route path="departments" element={<DepartmentList />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Route></Routes>
    <ToastViewport toast={toast} onDismiss={() => setToast(null)} />
  </>;
}

export default function App() { return <BrowserRouter><AppRoutes /></BrowserRouter>; }
