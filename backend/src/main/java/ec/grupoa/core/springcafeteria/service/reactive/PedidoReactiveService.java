package ec.grupoa.core.springcafeteria.service.reactive;

import ec.grupoa.core.springcafeteria.dto.DetallePedidoRequest;
import ec.grupoa.core.springcafeteria.dto.DetallePedidoResponse;
import ec.grupoa.core.springcafeteria.dto.PedidoRequest;
import ec.grupoa.core.springcafeteria.dto.PedidoResponse;
import ec.grupoa.core.springcafeteria.event.PedidoEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PedidoReactiveService {

    Mono<PedidoResponse> create(PedidoRequest request);

    Mono<PedidoResponse> getById(Long id);

    Flux<PedidoResponse> list();

    Flux<PedidoResponse> listByClienteId(Long clienteId);

    Flux<PedidoResponse> listByEmpleadoId(Long empleadoId);

    Flux<PedidoResponse> listByEstado(Boolean estado);

    Mono<PedidoResponse> updateEstado(Long id, Boolean estado);

    Mono<Void> delete(Long id);

    Mono<DetallePedidoResponse> addDetalle(Long pedidoId, DetallePedidoRequest request);

    Flux<DetallePedidoResponse> getDetallesByPedidoId(Long pedidoId);

    Mono<Void> deleteDetalle(Long detalleId);

    Flux<PedidoEvent> streamEvents();
}
