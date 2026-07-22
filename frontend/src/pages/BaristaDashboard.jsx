import { useState, useEffect } from 'react';
import { subscribeToPedidos } from '../api/pedidoStreamService';
import { pedidoService } from '../api/pedidoService';
import './BaristaDashboard.css';

function BaristaDashboard() {
  const [pedidos, setPedidos] = useState([]);
  const [mensajeError, setMensajeError] = useState(null);

  useEffect(() => {
    let isMounted = true;

    const fetchInitial = async () => {
      try {
        const res = await pedidoService.getByEstado(true);
        if (isMounted) setPedidos(res.data);
      } catch (err) {
        console.error('Error al cargar pedidos iniciales:', err);
      }
    };
    fetchInitial();

    const eventSource = subscribeToPedidos(
        (nuevoPedido) => {
          if (!isMounted) return;
          setPedidos((prev) => {
            if (prev.find(p => p.id === nuevoPedido.id)) return prev;
            return [nuevoPedido, ...prev];
          });
        },
        (msg) => {
          if (!isMounted) return;
          setMensajeError(typeof msg === 'string' ? msg : msg);
          setTimeout(() => {
            if (isMounted) setMensajeError(null);
          }, 5000);
        }
    );

    return () => {
      isMounted = false;
      eventSource.close();
    };
  }, []);

  const handleUpdateEstado = async (pedidoId, accion) => {
    try {
      await pedidoService.updateEstado(pedidoId, false);
      setPedidos((prev) => prev.filter((p) => p.id !== pedidoId));
      alert(`Pedido ${pedidoId} marcado como ${accion}`);
    } catch (error) {
      console.error('Error al actualizar el pedido:', error);
      alert('Error al actualizar el estado del pedido.');
    }
  };

  const handleSimularError = async () => {
    try {
      await fetch('http://localhost:8080/api/pedidos/simular-error', { method: 'POST' });
      alert('Simulando error: pedido sospechoso > $20.00 enviado al pipeline');
    } catch (err) {
      console.error('Error al simular:', err);
    }
  };

  return (
    <div className="barista-dashboard">
      {mensajeError && (
        <div className="error-popup">
          <strong>Error en procesamiento:</strong> {mensajeError}
        </div>
      )}

      <header className="dashboard-header">
        <h1>Dashboard del Barista</h1>
        <p>Gestiona los pedidos entrantes en tiempo real</p>
        <button className="btn-simular-error" onClick={handleSimularError}>
          Simular Error
        </button>
      </header>

      <div className="pedidos-container">
        {pedidos.length === 0 ? (
          <p className="no-pedidos">No hay pedidos pendientes...</p>
        ) : (
          pedidos.map((pedido) => (
            <div key={pedido.id} className="pedido-card">
              <div className="pedido-header">
                <h3>Pedido #{pedido.id}</h3>
                <span className="badge">Pendiente</span>
              </div>
              <div className="pedido-body">
                <p><strong>Total:</strong> ${pedido.total.toFixed(2)}</p>
                <p><strong>Método:</strong> {pedido.metodoPago}</p>
                <p><strong>Fecha:</strong> {new Date(pedido.fecha).toLocaleString()}</p>
                {pedido.detalles && pedido.detalles.length > 0 && (
                  <div className="pedido-detalles">
                    <strong>Detalles:</strong>
                    <ul>
                      {pedido.detalles.map((d, index) => (
                        <li key={index}>{d.productoNombre} - Cant: {d.cantidad}</li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>
              <div className="pedido-actions">
                <button className="btn-atender" onClick={() => handleUpdateEstado(pedido.id, 'ATENDIDO')}>Atendido</button>
                <button className="btn-rechazar" onClick={() => handleUpdateEstado(pedido.id, 'RECHAZADO')}>Rechazar</button>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}

export default BaristaDashboard;
