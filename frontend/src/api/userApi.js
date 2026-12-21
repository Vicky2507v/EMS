import api from './axiosConfig';
export const userApi = {
  list: async (signal) => (await api.get('/api/admin/users', { signal })).data,
  create: async (payload) => (await api.post('/api/admin/users', payload)).data,
  setRole: async (id, payload) => (await api.patch(`/api/admin/users/${id}/role`, payload)).data,
  setEnabled: async (id, enabled) => (await api.patch(`/api/admin/users/${id}/enabled`, { enabled })).data,
};
