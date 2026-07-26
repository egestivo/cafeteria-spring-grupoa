package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Cliente;
import ec.grupoa.core.springcafeteria.dto.cliente.ClienteCreateRequest;
import ec.grupoa.core.springcafeteria.dto.cliente.ClienteResponse;
import ec.grupoa.core.springcafeteria.dto.cliente.ClienteUpdateRequest;
import ec.grupoa.core.springcafeteria.repository.ClienteRepository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

/**
 * CLASE DE PRUEBAS UNITARIAS: ClienteService
 *
 * ARQUITECTURA DE PRUEBAS AISLADAS:
 * - Usamos Mocks (Mockito) para reemplazar la dependencia real: ClienteRepository
 * - Testeamos SOLO la lógica de ClienteServiceImpl sin efectos secundarios (BD)
 * - Patrón AAA: Arrange (preparar) -> Act (ejecutar) -> Assert (verificar)
 */
public class ClienteServiceImplTest {

    // ========== SETUP DE MOCKS ==========
    /**
     * @Mock: Simulacro de la dependencia real
     * - clienteRepository: No accede a BD real, retorna valores simulados
     *
     * ¿Por qué Mocks? Para aislar ClienteServiceImpl del resto del sistema:
     * - Rápido: No espera respuestas reales de BD
     * - Controlable: Simulamos escenarios específicos (email duplicado, no encontrado)
     * - Verificable: Podemos confirmar que se llamó (o no) correctamente
     */
    private ClienteRepository clienteRepository;

    // Clase real a probar (sin Mocks)
    private ClienteServiceImpl clienteService;

    /**
     * @BeforeEach: Se ejecuta ANTES de CADA método @Test
     * Propósito: Garantizar estado limpio y consistente en cada prueba
     */
    @BeforeEach
    void setUp() {
        // 1️⃣ Crear instancia de Mock
        clienteRepository = Mockito.mock(ClienteRepository.class);

        // 2️⃣ Inyectar el Mock en la clase real
        clienteService = new ClienteServiceImpl(clienteRepository);
    }

    /**
     * PRUEBA DEL CASO EXITOSO: Cliente válido con email disponible
     *
     * Propósito: Verificar que el cliente se crea, persiste ACTIVO y se devuelve correctamente
     * Escenario: Email NO registrado todavía
     */
    @Test
    void crear_datosValidos_shouldSaveAndReturnClienteActivo() {

        // ═══════════════════════════════════════════════════════════════
        // ARRANGE: Preparar el contexto y simular comportamientos
        // ═══════════════════════════════════════════════════════════════
        ClienteCreateRequest request = new ClienteCreateRequest();
        request.setNombre("Ana Torres");
        request.setEmail("ana@example.com");

        // Simulación: el email NO está registrado
        Mockito.when(clienteRepository.existsByEmail("ana@example.com"))
                .thenReturn(false);

        // Simulación: save() retorna el mismo Cliente que recibió (con ID)
        Mockito.when(clienteRepository.save(Mockito.any(Cliente.class)))
                .thenAnswer(invocation -> {
                    Cliente c = invocation.getArgument(0);
                    c.setId(1L);
                    return c;
                });

        // ═══════════════════════════════════════════════════════════════
        // ACT: Ejecutar la lógica a probar
        // ═══════════════════════════════════════════════════════════════
        ClienteResponse response = clienteService.crear(request);

        // ═══════════════════════════════════════════════════════════════
        // ASSERT: Verificar resultados y comportamiento
        // ═══════════════════════════════════════════════════════════════

        // Verificar el resultado retornado (afirmaciones sobre el estado)
        Assertions.assertNotNull(response.getId(),
                "El id del cliente creado no debe ser null");
        Assertions.assertEquals("ana@example.com", response.getEmail(),
                "El email debe coincidir con el request");
        Assertions.assertTrue(response.getEstado(),
                "Un cliente recién creado debe quedar ACTIVO");

        // ASSERT INTERACCIONES: Verificar que se usó correctamente el Mock
        Mockito.verify(clienteRepository).existsByEmail("ana@example.com");
        Mockito.verify(clienteRepository).save(Mockito.any(Cliente.class));
    }

    /**
     * PRUEBA DE REGLA DE NEGOCIO: Email ya registrado
     *
     * Propósito: Verificar que NO se puede crear un cliente con un email duplicado
     * Escenario: existsByEmail() retorna true
     */
    @Test
    void crear_emailYaRegistrado_shouldThrowException_andNotSave() {

        // ARRANGE
        ClienteCreateRequest request = new ClienteCreateRequest();
        request.setNombre("Juan Perez");
        request.setEmail("juan@example.com");

        // Simular que el email YA existe
        Mockito.when(clienteRepository.existsByEmail("juan@example.com"))
                .thenReturn(true);

        // ACT + ASSERT
        /**
         * assertThrows(...): Verificar que se lanza una excepción específica
         * Aquí usamos ResponseStatusException porque el servicio no define
         * excepciones propias, sino que usa las nativas de Spring (409 Conflict)
         */
        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> clienteService.crear(request),
                "Debe lanzar ResponseStatusException por email duplicado"
        );

