package ec.grupoa.core.springcafeteria.web.controller;

import ec.grupoa.core.springcafeteria.dto.PedidoResponse;
import ec.grupoa.core.springcafeteria.repository.PedidoStreamRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoReactiveController {

    private final PedidoStreamRepository pedidoStreamRepository;

    public PedidoReactiveController(PedidoStreamRepository pedidoStreamRepository) {
        this.pedidoStreamRepository = pedidoStreamRepository;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamPedidos() {
        return pedidoStreamRepository.createEmitter();
    }

    @PostMapping("/simular-error")
    public ResponseEntity<String> simularError() {
        PedidoResponse pedido = new PedidoResponse();
        pedido.setId(999L);
        pedido.setTotal(new BigDecimal("25.00"));
        pedido.setMetodoPago("EFECTIVO");
        pedido.setEstado(true);
        pedidoStreamRepository.emitirNuevoPedido(pedido);
        System.out.println("[SIMULACIÓN] Pedido sospechoso > $20.00 emitido al pipeline (ID: 999, Total: $25.00)");
        return ResponseEntity.ok("Error simulado: pedido sospechoso > $20.00 emitido al pipeline");
    }
}
