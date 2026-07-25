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
}
