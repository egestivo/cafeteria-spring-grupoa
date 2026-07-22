import api from './axiosConfig';

export const empleadoService = {
  getAll: () => api.get('/empleados'),
  getById: (id) => api.get(`/empleados/${id}`),
  getByRol: (rol) => api.get(`/empleados/rol/${rol}`),
  create: (data) => api.post('/empleados', data),
  update: (id, data) => api.put(`/empleados/${id}`, data),
  delete: (id) => api.delete(`/empleados/${id}`),
  deactivate: (id) => api.patch(`/empleados/${id}/deactivate`),
  reactivate: (id) => api.patch(`/empleados/${id}/reactivate`),
};
