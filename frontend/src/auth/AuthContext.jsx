import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { authApi } from '../api/authApi';
import { setAccessToken } from '../api/axiosConfig';

const AuthContext = createContext(null);
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  useEffect(() => {
    let alive = true;
    const expired = () => { if (alive) { setUser(null); setAccessToken(null); } };
    window.addEventListener('orgnexa-auth-expired', expired);
    authApi.restore().then((account) => { if (alive) setUser(account); }).catch(() => { if (alive) setUser(null); })
      .finally(() => { if (alive) setLoading(false); });
    return () => { alive = false; window.removeEventListener('orgnexa-auth-expired', expired); };
  }, []);
  const value = useMemo(() => ({
    user, loading,
    login: async (email, password) => { const account = await authApi.login({ email, password }); setUser(account); return account; },
    logout: async () => { try { await authApi.logout(); } catch { /* Local session state must clear even when the server is unreachable. */ } finally { setUser(null); setAccessToken(null); } },
    setUser,
  }), [user, loading]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error('useAuth must be used inside AuthProvider.');
  return value;
}
