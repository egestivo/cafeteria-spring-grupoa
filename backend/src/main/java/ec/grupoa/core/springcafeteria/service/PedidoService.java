package ec.grupoa.core.springcafeteria.service;

import ec.grupoa.core.springcafeteria.dto.DetallePedidoRequest;
import ec.grupoa.core.springcafeteria.dto.DetallePedidoResponse;
import ec.grupoa.core.springcafeteria.dto.PedidoRequest;
import ec.grupoa.core.springcafeteria.dto.PedidoResponse;

import java.util.List;

public interface PedidoService {
    PedidoResponse create(PedidoRequest request);
    PedidoResponse getById(Long id);
    List<PedidoResponse> list();
    List<PedidoResponse> listByClienteId(Long clienteId);
    List<PedidoResponse> listByEmpleadoId(Long empleadoId);
    List<PedidoResponse> listByEstado(Boolean estado);
    PedidoResponse updateEstado(Long id, Boolean estado);
    void delete(Long id);

    DetallePedidoResponse addDetalle(Long pedidoId, DetallePedidoRequest request);
    List<DetallePedidoResponse> getDetallesByPedidoId(Long pedidoId);
    void deleteDetalle(Long detalleId);
}
