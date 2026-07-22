package ec.grupoa.core.springcafeteria.service;

import ec.grupoa.core.springcafeteria.dto.EmpleadoCreateRequest;
import ec.grupoa.core.springcafeteria.dto.EmpleadoResponse;
import ec.grupoa.core.springcafeteria.dto.EmpleadoUpdateRequest;
import java.util.List;

public interface EmpleadoService {

    //Crer un nuevo empleado
    EmpleadoResponse crear(EmpleadoCreateRequest request);

    //Obtener todos los empleados
    List<EmpleadoResponse> listarTodos();

    //Buscar un empleado específico por su ID
    EmpleadoResponse buscarPorId(Long id);

    //Filtrar por rol
    List<EmpleadoResponse> listarPorRol(String rol);

    //Desactivar empleado
    EmpleadoResponse desactivar(Long id);

    //Reactivar empleado
    EmpleadoResponse reactivar(Long id);

    //Actualizar empleado
    EmpleadoResponse actualizar(Long id, EmpleadoUpdateRequest request);

    //Eliminar empleado
    void delete(Long id);
}
