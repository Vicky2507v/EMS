import api from './axiosConfig';

export const employeeApi = {
  list: async (signal) => (await api.get('/api/findAll', { signal })).data,
  byId: async (id) => (await api.get(`/api/displayById/${id}`)).data,
  profile: async (id, signal) => (await api.get(`/api/employees/${id}/profile`, { signal })).data,
  create: async (employee) => (await api.post('/api/addEmployee', employee)).data,
  update: async (id, employee) => (await api.put(`/api/updateEmployee/${id}`, employee)).data,
  saveProfile: async (id, employee) => (await api.put(`/api/employees/${id}/profile`, employee)).data,
  remove: (id) => api.delete(`/api/deleteEmployee/${id}`),
  updateStatus: async (id, payload) => (await api.patch(`/api/employees/${id}/status`, payload)).data,
  assignManager: async (id, managerId) => (await api.put(`/api/employees/${id}/manager/${managerId}`)).data,
  removeManager: async (id) => (await api.delete(`/api/employees/${id}/manager`)).data,
  team: async (id, signal) => (await api.get(`/api/employees/${id}/team`, { signal })).data,
  history: async (id, signal) => (await api.get(`/api/employees/${id}/history`, { signal })).data,
  uploadPhoto: async (id, file) => { const body = new FormData(); body.append('file', file); return (await api.post(`/api/employees/${id}/photo`, body)).data; },
  removePhoto: (id) => api.delete(`/api/employees/${id}/photo`),
  filter: async (params, signal) => (await api.get('/api/employees/filter', { params, signal })).data,
  export: (params, signal) => api.get('/api/employees/export', { params, signal, responseType: 'blob' }),
  search: async (type, value) => {
    const path = {
      department: 'department', name: 'name', email: 'email', phone: 'phone',
      salary: 'salary', age: 'age', designation: 'designation', gender: 'gender',
    }[type];
    const { data } = await api.get(`/api/employee/${path}/${encodeURIComponent(value)}`);
    return Array.isArray(data) ? data : [data];
  },
  byDepartmentId: async (id) => (await api.get(`/api/departments/${id}/employees`)).data,
  managersByDepartment: async (id, signal) => (await api.get(`/api/managers/department/${id}`, { signal })).data,
  managers: async (signal) => (await api.get('/api/managers', { signal })).data,
  stats: async (signal) => (await api.get('/api/employees/stats', { signal })).data,
  myProfile: async (signal) => (await api.get('/api/me/profile', { signal })).data,
  updateMyProfile: async (payload) => (await api.put('/api/me/profile', payload)).data,
  myHistory: async (signal) => (await api.get('/api/me/history', { signal })).data,
  managerDashboard: async (signal) => (await api.get('/api/manager/dashboard', { signal })).data,
  managerTeam: async (signal) => (await api.get('/api/manager/team', { signal })).data,
  managerTeamFilter: async (params, signal) => (await api.get('/api/manager/team/filter', { params, signal })).data,
  managerMember: async (id, signal) => (await api.get(`/api/manager/team/${id}`, { signal })).data,
};
