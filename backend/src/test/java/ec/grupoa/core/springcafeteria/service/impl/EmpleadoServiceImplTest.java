package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Empleado;
import ec.grupoa.core.springcafeteria.dto.EmpleadoCreateRequest;
import ec.grupoa.core.springcafeteria.dto.EmpleadoResponse;
import ec.grupoa.core.springcafeteria.dto.EmpleadoUpdateRequest;
import ec.grupoa.core.springcafeteria.repository.EmpleadoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class EmpleadoServiceImplTest {

    private EmpleadoServiceImpl empleadoService;
    private EmpleadoRepository empleadoRepository;
    private PasswordEncoder passwordEncoder;
    //ARRANGE DE DEPENDENCIAS
    @BeforeEach
    public void setUp() {
        empleadoRepository = Mockito.mock(EmpleadoRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        empleadoService = new EmpleadoServiceImpl(empleadoRepository, passwordEncoder);
    }

    @Test
    void crear_validData_shouldSaveAndReturnResponse() {
        // ARRANGE
        EmpleadoCreateRequest request = new EmpleadoCreateRequest(
                "Juan Perez", "jperez", "jperez@test.com", "CAJERO", "12345");

        System.out.println("---PRUEBA 1 - Crear empleado con datos válidos, guardar y retornar respuesta---");

        Mockito.when(empleadoRepository.existsEmpleadoByUsername(request.getUsername())).thenReturn(false);
        Mockito.when(empleadoRepository.existsEmpleadoByEmail(request.getEmail())).thenReturn(false);
        Mockito.when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword123");

        Mockito.when(empleadoRepository.save(ArgumentMatchers.any(Empleado.class)))
                .thenAnswer(i -> {
                    Empleado emp = i.getArgument(0);
                    emp.setId(1L);
                    return emp;
                });

        ArgumentCaptor<Empleado> captor = ArgumentCaptor.forClass(Empleado.class);

        // ACT
        EmpleadoResponse response = empleadoService.crear(request);

        // ASSERT
        Assertions.assertNotNull(response.getId(), "El id del empleado no debe ser null tras guardar");
        Assertions.assertEquals("Juan Perez", response.getNombre());
        Assertions.assertEquals("CAJERO", response.getRol());
        Assertions.assertTrue(response.getEstado());
        Assertions.assertEquals(LocalDate.now(), response.getFechaIngreso());

        Mockito.verify(empleadoRepository).existsEmpleadoByUsername(request.getUsername());
        Mockito.verify(empleadoRepository).existsEmpleadoByEmail(request.getEmail());
        Mockito.verify(passwordEncoder).encode("12345");

        Mockito.verify(empleadoRepository).save(captor.capture());
        Empleado savedEmpleado = captor.getValue();
        Assertions.assertEquals("encodedPassword123", savedEmpleado.getPassword());
    }

    @Test
    void crear_duplicatedUsername_shouldThrowException_andNotSave() {
        // ARRANGE
        EmpleadoCreateRequest request = new EmpleadoCreateRequest(
                "Juan Perez", "jperez", "jperez@test.com", "CAJERO", "12345");

        System.out.println("---PRUEBA 2 - Crear empleado con username duplicado, lanzar excepción y no guardar---");

        Mockito.when(empleadoRepository.existsEmpleadoByUsername(request.getUsername())).thenReturn(true);

        // ACT + ASSERT
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class,
                () -> empleadoService.crear(request));

        Assertions.assertEquals("El username ya está registrado", ex.getMessage());

        Mockito.verify(passwordEncoder, Mockito.never()).encode(ArgumentMatchers.anyString());
        Mockito.verify(empleadoRepository, Mockito.never()).save(ArgumentMatchers.any(Empleado.class));
    }

    @Test
    void buscarPorId_validId_shouldReturnResponse() {
        // ARRANGE
        Empleado empleado = new Empleado();
        empleado.setId(1L);
        empleado.setUsername("jperez");

        System.out.println("---PRUEBA 3 - Buscar por ID válido debe retornar el mapeo correcto---");

        Mockito.when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));

        // ACT
        EmpleadoResponse response = empleadoService.buscarPorId(1L);

        // ASSERT
        Assertions.assertNotNull(response);
        Assertions.assertEquals(1L, response.getId());
        Assertions.assertEquals("jperez", response.getUsername());
    }

    @Test
    void buscarPorId_empleadoNotFound_shouldThrowException() {
        // ARRANGE
        Long id = 99L;
        Mockito.when(empleadoRepository.findById(id)).thenReturn(Optional.empty());

        System.out.println("---PRUEBA 4 - Buscar por ID que no existe y lanzar excepción---");

        // ACT + ASSERT
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class,
                () -> empleadoService.buscarPorId(id));

        Assertions.assertEquals("Empleado no encontrado", ex.getMessage());
        Mockito.verify(empleadoRepository).findById(id);
    }

    @Test
    void listarTodos_shouldReturnMappedList() {
        // ARRANGE
        Empleado emp1 = new Empleado(); emp1.setId(1L);
        Empleado emp2 = new Empleado(); emp2.setId(2L);

        System.out.println("---PRUEBA 5 - Listar todos los empleados y mapearlos a Response---");

        Mockito.when(empleadoRepository.findAll()).thenReturn(Arrays.asList(emp1, emp2));

        // ACT
        List<EmpleadoResponse> lista = empleadoService.listarTodos();

        // ASSERT
        Assertions.assertNotNull(lista);
        Assertions.assertEquals(2, lista.size());
        Assertions.assertEquals(1L, lista.get(0).getId());
        Assertions.assertEquals(2L, lista.get(1).getId());
    }

    @Test
    void desactivar_shouldUpdateEstadoToFalse_andSave_usingCaptor() {
        // ARRANGE
        Empleado empleado = new Empleado();
        empleado.setId(1L);
        empleado.setEstado(true);

        System.out.println("---PRUEBA 6 - Desactivar empleado, se debe actualizar estado a false, guardar y usar captor---");

        Mockito.when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        Mockito.when(empleadoRepository.save(ArgumentMatchers.any(Empleado.class)))
                .thenAnswer(i -> i.getArguments()[0]);

        ArgumentCaptor<Empleado> captor = ArgumentCaptor.forClass(Empleado.class);

        // ACT
        EmpleadoResponse response = empleadoService.desactivar(1L);

        // ASSERT
        Mockito.verify(empleadoRepository).save(captor.capture());
        Empleado saved = captor.getValue();

        Assertions.assertFalse(saved.getEstado(), "El estado original debe haber cambiado a false");
        Assertions.assertFalse(response.getEstado(), "La respuesta debe reflejar el estado false");
    }

    @Test
    void reactivar_shouldUpdateEstadoToTrue_andSave() {
        // ARRANGE
        Empleado empleado = new Empleado();
        empleado.setId(1L);
        empleado.setEstado(false);

        System.out.println("---PRUEBA 7 - Reactivar empleado, se debe actualizar estado a true y guardar---");

        Mockito.when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado));
        Mockito.when(empleadoRepository.save(ArgumentMatchers.any(Empleado.class)))
                .thenAnswer(i -> i.getArguments()[0]);

        // ACT
        EmpleadoResponse response = empleadoService.reactivar(1L);

        // ASSERT
        Assertions.assertTrue(response.getEstado(), "La respuesta debe reflejar el estado true");
        Assertions.assertTrue(empleado.getEstado(), "El estado del objeto debe haber cambiado a true");
        Mockito.verify(empleadoRepository).save(empleado);
    }

    @Test
    void listarPorRol_withMatches_shouldReturnMappedList() {
        // ARRANGE
        Empleado emp1 = new Empleado(); emp1.setId(10L); emp1.setRol("SUPER_ADMIN");
        Empleado emp2 = new Empleado(); emp2.setId(11L); emp2.setRol("ADMIN_LOCAL");

        System.out.println("---PRUEBA 8 - Listar por rol debe ignorar mayúsculas/minúsculas y mapear correctamente---");

        Mockito.when(empleadoRepository.findByRolContainingIgnoreCase("admin"))
                .thenReturn(Arrays.asList(emp1, emp2));

        // ACT
        List<EmpleadoResponse> resultado = empleadoService.listarPorRol("admin");

        // ASSERT
        Assertions.assertEquals(2, resultado.size());
        Assertions.assertEquals("SUPER_ADMIN", resultado.get(0).getRol());
        Mockito.verify(empleadoRepository).findByRolContainingIgnoreCase("admin");
    }

    @Test
    void delete_shouldSetEstadoFalse_andSave_withoutReturningData() {
        // ARRANGE
        Empleado empleado = new Empleado();
        empleado.setId(5L);
        empleado.setEstado(true);

        System.out.println("---PRUEBA 9 - Delete (borrado lógico) debe cambiar estado a false y guardar---");

        Mockito.when(empleadoRepository.findById(5L)).thenReturn(Optional.of(empleado));
        ArgumentCaptor<Empleado> captor = ArgumentCaptor.forClass(Empleado.class);

        // ACT
        empleadoService.delete(5L);

        // ASSERT
        Mockito.verify(empleadoRepository).save(captor.capture());
        Empleado empleadoEliminado = captor.getValue();
        Assertions.assertFalse(empleadoEliminado.getEstado(), "El estado debió cambiar a false simulando el borrado lógico");
    }

    @Test
    void actualizar_validData_shouldUpdateFieldsAndSave() {
        // ARRANGE
        Empleado empleadoExistente = new Empleado();
        empleadoExistente.setId(2L);
        empleadoExistente.setUsername("olduser");
        empleadoExistente.setEmail("old@test.com");
        empleadoExistente.setPassword("oldHash");

        EmpleadoUpdateRequest request = new EmpleadoUpdateRequest(
                "Nuevo Nombre", "newuser", "new@test.com", "ADMIN", "newPass");

        System.out.println("---PRUEBA 10 - Actualizar empleado con datos válidos, actualizar campos y guardar---");

        Mockito.when(empleadoRepository.findById(2L)).thenReturn(Optional.of(empleadoExistente));
        Mockito.when(empleadoRepository.existsEmpleadoByUsername("newuser")).thenReturn(false);
        Mockito.when(empleadoRepository.existsEmpleadoByEmail("new@test.com")).thenReturn(false);
        Mockito.when(passwordEncoder.encode("newPass")).thenReturn("newHash");

        Mockito.when(empleadoRepository.save(ArgumentMatchers.any(Empleado.class)))
                .thenAnswer(i -> i.getArguments()[0]);

        // ACT
        EmpleadoResponse response = empleadoService.actualizar(2L, request);

        // ASSERT
        Mockito.verify(empleadoRepository).save(empleadoExistente);
        Assertions.assertEquals("Nuevo Nombre", empleadoExistente.getNombre());
        Assertions.assertEquals("newHash", empleadoExistente.getPassword());
        Assertions.assertEquals("Nuevo Nombre", response.getNombre());
    }

    @Test
    void actualizar_passwordVacioONulo_noDebeActualizarPassword_usingCaptor() {
        // ARRANGE
        Empleado empleadoExistente = new Empleado();
        empleadoExistente.setId(3L);
        empleadoExistente.setUsername("admin");
        empleadoExistente.setEmail("admin@test.com");
        empleadoExistente.setPassword("hashOriginal123");

        EmpleadoUpdateRequest request = new EmpleadoUpdateRequest(
                "Admin Modificado", "admin", "admin@test.com", "ADMIN", "");

        System.out.println("---PRUEBA 11 - Actualizar empleado sin enviar clave no debe sobreescribir el password actual---");

        Mockito.when(empleadoRepository.findById(3L)).thenReturn(Optional.of(empleadoExistente));
        Mockito.when(empleadoRepository.save(ArgumentMatchers.any(Empleado.class)))
                .thenAnswer(i -> i.getArguments()[0]);

        ArgumentCaptor<Empleado> captor = ArgumentCaptor.forClass(Empleado.class);

        // ACT
        EmpleadoResponse response = empleadoService.actualizar(3L, request);

        // ASSERT
        Mockito.verify(passwordEncoder, Mockito.never()).encode(ArgumentMatchers.anyString());

        Mockito.verify(empleadoRepository).save(captor.capture());
        Empleado savedEmpleado = captor.getValue();

        Assertions.assertEquals("hashOriginal123", savedEmpleado.getPassword(), "El password no debió cambiar");
        Assertions.assertEquals("Admin Modificado", response.getNombre());
    }

    @Test
    void actualizar_emailYaPerteneceAOtro_shouldThrowException_andNotSave() {
        // ARRANGE
        Empleado empleadoOriginal = new Empleado();
        empleadoOriginal.setId(4L);
        empleadoOriginal.setUsername("user4");
        empleadoOriginal.setEmail("original@test.com");

        EmpleadoUpdateRequest request = new EmpleadoUpdateRequest(
                "Nombre", "user4", "ocupado@test.com", "CAJERO", null);

        System.out.println("---PRUEBA 12 - Actualizar intentando usar un email de otro usuario debe lanzar excepción---");

        Mockito.when(empleadoRepository.findById(4L)).thenReturn(Optional.of(empleadoOriginal));
        Mockito.when(empleadoRepository.existsEmpleadoByEmail("ocupado@test.com")).thenReturn(true);

        // ACT + ASSERT
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class,
                () -> empleadoService.actualizar(4L, request));

        Assertions.assertEquals("El email ya está registrado por otro empleado", ex.getMessage());
        Mockito.verify(empleadoRepository, Mockito.never()).save(ArgumentMatchers.any(Empleado.class));
    }
}