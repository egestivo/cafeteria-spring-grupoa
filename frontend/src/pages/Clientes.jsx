import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { clienteService } from '../api/clienteService'
import './Clientes.css'

function Clientes() {
  const navigate = useNavigate()
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const [clientes, setClientes] = useState([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [editingCliente, setEditingCliente] = useState(null)
  const [form, setForm] = useState({ nombre: '', email: ''})
  const [error, setError] = useState('')
  const [searchTerm, setSearchTerm] = useState('')
  const [confirmModal, setConfirmModal] = useState({ show: false, title: '', message: '', type: 'warning', onConfirm: null })

  useEffect(() => {
    loadClientes()
  }, [])

  const loadClientes = async () => {
    try {
      const response = await clienteService.getAll(0, 50)
      setClientes(response.data.content || response.data)
    } catch (error) {
      console.error('Error loading clientes:', error)
      showNotification('Error', 'No se pudieron cargar los clientes', 'error')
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

  const handleSearch = async () => {
    if (!searchTerm.trim()) {
      loadClientes()
      return
    }
    try {
      const response = await clienteService.search(searchTerm, 0, 50)
      setClientes(response.data.content || response.data)
    } catch (error) {
      console.error('Error searching:', error)
      showNotification('Error', 'Error en la búsqueda', 'error')
    }
  }

  const openCreateModal = () => {
    setEditingCliente(null)
    setForm({ nombre: '', email: '' })
    setError('')
    setShowModal(true)
  }

  const openEditModal = (cliente) => {
    setEditingCliente(cliente)
    setForm({ nombre: cliente.nombre || '', email: cliente.email || ''})
    setError('')
    setShowModal(true)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      // Armamos el paquete solo con los datos permitidos
      const data = {
        nombre: form.nombre,
        email: form.email
      }

      if (editingCliente) {
        await clienteService.update(editingCliente.id, form)
        showNotification('Éxito', 'Cliente actualizado correctamente', 'success')
      } else {
        await clienteService.create(form)
        showNotification('Éxito', 'Cliente creado correctamente', 'success')
      }
      setShowModal(false)
      loadClientes()
    } catch (err) {
      setError(err.response?.data?.message || 'Error al guardar cliente')
    }
  }

  const handleToggleEstado = (cliente) => {
    const action = cliente.estado ? 'desactivar' : 'reactivar'
    
    setConfirmModal({
      show: true,
      title: 'Confirmar Acción',
      message: `¿Estás seguro de que deseas ${action} al cliente "${cliente.nombre}"?`,
      type: 'warning',
      onConfirm: async () => {
        try {
          if (cliente.estado) {
            await clienteService.deactivate(cliente.id)
          } else {
            await clienteService.reactivate(cliente.id)
          }
          setConfirmModal({ show: false })
          loadClientes()
          showNotification('Éxito', `Cliente ${action === 'desactivar' ? 'desactivado' : 'reactivado'} correctamente`, 'success')
        } catch (err) {
          showNotification('Error', `No se pudo ${action} al cliente`, 'error')
        }
      }
    })
  }

  const handleLogout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    navigate('/login')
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
                <li><button onClick={() => navigate('/clientes')} className="menu-item active">Clientes</button></li>
                <li><button onClick={() => navigate('/empleados')} className="menu-item">Empleados</button></li>
                <li><button onClick={() => navigate('/productos')} className="menu-item">Productos</button></li>
                <li><button onClick={() => navigate('/proveedores')} className="menu-item">Proveedores</button></li>
              </>
            ) : (
              <>
                <li><button onClick={() => navigate('/dashboard')} className="menu-item">Dashboard</button></li>
                <li><button onClick={() => navigate('/pedidos')} className="menu-item">Pedidos</button></li>
                <li><button onClick={() => navigate('/clientes')} className="menu-item active">Clientes</button></li>
              </>
            )}
          </ul>
        </aside>

        <main className="main-content">
          <div className="page-header">
            <h2>Gestión de Clientes</h2>
            <button className="primary-button" onClick={openCreateModal}>Nuevo Cliente</button>
          </div>

          <div className="search-bar">
            <input
              type="text"
              placeholder="Buscar por nombre..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              onKeyDown={(e) => e.key === 'Enter' && handleSearch()}
            />
            <button className="primary-button" onClick={handleSearch}>Buscar</button>
          </div>

          {loading ? (
            <div className="loading">Cargando...</div>
          ) : (
            <div className="table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Nombre</th>
                    <th>Email</th>
                    <th>Puntos Fidelidad</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                  </tr>
                </thead>
                <tbody>
                  {clientes.length === 0 ? (
                    <tr>
                      <td colSpan="6" className="no-data">No hay clientes registrados</td>
                    </tr>
                  ) : (
                    clientes.map((cliente) => (
                      <tr key={cliente.id}>
                        <td>{cliente.id}</td>
                        <td>{cliente.nombre}</td>
                        <td>{cliente.email}</td>
                        <td>{cliente.puntosFidelidad || 0}</td>
                        <td>
                          <span className={`status ${cliente.estado ? 'active' : 'inactive'}`}>
                            {cliente.estado ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td>
                          <button className="action-button" onClick={() => openEditModal(cliente)}>Editar</button>
                          <button className="action-button" onClick={() => handleToggleEstado(cliente)}>
                            {cliente.estado ? 'Desactivar' : 'Reactivar'}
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
              <h3>{editingCliente ? 'Editar Cliente' : 'Nuevo Cliente'}</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>
                <i className="bi bi-x-lg"></i>
              </button>
            </div>
            <form onSubmit={handleSubmit} className="modal-form">
              {error && <div className="error-message">{error}</div>}
              <div className="form-group">
                <label>Nombre</label>
                <input type="text" value={form.nombre} onChange={(e) => setForm({...form, nombre: e.target.value})} required />
              </div>
              <div className="form-group">
                <label>Email</label>
                <input type="email" value={form.email} onChange={(e) => setForm({...form, email: e.target.value})} required />
              </div>
              <div className="modal-actions">
                <button type="button" className="cancel-button" onClick={() => setShowModal(false)}>Cancelar</button>
                <button type="submit" className="primary-button">{editingCliente ? 'Actualizar' : 'Crear'}</button>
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

export default Clientes
