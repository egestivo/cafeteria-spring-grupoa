package ec.grupoa.core.springcafeteria.event;

import ec.grupoa.core.springcafeteria.dto.PedidoResponse;

import java.time.Instant;

public class PedidoEvent {

    public enum Tipo {
        CREADO,
        ACTUALIZADO,
        ESTADO_CAMBIADO,
        DETALLE_AGREGADO,
        DETALLE_ELIMINADO,
        ELIMINADO
    }

    private final Tipo tipo;
    private final Long pedidoId;
    private final PedidoResponse pedido;
    private final Instant timestamp;

    public PedidoEvent(Tipo tipo, Long pedidoId, PedidoResponse pedido) {
        this.tipo = tipo;
        this.pedidoId = pedidoId;
        this.pedido = pedido;
        this.timestamp = Instant.now();
    }

    public Tipo getTipo() {
        return tipo;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public PedidoResponse getPedido() {
        return pedido;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
