const API_URL = 'https://spring-cafeteria.onrender.com/api';

export const subscribeToPedidos = (onPedido, onError, onOpen) => {
    const eventSource = new EventSource(`${API_URL}/pedidos/stream`);

    eventSource.addEventListener('pedido', (event) => {
        try {
            const data = JSON.parse(event.data);
            onPedido(data);
        } catch (err) {
            console.error('[SSE] Error parsing pedido:', err);
        }
    });

    eventSource.addEventListener('error', (event) => {
        try {
            const msg = JSON.parse(event.data);
            onError(msg);
        } catch {
            onError(event.data);
        }
    });

    eventSource.onopen = () => {
        console.log('[SSE] Conexión establecida');
        if (onOpen) onOpen();
    };

    eventSource.onerror = () => {
        console.error('[SSE] Error de conexión. Reconectando...');
    };

    return eventSource;
};
