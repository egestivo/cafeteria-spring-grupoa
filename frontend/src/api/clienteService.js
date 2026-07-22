import api from './axiosConfig';

export const clienteService = {
  getAll: (page = 0, size = 10) => api.get('/clientes', { params: { page, size } }),
  search: (nombre, page = 0, size = 10) => api.get('/clientes', { params: { nombre, page, size } }),
  getById: (id) => api.get(`/clientes/${id}`),
  getStats: () => api.get('/clientes/stats'),
  create: (data) => api.post('/clientes', data),
  update: (id, data) => api.put(`/clientes/${id}`, data),
  delete: (id) => api.delete(`/clientes/${id}`),
  deactivate: (id) => api.patch(`/clientes/${id}/deactivate`),
  reactivate: (id) => api.patch(`/clientes/${id}/reactivate`),
};
