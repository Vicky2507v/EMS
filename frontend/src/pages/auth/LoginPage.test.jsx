import { afterEach, describe, expect, it, vi } from 'vitest';
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import LoginPage from './LoginPage';

const { authState } = vi.hoisted(() => ({ authState: { user: null, loading: false, login: vi.fn() } }));
vi.mock('../../auth/AuthContext', () => ({ useAuth: () => authState }));
afterEach(() => { cleanup(); vi.clearAllMocks(); authState.user = null; authState.loading = false; });

describe('LoginPage', () => {
  it('validates email and password before sending a login request', async () => {
    render(<MemoryRouter><LoginPage /></MemoryRouter>);
    fireEvent.click(screen.getByRole('button', { name: 'Sign in' }));
    expect(await screen.findByRole('alert')).toHaveTextContent('Enter a valid work email address.');
    expect(authState.login).not.toHaveBeenCalled();
  });

  it('sends the credentials and redirects by the returned account role', async () => {
    authState.login.mockResolvedValue({ role: 'MANAGER' });
    render(<MemoryRouter initialEntries={['/login']}><Routes><Route path="/login" element={<LoginPage />} /><Route path="/manager/dashboard" element={<h1>Manager panel</h1>} /></Routes></MemoryRouter>);
    fireEvent.change(screen.getByLabelText('Email address'), { target: { value: 'manager@example.com' } });
    fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'Example!Pass9' } });
    fireEvent.click(screen.getByRole('button', { name: 'Sign in' }));
    expect(await screen.findByRole('heading', { name: 'Manager panel' })).toBeInTheDocument();
    expect(authState.login).toHaveBeenCalledWith('manager@example.com', 'Example!Pass9');
  });
});
