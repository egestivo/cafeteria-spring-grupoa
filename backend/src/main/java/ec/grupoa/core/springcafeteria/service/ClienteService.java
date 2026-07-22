package ec.grupoa.core.springcafeteria.service;

import ec.grupoa.core.springcafeteria.dto.cliente.ClienteCreateRequest;
import ec.grupoa.core.springcafeteria.dto.cliente.ClienteResponse;
import ec.grupoa.core.springcafeteria.dto.cliente.ClienteUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface ClienteService {
    ClienteResponse crear(ClienteCreateRequest request);
    ClienteResponse buscarPorId(Long id);
    ClienteResponse desactivar(Long id);
    ClienteResponse reactivar(Long id);
    ClienteResponse actualizar(Long id, ClienteUpdateRequest request);
    void delete(Long id);
    Map<String, Long> obtenerEstadisticas();

    // Métodos con Paginación
    Page<ClienteResponse> listarTodos(Pageable pageable);
    Page<ClienteResponse> buscarPorNombre(String nombre, Pageable pageable);
}