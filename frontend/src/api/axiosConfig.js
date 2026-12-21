import axios from 'axios';

let accessToken = null;
let refreshing = null;

export const setAccessToken = (value) => { accessToken = value || null; };
export const getAccessToken = () => accessToken;

const api = axios.create({
  // Vite proxies /api to the local Spring Boot server during development.
  // Set VITE_API_BASE_URL for a separately hosted frontend.
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 15000,
  withCredentials: true,
});

api.interceptors.request.use((config) => {
  if (accessToken && !config.skipBearer) config.headers.Authorization = `Bearer ${accessToken}`;
  return config;
});

api.interceptors.response.use((response) => response, async (error) => {
  const original = error.config;
  const publicAuthRoute = ['/api/auth/login', '/api/auth/refresh', '/api/auth/forgot-password', '/api/auth/verify-otp', '/api/auth/reset-password'].some((route) => original?.url?.startsWith(route));
  if (error?.response?.status !== 401 || !original || original._retried || original.skipAuthRefresh || publicAuthRoute) throw error;
  original._retried = true;
  try {
    if (!refreshing) refreshing = api.post('/api/auth/refresh', {}, { skipAuthRefresh: true, skipBearer: true });
    const response = await refreshing;
    setAccessToken(response.data.accessToken);
    return api(original);
  } catch (refreshError) {
    setAccessToken(null);
    if (typeof window !== 'undefined') window.dispatchEvent(new Event('orgnexa-auth-expired'));
    throw refreshError;
  } finally { refreshing = null; }
});

export function getApiError(error) {
  const data = error?.response?.data;
  if (data?.fieldErrors && Object.keys(data.fieldErrors).length) {
    return Object.values(data.fieldErrors).join(' ');
  }
  if (data?.message) return data.message;
  if (error?.response?.status === 404) return 'The requested record could not be found.';
  if (error?.response?.status >= 500) return 'The server had a problem. Please try again.';
  if (error?.response?.status === 409) return data?.message || 'This change conflicts with an existing record.';
  if (error?.response?.status === 413) return 'The selected file is too large.';
  if (error?.code === 'ECONNABORTED') return 'The request timed out. Please try again.';
  if (!error?.response) return 'Could not connect to the backend. Check the API URL and network connection.';
  return 'The request could not be completed. Please check the information and try again.';
}

export default api;
