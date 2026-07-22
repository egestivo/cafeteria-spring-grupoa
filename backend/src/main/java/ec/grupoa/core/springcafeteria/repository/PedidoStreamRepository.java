package ec.grupoa.core.springcafeteria.repository;

import ec.grupoa.core.springcafeteria.dto.PedidoResponse;
import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class PedidoStreamRepository {

    private final Sinks.Many<PedidoResponse> sink = Sinks.many().multicast().onBackpressureBuffer();
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter createEmitter() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));

        return emitter;
    }

    public void emitirNuevoPedido(PedidoResponse pedido) {
        sink.tryEmitNext(pedido);
    }

    public void emitirCambio(PedidoResponse pedido) {
        sendToFrontend("pedido", pedido);
    }

    public void sendToFrontend(String eventName, Object data) {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name(eventName)
                        .data(data));
            } catch (Exception e) {
                emitters.remove(emitter);
            }
        }
    }

    public Flux<PedidoResponse> streamAll() {
        return sink.asFlux();
    }
}
