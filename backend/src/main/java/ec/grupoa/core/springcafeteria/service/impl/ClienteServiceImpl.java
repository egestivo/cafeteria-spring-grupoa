package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Cliente;
import ec.grupoa.core.springcafeteria.dto.cliente.ClienteCreateRequest;
import ec.grupoa.core.springcafeteria.dto.cliente.ClienteResponse;
import ec.grupoa.core.springcafeteria.dto.cliente.ClienteUpdateRequest;
import ec.grupoa.core.springcafeteria.repository.ClienteRepository;
import ec.grupoa.core.springcafeteria.service.ClienteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository repo;

    public ClienteServiceImpl(ClienteRepository repo){
        this.repo = repo;
    }

    @Override
    public ClienteResponse crear(ClienteCreateRequest request) {
        if(repo.existsByEmail(request.getEmail())){
            // Usamos la excepción nativa de Spring para el error 409 (Conflict)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }

        Cliente c = new Cliente();
        c.setNombre(request.getNombre());
        c.setEmail(request.getEmail());

        c.setEstado(true);

        return mapearAResponse(repo.save(c));
    }

    @Override
    public ClienteResponse buscarPorId(Long id) {
        Cliente c = repo.findById(id)
                // Usamos la excepción nativa de Spring para el error 404 (Not Found)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
        return mapearAResponse(c);
    }

    @Override
    public ClienteResponse desactivar(Long id) {
        Cliente c = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
        c.setEstado(false);
        return mapearAResponse(repo.save(c));
    }

    @Override
    public ClienteResponse reactivar(Long id){
        Cliente c = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
        c.setEstado(true);
        return mapearAResponse(repo.save(c));
    }

    @Override
    public ClienteResponse actualizar(Long id, ClienteUpdateRequest request) {
        Cliente c = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));

        Optional<Cliente> existente = repo.findByEmail(request.getEmail());
        if(existente.isPresent() && !existente.get().getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado por otro cliente");
        }

        c.setNombre(request.getNombre());
        c.setEmail(request.getEmail());

        return mapearAResponse(repo.save(c));
    }

    @Override
    public Map<String, Long> obtenerEstadisticas() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", repo.count());
        stats.put("activos", repo.countByEstado(true));
        stats.put("inactivos", repo.countByEstado(false));
        return stats;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Cliente c = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
        c.setEstado(false);
        repo.save(c);
    }

    @Override
    public Page<ClienteResponse> listarTodos(Pageable pageable) {
        return repo.findAll(pageable).map(this::mapearAResponse);
    }

    @Override
    public Page<ClienteResponse> buscarPorNombre(String nombre, Pageable pageable) {
        return repo.findByNombreContainingIgnoreCase(nombre, pageable).map(this::mapearAResponse);
    }

    private ClienteResponse mapearAResponse(Cliente c){
        ClienteResponse r = new ClienteResponse();
        r.setId(c.getId());
        r.setNombre(c.getNombre());
        r.setEmail(c.getEmail());
        r.setEstado(c.getEstado());
        r.setPuntosFidelidad(c.getPuntosFidelidad());
        return r;
    }

    private String generarUsernameUnico(String email) {
        // Extraer parte del email antes de @
        String baseName = email.substring(0, email.indexOf("@")).toLowerCase();
        // Usar un prefijo "cli_" y un sufijo aleatorio corto para asegurar unicidad
        String username = "cli_" + baseName + "_" + UUID.randomUUID().toString().substring(0, 8);
        return username;
    }
}