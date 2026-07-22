import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { productoService } from '../api/productoService'
import { proveedorService } from '../api/proveedorService'
import './Productos.css'

function Productos() {
  const navigate = useNavigate()
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const [productos, setProductos] = useState([])
  const [proveedores, setProveedores] = useState([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [editingProduct, setEditingProduct] = useState(null)
  const [form, setForm] = useState({ nombre: '', precio: '', stock: '', proveedorId: '', estado: true})
  const [error, setError] = useState('')
  const [confirmModal, setConfirmModal] = useState({ show: false, title: '', message: '', type: 'warning', onConfirm: null })

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    try {
      const [prodRes, provRes] = await Promise.all([
        productoService.getAll(),
        proveedorService.getAll()
      ])
      setProductos(prodRes.data)
      setProveedores(provRes.data)
    } catch (error) {
      console.error('Error loading data:', error)
      showNotification('Error', 'No se pudieron cargar los datos', 'error')
    } finally {
      setLoading(false)
    }
  }

  const showNotification = (title, message, type = 'success') => {
    setConfirmModal({
      show: true,
      title,
      message,
      type,
      onConfirm: null
    })
  }

  const openCreateModal = () => {
    setEditingProduct(null)
    setForm({ nombre: '', precio: '', stock: '', proveedorId: '' })
    setError('')
    setShowModal(true)
  }

  const openEditModal = (producto) => {
    setEditingProduct(producto)
    setForm({
      nombre: producto.nombre || '',
      precio: producto.precio?.toString() || '',
      stock: producto.stock?.toString() || '',
      proveedorId: producto.proveedorId?.toString() || '',
      estado: producto.estado
    })
    setError('')
    setShowModal(true)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      const data = {
        nombre: form.nombre,
        precio: parseFloat(form.precio),
        stock: parseInt(form.stock),
        proveedorId: parseInt(form.proveedorId),
        estado: form.estado
      }
      if (editingProduct) {
        await productoService.update(editingProduct.id, data)
        showNotification('Éxito', 'Producto actualizado correctamente', 'success')
      } else {
        await productoService.create(data)
        showNotification('Éxito', 'Producto creado correctamente', 'success')
      }
      setShowModal(false)
      loadData()
    } catch (err) {
      setError(err.response?.data?.message || 'Error al guardar producto')
    }
  }

  const handleToggleEstado = (producto) => {
    const action = producto.estado ? 'desactivar' : 'reactivar'
    
    setConfirmModal({
      show: true,
      title: 'Confirmar Acción',
      message: `¿Estás seguro de que deseas ${action} el producto "${producto.nombre}"?`,
      type: 'warning',
      onConfirm: async () => {
        try {
          if (producto.estado) {
            await productoService.deactivate(producto.id)
          } else {
            await productoService.reactivate(producto.id)
          }
          setConfirmModal({ show: false })
          loadData()
          showNotification('Éxito', `Producto ${action === 'desactivar' ? 'desactivado' : 'reactivado'} correctamente`, 'success')
        } catch (err) {
          showNotification('Error', `No se pudo ${action} el producto`, 'error')
        }
      }
    })
  }

  const handleLogout = () => {
    setConfirmModal({
      show: true,
      title: 'Cerrar Sesión',
      message: '¿Estás seguro de que deseas salir?',
      type: 'warning',
      onConfirm: () => {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        navigate('/login')
      }
    })
  }

  return (
    <div className="page-container">
      <nav className="navbar">
        <div className="navbar-brand">
          <h1>Spring Cafeteria</h1>
        </div>
        <div className="navbar-user">
          <button onClick={handleLogout} className="logout-button">Cerrar Sesión</button>
        </div>
      </nav>

      <div className="page-content">
        <aside className="sidebar">
          <ul className="sidebar-menu">
            {user.rol === 'ADMIN' ? (
              <>
                <li><button onClick={() => navigate('/dashboard')} className="menu-item">Dashboard</button></li>
                <li><button onClick={() => navigate('/pedidos')} className="menu-item">Pedidos</button></li>
                <li><button onClick={() => navigate('/clientes')} className="menu-item">Clientes</button></li>
                <li><button onClick={() => navigate('/empleados')} className="menu-item">Empleados</button></li>
                <li><button onClick={() => navigate('/productos')} className="menu-item active">Productos</button></li>
                <li><button onClick={() => navigate('/proveedores')} className="menu-item">Proveedores</button></li>
              </>
            ) : (
              <>
                <li><button onClick={() => navigate('/dashboard')} className="menu-item">Dashboard</button></li>
                <li><button onClick={() => navigate('/pedidos')} className="menu-item">Pedidos</button></li>
                <li><button onClick={() => navigate('/clientes')} className="menu-item">Clientes</button></li>
              </>
            )}
          </ul>
        </aside>

        <main className="main-content">
          <div className="page-header">
            <h2>Gestión de Productos</h2>
            <button className="primary-button" onClick={openCreateModal}>Nuevo Producto</button>
          </div>

          {loading ? (
            <div className="loading">Cargando...</div>
          ) : (
            <div className="table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Nombre</th>
                    <th>Precio</th>
                    <th>Stock</th>
                    <th>Proveedor</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                  </tr>
                </thead>
                <tbody>
                  {productos.length === 0 ? (
                    <tr>
                      <td colSpan="6" className="no-data">No hay productos registrados</td>
                    </tr>
                  ) : (
                    productos.map((producto) => (
                      <tr key={producto.id}>
                        <td><strong>{producto.nombre}</strong></td>
                        <td>${producto.precio?.toFixed(2) || '0.00'}</td>
                        <td>
                          <span className={`stock-badge ${producto.stock <= 5 ? 'low' : 'ok'}`}>
                            {producto.stock || 0}
                          </span>
                        </td>
                        <td>{producto.proveedorNombreEmpresa || '-'}</td>
                        <td>
                          <span className={`status ${producto.estado ? 'active' : 'inactive'}`}>
                            {producto.estado ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td>
                          <button className="action-button" onClick={() => openEditModal(producto)}>Editar</button>
                          <button className="action-button" onClick={() => handleToggleEstado(producto)}>
                            {producto.estado ? 'Desactivar' : 'Reactivar'}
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

      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{editingProduct ? 'Editar Producto' : 'Nuevo Producto'}</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>
                <i className="bi bi-x-lg"></i>
              </button>
            </div>
            <form onSubmit={handleSubmit} className="modal-form">
              {error && <div className="error-message">{error}</div>}
              <div className="form-group">
                <label>Nombre del Producto</label>
                <input type="text" value={form.nombre} onChange={(e) => setForm({...form, nombre: e.target.value})} placeholder="Ej: Café Americano" required />
              </div>
              <div className="form-group">
                <label>Precio ($)</label>
                <input type="number" step="0.01" min="0" value={form.precio} onChange={(e) => setForm({...form, precio: e.target.value})} placeholder="0.00" required />
              </div>
              <div className="form-group">
                <label>Stock (unidades)</label>
                <input type="number" min="0" value={form.stock} onChange={(e) => setForm({...form, stock: e.target.value})} placeholder="0" required />
              </div>
              <div className="form-group">
                <label>Proveedor</label>
                <select value={form.proveedorId} onChange={(e) => setForm({...form, proveedorId: e.target.value})} required>
                  <option value="">Seleccionar proveedor...</option>
                  {proveedores.map((p) => (
                    <option key={p.id} value={p.id}>{p.nombreEmpresa}</option>
                  ))}
                </select>
              </div>
              <div className="modal-actions">
                <button type="button" className="cancel-button" onClick={() => setShowModal(false)}>Cancelar</button>
                <button type="submit" className="primary-button">{editingProduct ? 'Actualizar' : 'Crear'}</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {confirmModal.show && (
        <div className="modal-overlay" onClick={() => setConfirmModal({ ...confirmModal, show: false })}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className={`modal-confirm ${confirmModal.type}`}>
              {confirmModal.type === 'warning' && <i className="bi bi-exclamation-triangle"></i>}
              {confirmModal.type === 'error' && <i className="bi bi-x-circle"></i>}
              {confirmModal.type === 'success' && <i className="bi bi-check-circle"></i>}
              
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
  )
}

export default Productos
