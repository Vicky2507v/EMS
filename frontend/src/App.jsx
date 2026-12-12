import { useEffect, useState } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import MainLayout from './components/layout/MainLayout';
import { ToastViewport } from './components/common/Feedback';
import Dashboard from './pages/Dashboard';
import EmployeeList from './pages/employees/EmployeeList';
import DepartmentList from './pages/departments/DepartmentList';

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
      <Route index element={<Dashboard />} />
      <Route path="employees" element={<EmployeeList />} />
      <Route path="departments" element={<DepartmentList />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Route></Routes>
    <ToastViewport toast={toast} onDismiss={() => setToast(null)} />
  </>;
}

export default function App() { return <BrowserRouter><AppRoutes /></BrowserRouter>; }
