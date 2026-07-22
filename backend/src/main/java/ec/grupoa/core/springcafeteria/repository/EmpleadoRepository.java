package ec.grupoa.core.springcafeteria.repository;

import ec.grupoa.core.springcafeteria.domain.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {
    //Buscar empleado por username
    Optional<Empleado> findEmpleadoByUsername(String username);

    //Verificar si existe el username
    boolean existsEmpleadoByUsername(String username);

    //Buscar empleado por email (mantener para compatibilidad)
    Optional<Empleado> findEmpleadoByEmail(String email);

    //Verificar si existe el email (mantener para compatibilidad)
    boolean existsEmpleadoByEmail(String email);

    //Listar por rol
    List<Empleado> findByRolContainingIgnoreCase(String rol);

    //Listar únicamente los activos
    List<Empleado> findEmpleadoByEstadoTrue();

}
