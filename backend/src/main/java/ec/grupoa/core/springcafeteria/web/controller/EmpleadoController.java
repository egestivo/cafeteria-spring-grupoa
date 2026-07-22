package ec.grupoa.core.springcafeteria.web.controller;

import ec.grupoa.core.springcafeteria.dto.EmpleadoCreateRequest;
import ec.grupoa.core.springcafeteria.dto.EmpleadoResponse;
import ec.grupoa.core.springcafeteria.dto.EmpleadoUpdateRequest;
import ec.grupoa.core.springcafeteria.service.EmpleadoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {

    private final EmpleadoService empleadoService;

    public EmpleadoController(EmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    @PostMapping
    public ResponseEntity<EmpleadoResponse> crear(@Valid @RequestBody EmpleadoCreateRequest request) {
        return new ResponseEntity<>(empleadoService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<EmpleadoResponse>> listarTodos() {
        return ResponseEntity.ok(empleadoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmpleadoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(empleadoService.buscarPorId(id));
    }

    @GetMapping("/rol/{rol}")
    public ResponseEntity<List<EmpleadoResponse>> listarPorRol(@PathVariable String rol) {
        return ResponseEntity.ok(empleadoService.listarPorRol(rol));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<EmpleadoResponse> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(empleadoService.desactivar(id));
    }

    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<EmpleadoResponse> reactivar(@PathVariable Long id) {
        return ResponseEntity.ok(empleadoService.reactivar(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmpleadoResponse> actualizar(@PathVariable Long id, @Valid @RequestBody EmpleadoUpdateRequest request) {
        return ResponseEntity.ok(empleadoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        empleadoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
