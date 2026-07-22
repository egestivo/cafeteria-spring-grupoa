package ec.grupoa.core.springcafeteria.repository;

import ec.grupoa.core.springcafeteria.domain.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findAllByEstadoTrue();

    Optional<Producto> findByIdAndEstadoTrue(Long id);

    List<Producto> findByProveedorIdAndEstadoTrue(Long proveedorId);

    List<Producto> findByNombreContainingIgnoreCaseAndEstadoTrue(String nombre);
}