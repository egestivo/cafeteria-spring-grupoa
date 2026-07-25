import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { pedidoService } from '../api/pedidoService';
import { clienteService } from '../api/clienteService';
import { empleadoService } from '../api/empleadoService';
import { productoService } from '../api/productoService';
import './Pedidos.css';

function Pedidos() {
  const navigate = useNavigate();
  const [user, setUser] = useState(JSON.parse(localStorage.getItem('user')) || {});
  const [pedidos, setPedidos] = useState([]);
  const [clientes, setClientes] = useState([]);
  const [empleados, setEmpleados] = useState([]);
  const [productos, setProductos] = useState([]);
  const [loading, setLoading] = useState(true);

  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showDetalleModal, setShowDetalleModal] = useState(false);
  const [selectedPedido, setSelectedPedido] = useState(null);
  const [detalles, setDetalles] = useState([]);

  const [pedidoForm, setPedidoForm] = useState({ clienteId: '', empleadoId: '', metodoPago: '' });
  const [detalleForm, setDetalleForm] = useState({ productoId: '', cantidad: '', precioUnitario: '' });
  const [carrito, setCarrito] = useState([]);
  const [error, setError] = useState('');
  const [confirmModal, setConfirmModal] = useState({ show: false, title: '', message: '', type: 'warning', onConfirm: null });

  const getAuthHeaders = () => {
    const token = localStorage.getItem('token');
    return {
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    };
  };

  const loadData = async () => {
    try {
      setLoading(true);
      const headers = getAuthHeaders();

      // Ajuste: si tus servicios usan axios, pásales el objeto de headers
      const [pedidosRes, clientesRes, empleadosRes, productosRes] = await Promise.all([
        pedidoService.getAll(headers),
        clienteService.getAll(0, 100, headers),
        empleadoService.getAll(headers),
        productoService.getAll(headers)
      ]);

      setPedidos(pedidosRes.data || []);
      setClientes(clientesRes.data.content || clientesRes.data || []);
      setEmpleados(empleadosRes.data || []);
      setProductos(productosRes.data || []);

      // BÚSQUEDA SEGURA CON OPTIONAL CHAINING
      const currentEmpleado = empleadosRes.data?.find(e => e?.username === user?.username);
      if (currentEmpleado) {
        setPedidoForm(prev => ({ ...prev, empleadoId: currentEmpleado.id.toString() }));
      }
    } catch (error) {
      console.error('Error loading data:', error);
      if (error.response?.status === 403) {
        showNotification('Error', 'Sesión expirada. Por favor, inicia sesión de nuevo.', 'error');
        navigate('/login');
      } else {
        showNotification('Error', 'No se pudieron cargar los datos maestros.', 'error');
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    // 1. Carga tradicional inicial (GET bloqueante para poblar la tabla al abrir la página)
    loadData();

    // 2. Apertura de conexión persistente para SSE (Server-Sent Events)
    const eventSource = new EventSource('http://localhost:8080/api/pedidos/stream');

    eventSource.onopen = () => {
      console.log('Conexión reactiva establecida con éxito.');
    };

    // 3. Intercepción de eventos asíncronos emitidos por el Sinks.Many
    eventSource.onmessage = (event) => {
      try {
        const nuevoPedido = JSON.parse(event.data);
        console.log('Nuevo pedido detectado en el stream:', nuevoPedido);

        setPedidos((prevPedidos) => {
          // Prevenir inserciones duplicadas (ej. si el POST actual ya actualizó la lista local)
          if (prevPedidos.some(p => p.id === nuevoPedido.id)) {
            return prevPedidos;
          }
          // Inyectar el nuevo pedido al inicio de la tabla (inmutabilidad)
          return [nuevoPedido, ...prevPedidos];
        });
      } catch (error) {
        console.error('Error al decodificar el payload del evento SSE:', error);
      }
    };

    eventSource.onerror = (error) => {
      console.error('Pérdida de conexión con el stream reactivo. Reintentando...', error);
    };

    // 4. Cierre de conexión para prevenir memory leaks al desmontar el componente
    return () => {
      eventSource.close();
    };
  }, []);

  const showNotification = (title, message, type = 'success') => {
    setConfirmModal({ show: true, title, message, type, onConfirm: null });
  };

  const getClienteName = (id) => clientes.find(c => c.id === id)?.nombre || `#${id}`;
  const getEmpleadoName = (id) => empleados.find(e => e.id === id)?.nombre || `#${id}`;
  const getProductoName = (id) => productos.find(p => p.id === id)?.nombre || `#${id}`;

  const handleCreatePedido = async (e) => {
    e.preventDefault();
    if (carrito.length === 0) {
      setError('Debes agregar al menos un producto al pedido.');
      return;
    }
    setError('');

    try {
      // Se aplica tipado estricto (base 10 y float) para evitar HTTP 400 del DTO de Java
      const payload = {
        clienteId: parseInt(pedidoForm.clienteId, 10),
        empleadoId: parseInt(pedidoForm.empleadoId, 10),
        metodoPago: pedidoForm.metodoPago,
        detalles: carrito.map(item => ({
          productoId: parseInt(item.productoId, 10),
          cantidad: parseInt(item.cantidad, 10),
          precioUnitario: parseFloat(item.precioUnitario)
        }))
      };

      await pedidoService.create(payload);
      setShowCreateModal(false);
      setPedidoForm(prev => ({ ...prev, clienteId: '', metodoPago: '' })); // Mantiene empleadoId
      setCarrito([]);
      loadData(user);
      showNotification('Éxito', 'Pedido creado correctamente', 'success');
    } catch (err) {
      setError(err.response?.data?.message || 'Error al crear pedido en el servidor.');
    }
  };

  const addToCarrito = () => {
    if (!detalleForm.productoId || !detalleForm.cantidad) {
      setError('Selecciona un producto y una cantidad válida.');
      return;
    }

    const prodId = parseInt(detalleForm.productoId, 10);
    const prod = productos.find(p => p.id === prodId);
    const cantidadNueva = parseInt(detalleForm.cantidad, 10);
    const precioUnitario = parseFloat(detalleForm.precioUnitario);

    if (cantidadNueva <= 0) {
      setError('La cantidad debe ser mayor a 0.');
      return;
    }

    const itemExistente = carrito.find(item => item.productoId === prodId);
    
    // Asegurarse de que las cantidades sean números
    const cantidadActual = itemExistente ? parseInt(itemExistente.cantidad, 10) : 0;
    const nuevaCantidad = cantidadActual + cantidadNueva;
    const nuevoSubtotal = nuevaCantidad * precioUnitario;

    if (prod && prod.stock < nuevaCantidad) {
      setError(`Stock insuficiente para ${prod.nombre}. Disponible: ${prod.stock}.`);
      return;
    }

    if (itemExistente) {
      setCarrito(carrito.map(item =>
          item.productoId === prodId
              ? { ...item, cantidad: nuevaCantidad, subtotal: nuevoSubtotal }
              : item
      ));
    } else {
      setCarrito([...carrito, {
        productoId: prodId,
        nombre: prod.nombre,
        cantidad: cantidadNueva,
        precioUnitario: precioUnitario,
        subtotal: cantidadNueva * precioUnitario
      }]);
    }

    setDetalleForm({ ...detalleForm, cantidad: '' });
    setError('');
  };

  const removeFromCarrito = (index) => {
    setCarrito(carrito.filter((_, i) => i !== index));
  };

  const openDetalles = async (pedido) => {
    setSelectedPedido(pedido);
    try {
      const response = await pedidoService.getDetalles(pedido.id);
      setDetalles(response.data);
    } catch (err) {
      setDetalles([]);
    }
    setShowDetalleModal(true);
  };

  const handleProductoSelect = (productoId) => {
    const prod = productos.find(p => p.id === parseInt(productoId, 10));
    setDetalleForm({
      ...detalleForm,
      productoId,
      precioUnitario: prod?.precio ? prod.precio.toString() : ''
    });
  };

  const handleToggleEstado = (pedido) => {
    const action = pedido.estado ? 'cancelar' : 'reactivar';
    setConfirmModal({
      show: true,
      title: 'Confirmar Acción',
      message: `¿Estás seguro de que deseas ${action} el pedido #${pedido.id}?`,
      type: 'warning',
      onConfirm: async () => {
        try {
          // El booleano se invierte y se envía correctamente a api.patch
          await pedidoService.updateEstado(pedido.id, !pedido.estado);
          setConfirmModal({ show: false });
          loadData(user);
          showNotification('Éxito', `Pedido ${action === 'cancelar' ? 'cancelado' : 'reactivado'} correctamente.`, 'success');
        } catch (err) {
          showNotification('Error', `No se pudo ${action} el pedido.`, 'error');
        }
      }
    });
  };

  const handleLogout = () => {
    setConfirmModal({
      show: true,
      title: 'Cerrar Sesión',
      message: '¿Estás seguro de que deseas salir del sistema?',
      type: 'warning',
      onConfirm: () => {
        localStorage.clear();
        navigate('/login');
      }
    });
  };

  return (
      <div className="page-container">
        <nav className="navbar">
          <div className="navbar-brand"><h1>Spring Cafeteria</h1></div>
          <div className="navbar-user">
            <button onClick={handleLogout} className="logout-button">Cerrar Sesión</button>
          </div>
        </nav>

        <div className="page-content">
          <aside className="sidebar">
            <ul className="sidebar-menu">
              <li><button onClick={() => navigate('/dashboard')} className="menu-item">Dashboard</button></li>
              <li><button onClick={() => navigate('/pedidos')} className="menu-item active">Pedidos</button></li>
              <li><button onClick={() => navigate('/clientes')} className="menu-item">Clientes</button></li>
              {user.rol === 'ADMIN' && (
                  <>
                    <li><button onClick={() => navigate('/empleados')} className="menu-item">Empleados</button></li>
                    <li><button onClick={() => navigate('/productos')} className="menu-item">Productos</button></li>
                    <li><button onClick={() => navigate('/proveedores')} className="menu-item">Proveedores</button></li>
                  </>
              )}
            </ul>
          </aside>

          <main className="main-content">
            <div className="page-header">
              <h2>Gestión de Pedidos</h2>
              <button className="primary-button" onClick={() => { setError(''); setShowCreateModal(true); }}>Nuevo Pedido</button>
            </div>

            {loading ? (
                <div className="loading">Cargando datos...</div>
            ) : (
                <div className="table-container">
                  <table className="data-table">
                    <thead>
                    <tr>
                      <th>#</th>
                      <th>Cliente</th>
                      <th>Atendido por</th>
                      <th>Fecha</th>
                      <th>Total</th>
                      <th>Método Pago</th>
                      <th>Estado</th>
                      <th>Acciones</th>
                    </tr>
                    </thead>
                    <tbody>
                    {pedidos.length === 0 ? (
                        <tr><td colSpan="8" className="no-data">No hay pedidos registrados</td></tr>
                    ) : (
                        pedidos.map((pedido) => (
                            <tr key={pedido.id}>
                              <td>{pedido.id}</td>
                              <td><strong>{getClienteName(pedido.clienteId)}</strong></td>
                              <td>{getEmpleadoName(pedido.empleadoId)}</td>
                              <td>{pedido.fecha ? new Date(pedido.fecha).toLocaleString() : '-'}</td>
                              <td><strong>${pedido.total?.toFixed(2) || '0.00'}</strong></td>
                              <td><span className="badge">{pedido.metodoPago || '-'}</span></td>
                              <td>
                          <span className={`status ${pedido.estado ? 'active' : 'inactive'}`}>
                            {pedido.estado ? 'Activo' : 'Cancelado'}
                          </span>
                              </td>
                              <td>
                                <button className="action-button" onClick={() => openDetalles(pedido)}>Detalles</button>
                                <button className="action-button" onClick={() => handleToggleEstado(pedido)}>
                                  {pedido.estado ? 'Cancelar' : 'Reactivar'}
                                </button>
                              </td>
                            </tr>
                        ))
                    )}
                    </tbody>
                  </table>
                </div>
            )}
          </main>
        </div>

        {showCreateModal && (
            <div className="modal-overlay" onClick={() => { setShowCreateModal(false); setCarrito([]); }}>
              <div className="modal modal-large" onClick={(e) => e.stopPropagation()}>
                <div className="modal-header">
                  <h3>Nuevo Pedido</h3>
                  <button className="modal-close" onClick={() => setShowCreateModal(false)}><i className="bi bi-x-lg"></i></button>
                </div>
                <form onSubmit={handleCreatePedido} className="modal-form">
                  {error && <div className="error-message">{error}</div>}
                  <div className="form-group">
                    <label>Cliente</label>
                    <select value={pedidoForm.clienteId} onChange={(e) => setPedidoForm({...pedidoForm, clienteId: e.target.value})} required>
                      <option value="">Seleccionar cliente...</option>
                      {clientes.filter(c => c.estado).map((c) => (
                          <option key={c.id} value={c.id}>{c.nombre}</option>
                      ))}
                    </select>
                  </div>
                  <div className="form-group">
                    <label>Empleado que atiende</label>
                    <select value={pedidoForm.empleadoId} onChange={(e) => setPedidoForm({...pedidoForm, empleadoId: e.target.value})} required>
                      <option value="">Seleccionar empleado...</option>
                      {empleados.filter(e => e.estado).map((e) => (
                          <option key={e.id} value={e.id}>{e.nombre}</option>
                      ))}
                    </select>
                  </div>
                  <div className="form-group">
                    <label>Método de Pago</label>
                    <select value={pedidoForm.metodoPago} onChange={(e) => setPedidoForm({...pedidoForm, metodoPago: e.target.value})} required>
                      <option value="">Seleccionar...</option>
                      <option value="EFECTIVO">Efectivo</option>
                      <option value="TARJETA">Tarjeta</option>
                      <option value="TRANSFERENCIA">Transferencia</option>
                    </select>
                  </div>

                  <div className="carrito-section">
                    <div style={{display: 'flex', justifyContent: 'space-between', alignItems: 'center'}}>
                      <h4>Productos en el Pedido</h4>
                      {carrito.length > 0 && (
                          <button type="button" className="action-button delete" onClick={() => setCarrito([])}>
                            <i className="bi bi-trash"></i> Limpiar Carrito
                          </button>
                      )}
                    </div>
                    <div className="form-row">
                      <div className="form-group">
                        <label>Producto</label>
                        <select value={detalleForm.productoId} onChange={(e) => handleProductoSelect(e.target.value)}>
                          <option value="">Seleccionar...</option>
                          {productos.filter(p => p.estado).map((p) => (
                              <option key={p.id} value={p.id}>{p.nombre} — ${p.precio?.toFixed(2)}</option>
                          ))}
                        </select>
                      </div>
                      <div className="form-group" style={{width: '100px'}}>
                        <label>Cant.</label>
                        <input type="number" min="1" value={detalleForm.cantidad} onChange={(e) => setDetalleForm({...detalleForm, cantidad: e.target.value})} />
                      </div>
                      <button type="button" className="primary-button" style={{marginTop: '25px'}} onClick={addToCarrito}>
                        Agregar
                      </button>
                    </div>

                    <table className="data-table small-table mt-2">
                      <thead>
                      <tr><th>Producto</th><th>Cant.</th><th>Subtotal</th><th>Acción</th></tr>
                      </thead>
                      <tbody>
                      {carrito.length === 0 ? (
                          <tr><td colSpan="4" className="no-data">Carrito vacío</td></tr>
                      ) : (
                          carrito.map((item, index) => (
                              <tr key={index}>
                                <td>{item.nombre}</td>
                                <td>{item.cantidad}</td>
                                <td>${item.subtotal.toFixed(2)}</td>
                                <td><button type="button" className="action-button delete" onClick={() => removeFromCarrito(index)}>Quitar</button></td>
                              </tr>
                          ))
                      )}
                      </tbody>
                      {carrito.length > 0 && (
                          <tfoot>
                          <tr>
                            <th colSpan="2" style={{textAlign: 'right'}}>Total:</th>
                            <th colSpan="2">${carrito.reduce((sum, item) => sum + item.subtotal, 0).toFixed(2)}</th>
                          </tr>
                          </tfoot>
                      )}
                    </table>
                  </div>

                  <div className="modal-actions">
                    <button type="button" className="cancel-button" onClick={() => { setShowCreateModal(false); setCarrito([]); }}>Cancelar</button>
                    <button type="submit" className="primary-button">Crear Pedido</button>
                  </div>
                </form>
              </div>
            </div>
        )}
        {showDetalleModal && selectedPedido && (
            <div className="modal-overlay" onClick={() => setShowDetalleModal(false)}>
              <div className="modal modal-large" onClick={(e) => e.stopPropagation()}>
                <div className="modal-header">
                  <h3>Pedido #{selectedPedido.id}</h3>
                  <button className="modal-close" onClick={() => setShowDetalleModal(false)}><i className="bi bi-x-lg"></i></button>
                </div>
                <div className="modal-body">
                  <div className="pedido-info">
                    <span>Cliente: <strong>{getClienteName(selectedPedido.clienteId)}</strong></span>
                    <span>Atendido por: <strong>{getEmpleadoName(selectedPedido.empleadoId)}</strong></span>
                    <span>Total: <strong>${selectedPedido.total?.toFixed(2) || '0.00'}</strong></span>
                  </div>
                  <div className="table-container mt-2">
                    <table className="data-table">
                      <thead><tr><th>Producto</th><th>Cantidad</th><th>Precio Unit.</th><th>Subtotal</th></tr></thead>
                      <tbody>
                      {detalles.length === 0 ? (
                          <tr><td colSpan="4" className="no-data">Sin productos en este pedido</td></tr>
                      ) : (
                          detalles.map((d) => (
                              <tr key={d.id}>
                                <td><strong>{getProductoName(d.productoId)}</strong></td>
                                <td>{d.cantidad}</td>
                                <td>${d.precioUnitario?.toFixed(2)}</td>
                                <td><strong>${(d.cantidad * d.precioUnitario).toFixed(2)}</strong></td>
                              </tr>
                          ))
                      )}
                      </tbody>
                    </table>
                  </div>
                </div>
              </div>
            </div>
        )}

        {confirmModal.show && (
            <div className="modal-overlay" onClick={() => setConfirmModal({ ...confirmModal, show: false })}>
              <div className="modal" onClick={(e) => e.stopPropagation()}>
                <div className={`modal-confirm ${confirmModal.type}`}>
                  <h3>{confirmModal.title}</h3>
                  <p>{confirmModal.message}</p>
                  <div className="modal-actions" style={{ justifyContent: 'center' }}>
                    {confirmModal.onConfirm ? (
                        <>
                          <button className="cancel-button" onClick={() => setConfirmModal({ ...confirmModal, show: false })}>Cancelar</button>
                          <button className="primary-button" onClick={confirmModal.onConfirm}>Confirmar</button>
                        </>
                    ) : (
                        <button className="primary-button" onClick={() => setConfirmModal({ ...confirmModal, show: false })}>Aceptar</button>
                    )}
                  </div>
                </div>
              </div>
            </div>
        )}
      </div>
  );
}

export default Pedidos;