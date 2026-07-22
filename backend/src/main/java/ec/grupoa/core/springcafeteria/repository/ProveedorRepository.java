package ec.grupoa.core.springcafeteria.repository;

import ec.grupoa.core.springcafeteria.domain.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    List<Proveedor> findAllByEstadoTrue();

    Optional<Proveedor> findByIdAndEstadoTrue(Long id);

    List<Proveedor> findByNombreEmpresaContainingIgnoreCaseAndEstadoTrue(String nombre);
}
