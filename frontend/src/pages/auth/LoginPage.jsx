import { useState } from 'react';
import { Eye, EyeOff, LockKeyhole, UsersRound } from 'lucide-react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { getApiError } from '../../api/axiosConfig';
import { useAuth } from '../../auth/AuthContext';
import { roleHome } from '../../auth/ProtectedRoute';

export default function LoginPage() {
  const { user, login, loading } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  if (loading) return <div className="auth-loading">Loading secure sign-in…</div>;
  if (user) return <Navigate to={roleHome(user.role)} replace />;
  const submit = async (event) => {
    event.preventDefault(); setError('');
    if (!email.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) { setError('Enter a valid work email address.'); return; }
    if (!password) { setError('Enter your password.'); return; }
    setBusy(true);
    try { const account = await login(email.trim(), password); const requested = location.state?.from; const rolePrefixes = account.role === 'HR_ADMIN' ? ['/admin/', '/employees', '/departments'] : account.role === 'MANAGER' ? ['/manager/'] : ['/employee/']; const safeRequested = typeof requested === 'string' && requested.startsWith('/') && !requested.startsWith('//') && rolePrefixes.some((prefix) => requested.startsWith(prefix)); navigate(safeRequested ? requested : roleHome(account.role), { replace: true }); }
    catch (e) { setError(getApiError(e)); }
    finally { setBusy(false); }
  };
  return <main className="auth-page"><section className="auth-card">
    <div className="auth-brand"><div className="auth-brand-mark"><UsersRound size={21} /></div><span>Orgnexa</span></div>
    <div className="auth-heading"><div className="auth-eyebrow">PEOPLE OPERATIONS</div><h1>Welcome back</h1><p>Sign in to your secure workspace.</p></div>
    {location.state?.notice && <div className="auth-success" role="status">{location.state.notice}</div>}
    {error && <div className="auth-error" role="alert">{error}</div>}
    <form onSubmit={submit} noValidate>
      <label className="auth-field"><span>Email address</span><input type="email" autoComplete="username" autoFocus value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@company.com" /></label>
      <label className="auth-field"><span>Password</span><div className="password-input"><input type={showPassword ? 'text' : 'password'} autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Enter your password" /><button type="button" aria-label={showPassword ? 'Hide password' : 'Show password'} onClick={() => setShowPassword((shown) => !shown)}>{showPassword ? <EyeOff size={17} /> : <Eye size={17} />}</button></div></label>
      <div className="auth-links"><Link to="/forgot-password">Forgot password?</Link></div>
      <button className="btn btn-primary auth-submit" type="submit" disabled={busy}>{busy ? 'Signing in…' : <><LockKeyhole size={16} /> Sign in</>}</button>
    </form>
    <footer className="auth-footnote">Your account access is protected by Orgnexa security.</footer>
  </section><div className="auth-side-note"><div className="auth-side-orb" /><span>One workspace for better people operations.</span></div></main>;
}