        Assertions.assertEquals(409, ex.getStatusCode().value(),
                "El código de estado debe ser 409 CONFLICT");

        // ASSERT INTERACCIONES: NO debe haberse guardado nada
        Mockito.verify(clienteRepository, Mockito.never()).save(Mockito.any());
    }

    /**
     * PRUEBA DE VALIDACIÓN: Cliente inexistente
     *
     * Propósito: Verificar que operar sobre un id que no existe lanza 404
     * Escenario: findById() retorna Optional.empty()
     */
    @Test
    void buscarPorId_idInexistente_shouldThrowException() {

        // ARRANGE
        Mockito.when(clienteRepository.findById(99L))
                .thenReturn(Optional.empty());

        // ACT + ASSERT
        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> clienteService.buscarPorId(99L),
                "Debe lanzar ResponseStatusException si el cliente no existe"
        );

        Assertions.assertEquals(404, ex.getStatusCode().value(),
                "El código de estado debe ser 404 NOT FOUND");
    }

    /**
     * PRUEBA DE REGLA DE NEGOCIO: Actualizar con email de OTRO cliente
     *
     * Propósito: Verificar que no se puede "robar" el email de otro cliente al actualizar
     * Escenario: findByEmail() encuentra el email pero pertenece a un id distinto
     */
    @Test
    void actualizar_emailDeOtroCliente_shouldThrowException_andNotSave() {

        // ARRANGE
        Cliente clienteActual = new Cliente();
        clienteActual.setId(1L);
        clienteActual.setNombre("Pedro Ruiz");
        clienteActual.setEmail("pedro@example.com");
        clienteActual.setEstado(true);

        Cliente otroCliente = new Cliente();
        otroCliente.setId(2L);
        otroCliente.setEmail("duplicado@example.com");
        otroCliente.setEstado(true);

        ClienteUpdateRequest request = new ClienteUpdateRequest();
        request.setNombre("Pedro Ruiz");
        request.setEmail("duplicado@example.com");

        Mockito.when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(clienteActual));
        Mockito.when(clienteRepository.findByEmail("duplicado@example.com"))
                .thenReturn(Optional.of(otroCliente));

        // ACT + ASSERT
        ResponseStatusException ex = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> clienteService.actualizar(1L, request),
                "Debe lanzar ResponseStatusException si el email pertenece a otro cliente"
        );

        Assertions.assertEquals(409, ex.getStatusCode().value());

        // No debe guardarse el cambio
        Mockito.verify(clienteRepository, Mockito.never()).save(Mockito.any());
    }

    /**
     * PRUEBA DE CAPTURA DE ARGUMENTOS: ArgumentCaptor
     *
     * Propósito: Inspeccionar INTERNAMENTE qué datos se pasaron a save()
     * Escenario: Verificar que el Cliente se creó con nombre, email y estado CORRECTOS
     */
    @Test
    void crear_shouldSaveClienteWithCorrectData_usingArgumentCaptor() {

        // ARRANGE
        ClienteCreateRequest request = new ClienteCreateRequest();
        request.setNombre("Sofia Cruz");
        request.setEmail("sofia@example.com");

        Mockito.when(clienteRepository.existsByEmail("sofia@example.com"))
                .thenReturn(false);
        Mockito.when(clienteRepository.save(ArgumentMatchers.any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ArgumentCaptor<Cliente> clienteCaptor = ArgumentCaptor.forClass(Cliente.class);

        // ACT
        clienteService.crear(request);

        // ASSERT: Capturar el objeto guardado
        Mockito.verify(clienteRepository).save(clienteCaptor.capture());
        Cliente clienteGuardado = clienteCaptor.getValue();

        Assertions.assertEquals("Sofia Cruz", clienteGuardado.getNombre(),
                "El nombre guardado debe coincidir con el request");
        Assertions.assertEquals("sofia@example.com", clienteGuardado.getEmail(),
                "El email guardado debe coincidir con el request");
        Assertions.assertTrue(clienteGuardado.getEstado(),
                "El cliente debe guardarse como ACTIVO");
    }

    /**
     * PRUEBA DE COMPORTAMIENTO: delete() no borra, hace BAJA LÓGICA
     *
     * Propósito: Verificar que delete() guarda el cliente con estado=false
     * en lugar de eliminarlo físicamente de la base de datos
     */
    @Test
    void delete_clienteExistente_shouldDeactivate_insteadOfDeleting() {

        // ARRANGE
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("Carlos Vera");
        cliente.setEmail("carlos@example.com");
        cliente.setEstado(true);

        Mockito.when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente));
        Mockito.when(clienteRepository.save(Mockito.any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ArgumentCaptor<Cliente> clienteCaptor = ArgumentCaptor.forClass(Cliente.class);

        // ACT
        clienteService.delete(1L);

        // ASSERT
        Mockito.verify(clienteRepository).save(clienteCaptor.capture());
        Assertions.assertFalse(clienteCaptor.getValue().getEstado(),
                "delete() debe dejar el estado en false (baja lógica), no borrar el registro");

        Mockito.verify(clienteRepository, Mockito.never()).deleteById(Mockito.anyLong());
        Mockito.verify(clienteRepository, Mockito.never()).delete(Mockito.any());
    }
}