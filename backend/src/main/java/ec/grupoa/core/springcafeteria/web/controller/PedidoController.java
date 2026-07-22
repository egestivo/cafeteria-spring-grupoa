package ec.grupoa.core.springcafeteria.web.controller;

import ec.grupoa.core.springcafeteria.dto.DetallePedidoRequest;
import ec.grupoa.core.springcafeteria.dto.DetallePedidoResponse;
import ec.grupoa.core.springcafeteria.dto.PedidoRequest;
import ec.grupoa.core.springcafeteria.dto.PedidoResponse;
import ec.grupoa.core.springcafeteria.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> create(@Valid @RequestBody PedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> list() {
        return ResponseEntity.ok(pedidoService.list());
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<PedidoResponse>> listByClienteId(@PathVariable Long clienteId) {
        return ResponseEntity.ok(pedidoService.listByClienteId(clienteId));
    }

    @GetMapping("/empleado/{empleadoId}")
    public ResponseEntity<List<PedidoResponse>> listByEmpleadoId(@PathVariable Long empleadoId) {
        return ResponseEntity.ok(pedidoService.listByEmpleadoId(empleadoId));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PedidoResponse>> listByEstado(@PathVariable Boolean estado) {
        return ResponseEntity.ok(pedidoService.listByEstado(estado));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<PedidoResponse> updateEstado(
            @PathVariable Long id,
            @RequestParam Boolean estado) {
        return ResponseEntity.ok(pedidoService.updateEstado(id, estado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pedidoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{pedidoId}/detalles")
    public ResponseEntity<DetallePedidoResponse> addDetalle(
            @PathVariable Long pedidoId,
            @Valid @RequestBody DetallePedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.addDetalle(pedidoId, request));
    }

    @GetMapping("/{pedidoId}/detalles")
    public ResponseEntity<List<DetallePedidoResponse>> getDetalles(@PathVariable Long pedidoId) {
        return ResponseEntity.ok(pedidoService.getDetallesByPedidoId(pedidoId));
    }

    @DeleteMapping("/detalles/{detalleId}")
    public ResponseEntity<Void> deleteDetalle(@PathVariable Long detalleId) {
        pedidoService.deleteDetalle(detalleId);
        return ResponseEntity.noContent().build();
    }
}
