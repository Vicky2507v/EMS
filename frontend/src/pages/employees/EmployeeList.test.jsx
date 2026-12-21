import { afterEach, describe, expect, it, vi } from 'vitest';
import { cleanup, render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import EmployeeList from './EmployeeList';
import { employeeApi } from '../../api/employeeApi';
import { departmentApi } from '../../api/departmentApi';

vi.mock('../../api/employeeApi', () => ({ employeeApi: {
  list: vi.fn(), managers: vi.fn(), filter: vi.fn(), remove: vi.fn(), export: vi.fn(), stats: vi.fn(),
} }));
vi.mock('../../api/departmentApi', () => ({ departmentApi: { list: vi.fn() } }));

afterEach(() => cleanup());

describe('EmployeeList URL filters', () => {
  it('loads filtered page state from URL parameters', async () => {
    employeeApi.list.mockResolvedValue([]);
    employeeApi.managers.mockResolvedValue([]);
    employeeApi.stats.mockResolvedValue({ totalEmployees: 11, activeEmployees: 9, onLeaveEmployees: 1, departments: 3 });
    employeeApi.filter.mockResolvedValue({ content: [{
      id: 12, name: 'Nora Singh', employeeCode: 'EMP-0012', email: 'nora@example.com',
      phone: '555-0112', departmentName: 'Design', designation: 'Designer', employmentStatus: 'ACTIVE', salary: 72000,
    }], number: 1, size: 10, totalElements: 11, totalPages: 2 });
    departmentApi.list.mockResolvedValue([{ id: 4, name: 'Design' }]);

    render(<MemoryRouter initialEntries={['/employees?departmentId=4&status=ACTIVE&page=1&size=10']}>
      <Routes><Route path="/employees" element={<EmployeeList />} /></Routes>
    </MemoryRouter>);

    expect(await screen.findByRole('link', { name: 'Nora Singh' })).toBeInTheDocument();
    expect(employeeApi.filter).toHaveBeenCalledWith(expect.objectContaining({ departmentId: '4', status: 'ACTIVE', page: 1, size: 10 }), expect.any(AbortSignal));
    expect(screen.getByText('Page 2 of 2')).toBeInTheDocument();
  });
});
