package ec.grupoa.core.springcafeteria.repository;

import ec.grupoa.core.springcafeteria.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByClienteId(Long clienteId);
    List<Pedido> findByEmpleadoId(Long empleadoId);
    List<Pedido> findByEstado(Boolean estado);
    Optional<Pedido> findByClienteIdAndEstado(Long clienteId, Boolean estado);
}
