package ec.grupoa.core.springcafeteria.event.consumer;

import ec.grupoa.core.springcafeteria.event.PedidoEvent;
import ec.grupoa.core.springcafeteria.service.reactive.PedidoReactiveService;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;

@Component
public class NotificacionEventConsumer implements DisposableBean {

    private final Disposable subscription;

    public NotificacionEventConsumer(PedidoReactiveService pedidoReactiveService) {
        this.subscription = pedidoReactiveService.streamEvents()
                .subscribe(event -> {
                    String pedidoInfo = event.getPedidoId() != null ? "pedido " + event.getPedidoId() : "pedido desconocido";
                    System.out.println("[NOTIFICACION] Evento " + event.getTipo() + " en " + pedidoInfo
                            + " - " + event.getTimestamp());
                });
    }

    @Override
    public void destroy() {
        if (subscription != null && !subscription.isDisposed()) {
            subscription.dispose();
        }
    }
}
