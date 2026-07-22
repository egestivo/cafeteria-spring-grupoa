package ec.grupoa.core.springcafeteria.event.consumer;

import ec.grupoa.core.springcafeteria.domain.Producto;
import ec.grupoa.core.springcafeteria.dto.DetallePedidoResponse;
import ec.grupoa.core.springcafeteria.event.PedidoEvent;
import ec.grupoa.core.springcafeteria.repository.ProductoRepository;
import ec.grupoa.core.springcafeteria.service.reactive.PedidoReactiveService;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Component
public class StockEventConsumer implements DisposableBean {

    private final Disposable subscription;
    private final ProductoRepository productoRepository;

    public StockEventConsumer(PedidoReactiveService pedidoReactiveService, ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
        this.subscription = pedidoReactiveService.streamEvents()
                .filter(event -> event.getTipo() == PedidoEvent.Tipo.CREADO
                        || event.getTipo() == PedidoEvent.Tipo.DETALLE_AGREGADO)
                .flatMap(event -> pedidoReactiveService.getDetallesByPedidoId(event.getPedidoId())
                        .collectList()
                        .subscribeOn(Schedulers.boundedElastic()))
                .subscribe(this::verificarStock);
    }

    private void verificarStock(List<DetallePedidoResponse> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            return;
        }
        for (DetallePedidoResponse detalle : detalles) {
            Producto producto = productoRepository.findById(detalle.getProductoId()).orElse(null);
            if (producto != null && producto.getStock() < 5) {
                System.out.println("[STOCK ALERTA] Producto '" + producto.getNombre() + "' tiene stock bajo: "
                        + producto.getStock() + " unidades");
            }
        }
    }

    @Override
    public void destroy() {
        if (subscription != null && !subscription.isDisposed()) {
            subscription.dispose();
        }
    }
}
