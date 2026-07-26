  import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { pedidoService } from '../api/pedidoService'
import { productoService } from '../api/productoService'
import { clienteService } from '../api/clienteService'
import { empleadoService } from '../api/empleadoService'
import './Dashboard.css'

function Dashboard() {
  const navigate = useNavigate()
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  const [stats, setStats] = useState({ pedidos: 0, ventas: 0, clientes: 0, productos: 0, empleados: 0 })
  const [recentPedidos, setRecentPedidos] = useState([])
  const [clientes, setClientes] = useState([])
  const [empleados, setEmpleados] = useState([])

  useEffect(() => {
    loadDashboard()
  }, [])

  const loadDashboard = async () => {
    try {
      const [pedidosRes, productosRes, clientesRes, empleadosRes] = await Promise.all([
        pedidoService.getAll(),
        productoService.getAll(),
        clienteService.getAll(0, 100),
        empleadoService.getAll()
      ])
      const pedidos = pedidosRes.data
      const clientesList = clientesRes.data.content || clientesRes.data
      const empleadosList = empleadosRes.data
      setClientes(clientesList)
      setEmpleados(empleadosList)
      const totalVentas = pedidos.filter(p => p.estado).reduce((sum, p) => sum + (p.total || 0), 0)
      setStats({
        pedidos: pedidos.length,
        ventas: totalVentas,
        clientes: clientesList.filter(c => c.estado).length,
        productos: productosRes.data.length,
        empleados: empleadosList.filter(e => e.estado).length
      })
      setRecentPedidos(pedidos.slice(0, 5))
    } catch (error) {
      console.error('Error loading dashboard:', error)
    }
  }

  const getClienteName = (id) => {
    const c = clientes.find(c => c.id === id)
    return c ? c.nombre : `#${id}`
  }

  const getEmpleadoName = (id) => {
    const e = empleados.find(e => e.id === id)
    return e ? e.nombre : `#${id}`
  }

  const handleLogout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    navigate('/login')
  }

  return (
    <div className="dashboard-container">
      <nav className="navbar">
        <div className="navbar-brand">
          <h1>Spring Cafeteria</h1>
        </div>
        <div className="navbar-user">
          <span>Bienvenido, {user.username || user.email || 'Usuario'}</span>
          <button onClick={handleLogout} className="logout-button">
            Cerrar Sesión
          </button>
        </div>
      </nav>

      <div className="dashboard-content">
        <aside className="sidebar">
          <ul className="sidebar-menu">
            {user.rol === 'ADMIN' ? (
              <>
                <li><button onClick={() => navigate('/dashboard')} className="menu-item active">Dashboard</button></li>
                <li><button onClick={() => navigate('/pedidos')} className="menu-item">Pedidos</button></li>
                <li><button onClick={() => navigate('/clientes')} className="menu-item">Clientes</button></li>
                <li><button onClick={() => navigate('/empleados')} className="menu-item">Empleados</button></li>
                <li><button onClick={() => navigate('/productos')} className="menu-item">Productos</button></li>
                <li><button onClick={() => navigate('/proveedores')} className="menu-item">Proveedores</button></li>
              </>
            ) : (
              <>
                <li><button onClick={() => navigate('/dashboard')} className="menu-item active">Dashboard</button></li>
                <li><button onClick={() => navigate('/pedidos')} className="menu-item">Pedidos</button></li>
                <li><button onClick={() => navigate('/clientes')} className="menu-item">Clientes</button></li>
              </>
            )}
          </ul>
        </aside>

        <main className="main-content">
          <div className="dashboard-header">
            <h2>Dashboard</h2>
            <p>Resumen de operaciones</p>
          </div>

          <div className="stats-grid">
            <div className="stat-card" onClick={() => navigate('/pedidos')} style={{cursor:'pointer'}}>
              <div className="stat-icon"><svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="#4f46e5" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><circle cx="9" cy="21" r="1"></circle><circle cx="20" cy="21" r="1"></circle><path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path></svg></div>
              <div className="stat-info">
                <h3>Total Pedidos</h3>
                <p className="stat-value">{stats.pedidos}</p>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon"><svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="#16a34a" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><line x1="12" y1="1" x2="12" y2="23"></line><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path></svg></div>
              <div className="stat-info">
                <h3>Ventas Activas</h3>
                <p className="stat-value">${stats.ventas.toFixed(2)}</p>
              </div>
            </div>

            <div className="stat-card" onClick={() => navigate('/clientes')} style={{cursor:'pointer'}}>
              <div className="stat-icon"><svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="#db2777" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path><circle cx="9" cy="7" r="4"></circle><path d="M23 21v-2a4 4 0 0 0-3-3.87"></path><path d="M16 3.13a4 4 0 0 1 0 7.75"></path></svg></div>
              <div className="stat-info">
                <h3>Clientes Activos</h3>
                <p className="stat-value">{stats.clientes}</p>
              </div>
            </div>

            <div className="stat-card" onClick={() => navigate('/productos')} style={{cursor:'pointer'}}>
              <div className="stat-icon"><svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="#ea580c" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M18 8h1a4 4 0 0 1 0 8h-1"></path><path d="M2 8h16v9a4 4 0 0 1-4 4H6a4 4 0 0 1-4-4V8z"></path><line x1="6" y1="1" x2="6" y2="4"></line><line x1="10" y1="1" x2="10" y2="4"></line><line x1="14" y1="1" x2="14" y2="4"></line></svg></div>
              <div className="stat-info">
                <h3>Productos</h3>
                <p className="stat-value">{stats.productos}</p>
              </div>
            </div>

            <div className="stat-card" onClick={() => navigate('/empleados')} style={{cursor:'pointer'}}>
              <div className="stat-icon"><svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="#0891b2" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path><circle cx="12" cy="7" r="4"></circle></svg></div>
              <div className="stat-info">
                <h3>Empleados Activos</h3>
                <p className="stat-value">{stats.empleados}</p>
              </div>
            </div>
          </div>

          <div className="recent-section">
            <h3>Pedidos Recientes</h3>
            {recentPedidos.length === 0 ? (
              <div className="placeholder-text">No hay pedidos registrados.</div>
            ) : (
              <div className="table-container">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>#</th>
                      <th>Cliente</th>
                      <th>Atendido por</th>
                      <th>Total</th>
                      <th>Pago</th>
                      <th>Estado</th>
                    </tr>
                  </thead>
                  <tbody>
                    {recentPedidos.map((p) => (
                      <tr key={p.id}>
                        <td>{p.id}</td>
                        <td><strong>{getClienteName(p.clienteId)}</strong></td>
                        <td>{getEmpleadoName(p.empleadoId)}</td>
                        <td><strong>${p.total?.toFixed(2) || '0.00'}</strong></td>
                        <td><span className="badge">{p.metodoPago}</span></td>
                        <td>
                          <span className={`status ${p.estado ? 'active' : 'inactive'}`}>
                            {p.estado ? 'Activo' : 'Cancelado'}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </main>
      </div>
    </div>
  )
}

export default Dashboard
