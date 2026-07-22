import { Routes, Route, Navigate } from 'react-router-dom'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import BaristaDashboard from './pages/BaristaDashboard'
import Pedidos from './pages/Pedidos'
import Productos from './pages/Productos'
import Clientes from './pages/Clientes'
import Empleados from './pages/Empleados'
import Proveedores from './pages/Proveedores'
import './App.css'

function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/dashboard" element={<Dashboard />} />
      <Route path="/barista-dashboard" element={<BaristaDashboard />} />
      <Route path="/pedidos" element={<Pedidos />} />
      <Route path="/productos" element={<Productos />} />
      <Route path="/clientes" element={<Clientes />} />
      <Route path="/empleados" element={<Empleados />} />
      <Route path="/proveedores" element={<Proveedores />} />
      <Route path="/" element={<Navigate to="/login" replace />} />
    </Routes>
  )
}

export default App
