package ec.grupoa.core.springcafeteria.web.controller;

import ec.grupoa.core.springcafeteria.dto.cliente.ClienteCreateRequest;
import ec.grupoa.core.springcafeteria.dto.cliente.ClienteResponse;
import ec.grupoa.core.springcafeteria.dto.cliente.ClienteUpdateRequest;
import ec.grupoa.core.springcafeteria.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    /* Inyección de dependencia */
    private final ClienteService service;

    public ClienteController(ClienteService service){
        this.service = service;
    }

    /* Crear un cliente */
    @PostMapping
    public ResponseEntity<ClienteResponse> crearCliente(@Valid @RequestBody ClienteCreateRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    /* Obtener un cliente por Id */
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> buscarClientePorId(@PathVariable Long id){
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /* Desactivar cliente */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ClienteResponse> desactivarCliente(@PathVariable Long id){
        return ResponseEntity.ok(service.desactivar(id));
    }

    /* Reactivar cliente */
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<ClienteResponse> reactivarCliente(@PathVariable Long id){
        return ResponseEntity.ok(service.reactivar(id));
    }

    /* Actualizar cliente */
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> actualizarCliente(@PathVariable Long id, @Valid @RequestBody ClienteUpdateRequest request){
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    /* Eliminar cliente */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    /* Estadísticas */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> obtenerEstadisticas(){
        return ResponseEntity.ok(service.obtenerEstadisticas());
    }

    /* Obtener todos los clientes o buscar por nombre paginado */
    @GetMapping
    public ResponseEntity<Page<ClienteResponse>> listarClientes(
            @RequestParam(required = false) String nombre,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        if (nombre != null && !nombre.trim().isEmpty()) {
            return ResponseEntity.ok(service.buscarPorNombre(nombre, pageable));
        }
        return ResponseEntity.ok(service.listarTodos(pageable));
    }
}