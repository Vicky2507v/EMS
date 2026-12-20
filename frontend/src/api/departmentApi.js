import api from './axiosConfig';

export const departmentApi = {
  list: async (signal) => (await api.get('/api/getAllDepartment', { signal })).data,
  byId: async (id) => (await api.get(`/api/getDepartmentId/${id}`)).data,
  details: async (id) => (await api.get(`/api/departments/${id}`)).data,
  create: async (department) => (await api.post('/api/addDepartment', department)).data,
  update: async (id, department) => (await api.put(`/api/updateDepartment/${id}`, department)).data,
  remove: (id) => api.delete(`/api/deleteDepartment/${id}`),
};
