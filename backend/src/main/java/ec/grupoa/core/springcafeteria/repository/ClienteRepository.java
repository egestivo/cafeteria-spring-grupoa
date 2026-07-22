package ec.grupoa.core.springcafeteria.repository;

import ec.grupoa.core.springcafeteria.domain.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /* Buscar un cliente por email */
    Optional<Cliente> findByEmail(String email);

    /* Respuesta si existe al menos un registro */
    boolean existsByEmail(String email);

    /* Para las estadísticas: contar activos/inactivos */
    long countByEstado(Boolean estado);

    /* Búsqueda paginada por nombre */
    Page<Cliente> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
}