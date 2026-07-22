package ec.grupoa.core.springcafeteria.web.controller;

import ec.grupoa.core.springcafeteria.dto.provider.ProveedorCreateRequest;
import ec.grupoa.core.springcafeteria.dto.provider.ProveedorPatchRequest;
import ec.grupoa.core.springcafeteria.dto.provider.ProveedorResponse;
import ec.grupoa.core.springcafeteria.dto.provider.ProveedorUpdateRequest;
import ec.grupoa.core.springcafeteria.service.ProveedorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {

    private final ProveedorService proveedorService;

    @Autowired
    public ProveedorController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @PostMapping
    public ResponseEntity<ProveedorResponse> create(@Valid @RequestBody ProveedorCreateRequest req) {
        ProveedorResponse response = proveedorService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProveedorResponse> update(@PathVariable Long id, @Valid @RequestBody ProveedorUpdateRequest req) {
        ProveedorResponse response = proveedorService.putProveedor(id, req);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProveedorResponse> patch(@PathVariable Long id, @RequestBody ProveedorPatchRequest patch) {
        ProveedorResponse response = proveedorService.patchProveedor(id, patch);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProveedorResponse> getById(@PathVariable Long id) {
        ProveedorResponse response = proveedorService.getById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ProveedorResponse>> listAll() {
        List<ProveedorResponse> response = proveedorService.listAll();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        proveedorService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<ProveedorResponse> reactivate(@PathVariable Long id) {
        proveedorService.reactivate(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        proveedorService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
