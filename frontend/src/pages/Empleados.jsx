import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { empleadoService } from '../api/empleadoService'
import './Empleados.css'

function Empleados() {
  const navigate = useNavigate()
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const [empleados, setEmpleados] = useState([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [editingEmpleado, setEditingEmpleado] = useState(null)
  const [form, setForm] = useState({ nombre: '', username: '', email: '', rol: '', password: '' })
  const [error, setError] = useState('')
  const [confirmModal, setConfirmModal] = useState({ show: false, title: '', message: '', type: 'warning', onConfirm: null })

  useEffect(() => {
    loadEmpleados()
  }, [])

  const loadEmpleados = async () => {
    try {
      const response = await empleadoService.getAll()
      setEmpleados(response.data)
    } catch (error) {
      console.error('Error loading empleados:', error)
      showNotification('Error', 'No se pudieron cargar los empleados', 'error')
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
    setEditingEmpleado(null)
    setForm({ nombre: '', username: '', email: '', rol: '', password: '' })
    setError('')
    setShowModal(true)
  }

  const openEditModal = (empleado) => {
    setEditingEmpleado(empleado)
    setForm({
      nombre: empleado.nombre || '',
      username: empleado.username || '',
      email: empleado.email || '',
      rol: empleado.rol || '',
      password: ''
    })
    setError('')
    setShowModal(true)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      if (editingEmpleado) {
        await empleadoService.update(editingEmpleado.id, form)
        showNotification('Éxito', 'Empleado actualizado correctamente', 'success')
      } else {
        await empleadoService.create(form)
        showNotification('Éxito', 'Empleado creado correctamente', 'success')
      }
      setShowModal(false)
      loadEmpleados()
    } catch (err) {
      setError(err.response?.data?.message || 'Error al guardar empleado')
    }
  }

  const handleToggleEstado = (empleado) => {
    const action = empleado.estado ? 'desactivar' : 'reactivar'

    setConfirmModal({
      show: true,
      title: 'Confirmar Acción',
      message: `¿Estás seguro de que deseas ${action} al empleado "${empleado.nombre}"?`,
      type: 'warning',
      onConfirm: async () => {
        try {
          if (empleado.estado) {
            await empleadoService.deactivate(empleado.id)
          } else {
            await empleadoService.reactivate(empleado.id)
          }
          setConfirmModal({ show: false })
          loadEmpleados()
          showNotification('Éxito', `Empleado ${action === 'desactivar' ? 'desactivado' : 'reactivado'} correctamente`, 'success')
        } catch (err) {
          showNotification('Error', `No se pudo ${action} al empleado`, 'error')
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
                <li><button onClick={() => navigate('/clientes')} className="menu-item">Clientes</button></li>
                <li><button onClick={() => navigate('/empleados')} className="menu-item active">Empleados</button></li>
                <li><button onClick={() => navigate('/productos')} className="menu-item">Productos</button></li>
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
            <h2>Gestión de Empleados</h2>
            <button className="primary-button" onClick={openCreateModal}>Nuevo Empleado</button>
          </div>

          {loading ? (
            <div className="loading">Cargando...</div>
          ) : (
            <div className="table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Nombre</th>
                    <th>Usuario</th>
                    <th>Email</th>
                    <th>Rol</th>
                    <th>Fecha Ingreso</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                  </tr>
                </thead>
                <tbody>
                  {empleados.length === 0 ? (
                    <tr>
                      <td colSpan="7" className="no-data">No hay empleados registrados</td>
                    </tr>
                  ) : (
                    empleados.map((empleado) => (
                      <tr key={empleado.id}>
                        <td>{empleado.nombre}</td>
                        <td>{empleado.username}</td>
                        <td>{empleado.email}</td>
                        <td>{empleado.rol}</td>
                        <td>{empleado.fechaIngreso}</td>
                        <td>
                          <span className={`status-badge ${empleado.estado ? 'active' : 'inactive'}`}>
                            {empleado.estado ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td>
                          <button className="action-button edit" onClick={() => openEditModal(empleado)}>Editar</button>
                          <button className="action-button toggle" onClick={() => handleToggleEstado(empleado)}>
                            {empleado.estado ? 'Desactivar' : 'Reactivar'}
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
              <h3>{editingEmpleado ? 'Editar Empleado' : 'Nuevo Empleado'}</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>X</button>
            </div>
            <form onSubmit={handleSubmit} className="modal-form">
              {error && <div className="error-message">{error}</div>}
              <div className="form-group">
                <label>Nombre</label>
                <input type="text" value={form.nombre} onChange={(e) => setForm({...form, nombre: e.target.value})} required />
              </div>
              <div className="form-group">
                <label>Usuario</label>
                <input type="text" value={form.username} onChange={(e) => setForm({...form, username: e.target.value})} autoComplete="off" required />
              </div>
              <div className="form-group">
                <label>Email</label>
                <input type="email" value={form.email} onChange={(e) => setForm({...form, email: e.target.value})} required />
              </div>
              <div className="form-group">
                <label>Rol</label>
                <select value={form.rol} onChange={(e) => setForm({...form, rol: e.target.value})} required>
                  <option value="">Seleccionar rol</option>
                  <option value="ADMIN">Admin</option>
                  <option value="BARISTA">Barista</option>
                  <option value="CAJERO">Cajero</option>
                  <option value="MESERO">Mesero</option>
                </select>
              </div>
              <div className="form-group">
                <label>{editingEmpleado ? 'Contraseña (dejar vacío para mantener actual)' : 'Contraseña'}</label>
                <input type="password" value={form.password} onChange={(e) => setForm({...form, password: e.target.value})} placeholder={editingEmpleado ? 'Dejar vacío para mantener' : 'Ingrese contraseña'} autoComplete="new-password" required={!editingEmpleado} />
              </div>
              <div className="modal-actions">
                <button type="button" className="cancel-button" onClick={() => setShowModal(false)}>Cancelar</button>
                <button type="submit" className="primary-button">{editingEmpleado ? 'Actualizar' : 'Crear'}</button>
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

export default Empleados
