import { useEffect, useState } from 'react';
import { ArrowLeft, ShieldCheck } from 'lucide-react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { authApi } from '../../api/authApi';
import { getApiError } from '../../api/axiosConfig';

export default function VerifyOtpPage() {
  const location = useLocation(); const navigate = useNavigate();
  const email = location.state?.email;
  const [requestId, setRequestId] = useState(location.state?.requestId || '');
  const [otp, setOtp] = useState(''); const [busy, setBusy] = useState(false); const [resending, setResending] = useState(false); const [cooldown, setCooldown] = useState(60); const [error, setError] = useState('');
  useEffect(() => { if (cooldown <= 0) return undefined; const timer = window.setTimeout(() => setCooldown((value) => value - 1), 1000); return () => window.clearTimeout(timer); }, [cooldown]);
  if (!requestId) return <main className="auth-page"><section className="auth-card auth-card-small"><h1>Verification request expired</h1><p>Start password recovery again to receive a new code.</p><Link className="btn btn-primary auth-submit" to="/forgot-password">Request a code</Link></section></main>;
  const submit = async (event) => { event.preventDefault(); setError(''); if (!/^\d{6}$/.test(otp)) { setError('Enter the six-digit code.'); return; } setBusy(true); try { const result = await authApi.verifyOtp(requestId, otp); navigate('/reset-password', { state: { resetToken: result.resetToken } }); } catch (e) { setError(getApiError(e)); } finally { setBusy(false); } };
  const resend = async () => { if (!email || cooldown > 0) return; setError(''); setResending(true); try { const result = await authApi.forgotPassword(email); setRequestId(result.requestId); setOtp(''); setCooldown(60); } catch (e) { setError(getApiError(e)); } finally { setResending(false); } };
  return <main className="auth-page"><section className="auth-card auth-card-small"><Link className="auth-back" to="/forgot-password"><ArrowLeft size={16} /> Change email</Link><div className="auth-step-icon"><ShieldCheck size={22} /></div><div className="auth-heading"><div className="auth-eyebrow">VERIFY YOUR IDENTITY</div><h1>Enter your code</h1><p>If this address matches an account, a six-digit code is being sent to <strong>{email}</strong>. It expires in five minutes.</p></div>{error && <div className="auth-error" role="alert">{error}</div>}<form onSubmit={submit} noValidate><label className="auth-field"><span>Six-digit code</span><input className="otp-input" inputMode="numeric" autoComplete="one-time-code" maxLength={6} value={otp} onChange={(e) => setOtp(e.target.value.replace(/\D/g, '').slice(0, 6))} placeholder="000000" /></label><button className="btn btn-primary auth-submit" disabled={busy}>{busy ? 'Verifying…' : 'Verify code'}</button></form><div className="resend-row"><span>{cooldown > 0 ? `Request another code in ${cooldown}s` : 'Didn’t receive a code?'}</span><button className="text-button" type="button" disabled={cooldown > 0 || resending} onClick={resend}>{resending ? 'Sending…' : 'Resend code'}</button></div></section></main>;
}
