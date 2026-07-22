import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { proveedorService } from '../api/proveedorService'
import './Proveedores.css'

function Proveedores() {
  const navigate = useNavigate()
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const [proveedores, setProveedores] = useState([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [editingProveedor, setEditingProveedor] = useState(null)
  const [form, setForm] = useState({ nombreEmpresa: '', contacto: '', tipo_insumo: '' })
  const [error, setError] = useState('')
  const [confirmModal, setConfirmModal] = useState({ show: false, title: '', message: '', type: 'warning', onConfirm: null })

  useEffect(() => {
    loadProveedores()
  }, [])

  const loadProveedores = async () => {
    try {
      const response = await proveedorService.getAll()
      setProveedores(response.data)
    } catch (error) {
      console.error('Error loading proveedores:', error)
      showNotification('Error', 'No se pudieron cargar los proveedores', 'error')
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
    setEditingProveedor(null)
    setForm({ nombreEmpresa: '', contacto: '', tipo_insumo: '' })
    setError('')
    setShowModal(true)
  }

  const openEditModal = (prov) => {
    setEditingProveedor(prov)
    setForm({
      nombreEmpresa: prov.nombreEmpresa || '',
      contacto: prov.contacto || '',
      tipo_insumo: prov.tipoInsumo || ''
    })
    setError('')
    setShowModal(true)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      if (editingProveedor) {
        await proveedorService.update(editingProveedor.id, form)
        showNotification('Éxito', 'Proveedor actualizado correctamente', 'success')
      } else {
        await proveedorService.create(form)
        showNotification('Éxito', 'Proveedor creado correctamente', 'success')
      }
      setShowModal(false)
      loadProveedores()
    } catch (err) {
      setError(err.response?.data?.message || 'Error al guardar proveedor')
    }
  }

  const handleToggleEstado = (prov) => {
    const action = prov.estado ? 'desactivar' : 'reactivar'

    setConfirmModal({
      show: true,
      title: 'Confirmar Acción',
      message: `¿Estás seguro de que deseas ${action} al proveedor "${prov.nombreEmpresa}"?`,
      type: 'warning',
      onConfirm: async () => {
        try {
          if (prov.estado) {
            await proveedorService.deactivate(prov.id)
          } else {
            await proveedorService.reactivate(prov.id)
          }
          setConfirmModal({ show: false })
          loadProveedores()
          showNotification('Éxito', `Proveedor ${action === 'desactivar' ? 'desactivado' : 'reactivado'} correctamente`, 'success')
        } catch (err) {
          showNotification('Error', `No se pudo ${action} al proveedor`, 'error')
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
                <li><button onClick={() => navigate('/empleados')} className="menu-item">Empleados</button></li>
                <li><button onClick={() => navigate('/productos')} className="menu-item">Productos</button></li>
                <li><button onClick={() => navigate('/proveedores')} className="menu-item active">Proveedores</button></li>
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
            <h2>Gestión de Proveedores</h2>
            <button className="primary-button" onClick={openCreateModal}>Nuevo Proveedor</button>
          </div>

          {loading ? (
            <div className="loading">Cargando...</div>
          ) : (
            <div className="table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Empresa</th>
                    <th>Contacto</th>
                    <th>Tipo de Insumo</th>
                    <th>Productos</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                  </tr>
                </thead>
                <tbody>
                  {proveedores.length === 0 ? (
                    <tr>
                      <td colSpan="6" className="no-data">No hay proveedores registrados</td>
                    </tr>
                  ) : (
                    proveedores.map((prov) => (
                      <tr key={prov.id}>
                        <td><strong>{prov.nombreEmpresa}</strong></td>
                        <td>{prov.contacto || '-'}</td>
                        <td><span className="badge">{prov.tipoInsumo || '-'}</span></td>
                        <td>{prov.totalProductos || 0}</td>
                        <td>
                          <span className={`status ${prov.estado ? 'active' : 'inactive'}`}>
                            {prov.estado ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td>
                          <button className="action-button" onClick={() => openEditModal(prov)}>Editar</button>
                          <button 
                            className={`action-button ${prov.estado ? 'delete' : 'activate'}`} 
                            onClick={() => handleToggleEstado(prov)}
                          >
                            {prov.estado ? 'Desactivar' : 'Reactivar'}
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
              <h3>{editingProveedor ? 'Editar Proveedor' : 'Nuevo Proveedor'}</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>X</button>
            </div>
            <form onSubmit={handleSubmit} className="modal-form">
              {error && <div className="error-message">{error}</div>}
              <div className="form-group">
                <label>Nombre de Empresa</label>
                <input type="text" value={form.nombreEmpresa} onChange={(e) => setForm({...form, nombreEmpresa: e.target.value})} placeholder="Ej: Café del Valle S.A." required />
              </div>
              <div className="form-group">
                <label>Contacto (10 dígitos)</label>
                <input type="text" value={form.contacto} onChange={(e) => setForm({...form, contacto: e.target.value})} placeholder="0999999999" pattern="\d{10}" maxLength="10" required />
              </div>
              <div className="form-group">
                <label>Tipo de Insumo</label>
                <input type="text" value={form.tipo_insumo} onChange={(e) => setForm({...form, tipo_insumo: e.target.value})} placeholder="Ej: Café, Lácteos, Panadería" required />
              </div>
              <div className="modal-actions">
                <button type="button" className="cancel-button" onClick={() => setShowModal(false)}>Cancelar</button>
                <button type="submit" className="primary-button">{editingProveedor ? 'Actualizar' : 'Crear'}</button>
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

export default Proveedores
