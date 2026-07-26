package ec.grupoa.core.springcafeteria.config;

import ec.grupoa.core.springcafeteria.dto.PedidoResponse;
import ec.grupoa.core.springcafeteria.repository.PedidoStreamRepository;
import ec.grupoa.core.springcafeteria.subscriber.CustomPedidoSubscriber;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

@Configuration
public class PipelineLaboratorioConfig {

    private final PedidoStreamRepository eventBus;

    public PipelineLaboratorioConfig(PedidoStreamRepository eventBus) {
        this.eventBus = eventBus;
    }

    @PostConstruct
    public void orquestarFlujo() {
        System.out.println("\n=====================================");
        System.out.println("  ORQUESTANDO PIPELINE REACTIVO");
        System.out.println("=====================================\n");

        eventBus.streamAll()
                .delayElements(Duration.ofMillis(400))

                .filter(pedido -> {
                    // Verificar estado activo
                    if (pedido.getEstado() != null && !pedido.getEstado()) {
                        System.out.println("Filtro: Pedido ID " + pedido.getId() + " filtrado (Cancelado)");
                        return false;
                    }
                    // Verificar monto mínimo $5.00
                    if (pedido.getTotal() != null && pedido.getTotal().compareTo(new BigDecimal("5.00")) >= 0) {
                        return true;
                    }
                    System.out.println("Filtro: Pedido ID " + pedido.getId() + " filtrado (Total < $5.00)");
                    return false;
                })

                .map(pedido -> {
                    BigDecimal totalConIva = pedido.getTotal().multiply(new BigDecimal("1.12")).setScale(2, RoundingMode.HALF_UP);
                    System.out.println("Transformación IVA aplicada al pedido " + pedido.getId() + ": $" + totalConIva);
                    pedido.setTotal(totalConIva);
                    return pedido;
                })

                .flatMap(pedido -> {
                    if (pedido.getTotal().compareTo(new BigDecimal("20.00")) > 0) {
                        return Mono.error(new RuntimeException("Pedido Sospechoso detectado (> $20.00)"));
                    }
                    return Mono.just(pedido);
                })

                .onErrorResume(err -> {
                    System.out.println("\nALERTA: " + err.getMessage() + ". Emitiendo valores de recuperación...");
                    eventBus.sendToFrontend("error", err.getMessage() + ". Procesando pedidos por defecto...");

                    PedidoResponse p1 = new PedidoResponse(); p1.setId(991L); p1.setTotal(new BigDecimal("6.00"));
                    PedidoResponse p2 = new PedidoResponse(); p2.setId(992L); p2.setTotal(new BigDecimal("7.00"));
                    PedidoResponse p3 = new PedidoResponse(); p3.setId(993L); p3.setTotal(new BigDecimal("8.00"));

                    return Flux.just(p1, p2, p3);
                })

                .doOnNext(pedido -> eventBus.sendToFrontend("pedido", pedido))

                .subscribe(new CustomPedidoSubscriber());
    }
}
