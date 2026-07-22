import api from './axiosConfig';

export const pedidoService = {
  getAll: () => api.get('/pedidos'),
  getById: (id) => api.get(`/pedidos/${id}`),
  getByClienteId: (clienteId) => api.get(`/pedidos/cliente/${clienteId}`),
  getByEmpleadoId: (empleadoId) => api.get(`/pedidos/empleado/${empleadoId}`),
  getByEstado: (estado) => api.get(`/pedidos/estado/${estado}`),
  create: (data) => api.post('/pedidos', data),
  // El backend usa @RequestParam para el estado, viaja como query param (?estado=true)
  updateEstado: (id, estado) => api.patch(`/pedidos/${id}/estado`, null, { params: { estado } }),
  delete: (id) => api.delete(`/pedidos/${id}`),
  getDetalles: (pedidoId) => api.get(`/pedidos/${pedidoId}/detalles`),
  addDetalle: (pedidoId, data) => api.post(`/pedidos/${pedidoId}/detalles`, data),
  deleteDetalle: (detalleId) => api.delete(`/pedidos/detalles/${detalleId}`),
};