package ec.grupoa.core.springcafeteria.service.reactive.impl;

import ec.grupoa.core.springcafeteria.dto.DetallePedidoRequest;
import ec.grupoa.core.springcafeteria.dto.DetallePedidoResponse;
import ec.grupoa.core.springcafeteria.dto.PedidoRequest;
import ec.grupoa.core.springcafeteria.dto.PedidoResponse;
import ec.grupoa.core.springcafeteria.event.PedidoEvent;
import ec.grupoa.core.springcafeteria.service.PedidoService;
import ec.grupoa.core.springcafeteria.service.reactive.PedidoReactiveService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

@Service
public class PedidoReactiveServiceImpl implements PedidoReactiveService {

    private final PedidoService pedidoService;
    private final Sinks.Many<PedidoEvent> eventSink;
    private final Flux<PedidoEvent> eventFlux;

    public PedidoReactiveServiceImpl(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
        this.eventSink = Sinks.many().multicast().onBackpressureBuffer();
        this.eventFlux = eventSink.asFlux().publishOn(Schedulers.boundedElastic());
    }

    private void emitEvent(PedidoEvent.Tipo tipo, PedidoResponse pedido) {
        PedidoEvent event = new PedidoEvent(tipo, pedido.getId(), pedido);
        eventSink.tryEmitNext(event);
    }

    @Override
    public Mono<PedidoResponse> create(PedidoRequest request) {
        return Mono.fromCallable(() -> pedidoService.create(request))
                .subscribeOn(Schedulers.boundedElastic())
                .doOnNext(response -> emitEvent(PedidoEvent.Tipo.CREADO, response));
    }

    @Override
    public Mono<PedidoResponse> getById(Long id) {
        return Mono.fromCallable(() -> pedidoService.getById(id))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<PedidoResponse> list() {
        return Mono.fromCallable(pedidoService::list)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Flux<PedidoResponse> listByClienteId(Long clienteId) {
        return Mono.fromCallable(() -> pedidoService.listByClienteId(clienteId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Flux<PedidoResponse> listByEmpleadoId(Long empleadoId) {
        return Mono.fromCallable(() -> pedidoService.listByEmpleadoId(empleadoId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Flux<PedidoResponse> listByEstado(Boolean estado) {
        return Mono.fromCallable(() -> pedidoService.listByEstado(estado))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<PedidoResponse> updateEstado(Long id, Boolean estado) {
        return Mono.fromCallable(() -> pedidoService.updateEstado(id, estado))
                .subscribeOn(Schedulers.boundedElastic())
                .doOnNext(response -> emitEvent(PedidoEvent.Tipo.ESTADO_CAMBIADO, response));
    }

    @Override
    public Mono<Void> delete(Long id) {
        return Mono.fromRunnable(() -> pedidoService.delete(id))
                .subscribeOn(Schedulers.boundedElastic())
                .doOnTerminate(() -> {
                    PedidoEvent event = new PedidoEvent(PedidoEvent.Tipo.ELIMINADO, id, null);
                    eventSink.tryEmitNext(event);
                })
                .then();
    }

    @Override
    public Mono<DetallePedidoResponse> addDetalle(Long pedidoId, DetallePedidoRequest request) {
        return Mono.fromCallable(() -> pedidoService.addDetalle(pedidoId, request))
                .subscribeOn(Schedulers.boundedElastic())
                .doOnNext(response -> {
                    PedidoEvent event = new PedidoEvent(PedidoEvent.Tipo.DETALLE_AGREGADO, pedidoId, null);
                    eventSink.tryEmitNext(event);
                });
    }

    @Override
    public Flux<DetallePedidoResponse> getDetallesByPedidoId(Long pedidoId) {
        return Mono.fromCallable(() -> pedidoService.getDetallesByPedidoId(pedidoId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<Void> deleteDetalle(Long detalleId) {
        return Mono.fromRunnable(() -> pedidoService.deleteDetalle(detalleId))
                .subscribeOn(Schedulers.boundedElastic())
                .doOnTerminate(() -> {
                    PedidoEvent event = new PedidoEvent(PedidoEvent.Tipo.DETALLE_ELIMINADO, null, null);
                    eventSink.tryEmitNext(event);
                })
                .then();
    }

    @Override
    public Flux<PedidoEvent> streamEvents() {
        return eventFlux;
    }
}
