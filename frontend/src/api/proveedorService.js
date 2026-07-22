import api from './axiosConfig';

export const proveedorService = {
  getAll: () => api.get('/proveedores'),
  getById: (id) => api.get(`/proveedores/${id}`),
  create: (data) => api.post('/proveedores', data),
  update: (id, data) => api.put(`/proveedores/${id}`, data),
  patch: (id, data) => api.patch(`/proveedores/${id}`, data),
  delete: (id) => api.delete(`/proveedores/${id}`),
  deactivate: (id) => api.patch(`/proveedores/${id}/deactivate`),
  reactivate: (id) => api.patch(`/proveedores/${id}/reactivate`),
};
