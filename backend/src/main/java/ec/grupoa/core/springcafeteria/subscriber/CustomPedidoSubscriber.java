package ec.grupoa.core.springcafeteria.subscriber;

import ec.grupoa.core.springcafeteria.dto.PedidoResponse;
import org.reactivestreams.Subscription;
import reactor.core.publisher.BaseSubscriber;

public class CustomPedidoSubscriber extends BaseSubscriber<PedidoResponse> {

    private int contador = 0;

    @Override
    protected void hookOnSubscribe(Subscription subscription) {
        System.out.println("\n<----- Iniciando Suscripcion a Pedidos ----->");
        System.out.println("Solicitando 2 pedidos iniciales con backpressure...");
        request(2);
    }

    @Override
    protected void hookOnNext(PedidoResponse pedido) {
        contador++;
        System.out.println("Pedido procesado asíncronamente | ID: " + pedido.getId() + " | Total final: $" + pedido.getTotal());

        // Control de contrapresión: pedir más solo cuando se cumpla el lote
        if (contador % 2 == 0) {
            System.out.println("Procesados 2 pedidos. Solicitando 2 pedidos mas al pipeline...");
            request(2);
        }
    }

    @Override
    protected void hookOnError(Throwable t) {
        System.err.println("Error interceptado en el subscriber: " + t.getMessage());
    }

    @Override
    protected void hookOnComplete() {
        System.out.println("Flujo completado. Total procesados: " + contador);
    }
}