import api from './axiosConfig';

export const employeeApi = {
  list: async () => (await api.get('/api/findAll')).data,
  byId: async (id) => (await api.get(`/api/displayById/${id}`)).data,
  create: async (employee) => (await api.post('/api/addEmployee', employee)).data,
  update: async (id, employee) => (await api.put(`/api/updateEmployee/${id}`, employee)).data,
  remove: (id) => api.delete(`/api/deleteEmployee/${id}`),
  search: async (type, value) => {
    const path = {
      department: 'department', name: 'name', email: 'email', phone: 'phone',
      salary: 'salary', age: 'age', designation: 'designation', gender: 'gender',
    }[type];
    const { data } = await api.get(`/api/employee/${path}/${encodeURIComponent(value)}`);
    return Array.isArray(data) ? data : [data];
  },
  byDepartmentId: async (id) => (await api.get(`/api/departments/${id}/employees`)).data,
};
