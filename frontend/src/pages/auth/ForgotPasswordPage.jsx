import { useState } from 'react';
import { ArrowLeft, MailCheck } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../../api/authApi';
import { getApiError } from '../../api/axiosConfig';

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState(''); const [busy, setBusy] = useState(false); const [error, setError] = useState('');
  const navigate = useNavigate();
  const submit = async (event) => {
    event.preventDefault(); setError('');
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) { setError('Enter a valid email address.'); return; }
    setBusy(true);
    try { const result = await authApi.forgotPassword(email.trim()); navigate('/verify-otp', { state: { requestId: result.requestId, email: email.trim() } }); }
    catch (e) { setError(getApiError(e)); }
    finally { setBusy(false); }
  };
  return <main className="auth-page"><section className="auth-card auth-card-small"><Link className="auth-back" to="/login"><ArrowLeft size={16} /> Back to sign in</Link><div className="auth-step-icon"><MailCheck size={22} /></div><div className="auth-heading"><div className="auth-eyebrow">ACCOUNT RECOVERY</div><h1>Forgot password?</h1><p>Enter your work email and we’ll guide you through a secure reset.</p></div>{error && <div className="auth-error" role="alert">{error}</div>}<form onSubmit={submit} noValidate><label className="auth-field"><span>Email address</span><input type="email" autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@company.com" /></label><button className="btn btn-primary auth-submit" disabled={busy}>{busy ? 'Submitting…' : 'Continue'}</button></form></section></main>;
}
