import api from './axiosConfig';

export const productoService = {
  getAll: () => api.get('/productos'),
  getById: (id) => api.get(`/productos/${id}`),
  create: (data) => api.post('/productos', data),
  update: (id, data) => api.put(`/productos/${id}`, data),
  patch: (id, data) => api.patch(`/productos/${id}`, data),
  deactivate: (id) => api.delete(`/productos/${id}`),
  reactivate: (id) => api.patch(`/productos/${id}`, { estado: true }),
};
