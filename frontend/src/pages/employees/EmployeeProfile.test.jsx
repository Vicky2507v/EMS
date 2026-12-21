import { afterEach, describe, expect, it, vi } from 'vitest';
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes, useNavigate } from 'react-router-dom';
import EmployeeProfile from './EmployeeProfile';
import { employeeApi } from '../../api/employeeApi';

vi.mock('../../api/employeeApi', () => ({ employeeApi: {
  profile: vi.fn(), team: vi.fn(), history: vi.fn(), list: vi.fn(), filter: vi.fn(), managersByDepartment: vi.fn(),
  updateStatus: vi.fn(), assignManager: vi.fn(), removeManager: vi.fn(),
  uploadPhoto: vi.fn(), removePhoto: vi.fn(),
} }));

const person = (id, name) => ({ id, name, employeeCode: `EMP-${String(id).padStart(4, '0')}`, email: `${name.toLowerCase()}@example.com`, phone: '555-0101', employmentStatus: 'ACTIVE', employmentType: 'FULL_TIME', departmentName: 'People', designation: 'Manager' });

afterEach(() => cleanup());

describe('EmployeeProfile direct route loading', () => {
  it('fetches and displays profile data from the URL parameter', async () => {
    employeeApi.profile.mockResolvedValue(person(7, 'Ava Patel'));
    employeeApi.team.mockResolvedValue([]);
    employeeApi.history.mockResolvedValue([]);
    employeeApi.list.mockResolvedValue([]);
    employeeApi.filter.mockResolvedValue({ content: [] });
    employeeApi.managersByDepartment.mockResolvedValue([]);

    render(<MemoryRouter initialEntries={['/employees/7']}><Routes><Route path="/employees/:id" element={<EmployeeProfile />} /></Routes></MemoryRouter>);

    expect(await screen.findByRole('heading', { name: 'Ava Patel' })).toBeInTheDocument();
    expect(employeeApi.profile).toHaveBeenCalledWith('7', expect.any(AbortSignal));
    expect(screen.getByText('EMP-0007')).toBeInTheDocument();
  });

  it('reloads the profile when the employee ID in the URL changes', async () => {
    employeeApi.profile.mockImplementation(async (id) => person(Number(id), id === '8' ? 'Mia Chen' : 'Leo Roy'));
    employeeApi.team.mockResolvedValue([]);
    employeeApi.history.mockResolvedValue([]);
    employeeApi.list.mockResolvedValue([]);
    employeeApi.filter.mockResolvedValue({ content: [] });
    employeeApi.managersByDepartment.mockResolvedValue([]);
    function SwitchId() { const navigate = useNavigate(); return <><button onClick={() => navigate('/employees/9')}>Next employee</button><EmployeeProfile /></>; }
    render(<MemoryRouter initialEntries={['/employees/8']}><Routes><Route path="/employees/:id" element={<SwitchId />} /></Routes></MemoryRouter>);
    expect(await screen.findByRole('heading', { name: 'Mia Chen' })).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Next employee' }));
    expect(await screen.findByRole('heading', { name: 'Leo Roy' })).toBeInTheDocument();
    expect(employeeApi.profile).toHaveBeenCalledTimes(2);
  });
});
