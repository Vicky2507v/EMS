import api, { setAccessToken } from './axiosConfig';

let restoringSession = null;

export const authApi = {
  login: async (credentials) => {
    const { data } = await api.post('/api/auth/login', credentials, { skipBearer: true, skipAuthRefresh: true });
    setAccessToken(data.accessToken);
    return data.user;
  },
  restore: () => {
    if (!restoringSession) restoringSession = api.post('/api/auth/refresh', {}, { skipBearer: true, skipAuthRefresh: true })
      .then(({ data }) => { setAccessToken(data.accessToken); return data.user; }).finally(() => { restoringSession = null; });
    return restoringSession;
  },
  logout: async () => {
    try { await api.post('/api/auth/logout', {}, { skipAuthRefresh: true }); }
    finally { setAccessToken(null); }
  },
  changePassword: (payload) => api.post('/api/auth/change-password', payload),
  forgotPassword: async (email) => (await api.post('/api/auth/forgot-password', { email }, { skipBearer: true, skipAuthRefresh: true })).data,
  verifyOtp: async (requestId, otp) => (await api.post('/api/auth/verify-otp', { requestId, otp }, { skipBearer: true, skipAuthRefresh: true })).data,
  resetPassword: (resetToken, newPassword, confirmPassword) => api.post('/api/auth/reset-password', { resetToken, newPassword, confirmPassword }, { skipBearer: true, skipAuthRefresh: true }),
};
