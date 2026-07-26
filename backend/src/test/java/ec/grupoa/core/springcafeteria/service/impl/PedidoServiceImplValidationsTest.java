package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Cliente;
import ec.grupoa.core.springcafeteria.domain.DetallePedido;
import ec.grupoa.core.springcafeteria.domain.Empleado;
import ec.grupoa.core.springcafeteria.domain.Pedido;
import ec.grupoa.core.springcafeteria.domain.Producto;
import ec.grupoa.core.springcafeteria.dto.DetallePedidoRequest;
import ec.grupoa.core.springcafeteria.dto.PedidoRequest;
import ec.grupoa.core.springcafeteria.repository.ClienteRepository;
import ec.grupoa.core.springcafeteria.repository.DetallePedidoRepository;
import ec.grupoa.core.springcafeteria.repository.EmpleadoRepository;
import ec.grupoa.core.springcafeteria.repository.PedidoRepository;
import ec.grupoa.core.springcafeteria.repository.PedidoStreamRepository;
import ec.grupoa.core.springcafeteria.repository.ProductoRepository;
import ec.grupoa.core.springcafeteria.web.advice.InactiveResourceException;
import ec.grupoa.core.springcafeteria.web.advice.NotFoundException;
import ec.grupoa.core.springcafeteria.web.advice.PedidoClosedException;
import ec.grupoa.core.springcafeteria.web.advice.StockInsuffientException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PedidoService - Validaciones de Negocio")
class PedidoServiceImplValidationsTest {

    private PedidoServiceImpl pedidoService;

    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private DetallePedidoRepository detallePedidoRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private EmpleadoRepository empleadoRepository;
    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private PedidoStreamRepository pedidoStreamRepository;

    @BeforeEach
    void setUp() {
        pedidoService = new PedidoServiceImpl(
                pedidoRepository,
                clienteRepository,
                empleadoRepository,
                productoRepository,
                detallePedidoRepository,
                pedidoStreamRepository
        );
    }

    // ================== TESTS: VALIDACIÓN DE CLIENTE/EMPLEADO ACTIVOS ==================

    @Test
    @DisplayName("Crear pedido con cliente INACTIVO debe lanzar InactiveResourceException")
    void testCreatePedidoWithInactiveClientThrowsException() {
        // Setup
        Cliente clienteInactivo = new Cliente();
        clienteInactivo.setId(1L);
        clienteInactivo.setEstado(false);  // Cliente inactivo

        PedidoRequest request = new PedidoRequest();
        request.setClienteId(1L);
        request.setEmpleadoId(1L);
        request.setMetodoPago("EFECTIVO");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteInactivo));

        // Execute & Assert
        assertThrows(InactiveResourceException.class, () -> pedidoService.create(request));

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Crear pedido con empleado INACTIVO debe lanzar InactiveResourceException")
    void testCreatePedidoWithInactiveEmpleadoThrowsException() {
        // Setup
        Cliente clienteActivo = new Cliente();
        clienteActivo.setId(1L);
        clienteActivo.setEstado(true);

        Empleado empleadoInactivo = new Empleado();
        empleadoInactivo.setId(1L);
        empleadoInactivo.setEstado(false);  // Empleado inactivo

        PedidoRequest request = new PedidoRequest();
        request.setClienteId(1L);
        request.setEmpleadoId(1L);
        request.setMetodoPago("TARJETA");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteActivo));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleadoInactivo));

        // Execute & Assert
        assertThrows(InactiveResourceException.class, () -> pedidoService.create(request));

        verify(pedidoRepository, never()).save(any());
    }

    // ================== TESTS: VALIDACIÓN DE STOCK ==================

    @Test
    @DisplayName("Agregar detalle con STOCK INSUFICIENTE debe lanzar IllegalArgumentException")
    void testAddDetalleWithInsufficientStockThrowsException() {
        // Setup
        Pedido pedidoActivo = new Pedido();
        pedidoActivo.setId(1L);
        pedidoActivo.setEstado(true);

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Café Minerva");
        producto.setStock(10);  // Solo 10 en stock
        producto.setEstado(true);

        DetallePedidoRequest request = new DetallePedidoRequest();
        request.setProductoId(1L);
        request.setCantidad(15);  // Pero solicita 15
        request.setPrecioUnitario(BigDecimal.valueOf(5.00));

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoActivo));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        // Execute & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                pedidoService.addDetalle(1L, request));

        assertTrue(ex.getMessage().contains("Stock insuficiente"));

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Agregar detalle con stock SUFICIENTE y DESCUENTO correcto")
    void testAddDetalleWithSufficientStockAndCorrectDiscount() {
        // Setup
        Pedido pedidoActivo = new Pedido();
        pedidoActivo.setId(1L);
        pedidoActivo.setEstado(true);
        pedidoActivo.setTotal(BigDecimal.ZERO);

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Café Minerva");
        producto.setStock(20);
        producto.setPrecio(5.00);
        producto.setEstado(true);

        DetallePedidoRequest request = new DetallePedidoRequest();
        request.setProductoId(1L);
        request.setCantidad(5);  // Solicita 5, hay 20
        request.setPrecioUnitario(BigDecimal.valueOf(5.00));

        DetallePedido detalleSaved = new DetallePedido();
        detalleSaved.setId(1L);
        detalleSaved.setPedido(pedidoActivo);
        detalleSaved.setProducto(producto);
        detalleSaved.setCantidad(5);
        detalleSaved.setPrecioUnitario(BigDecimal.valueOf(5.00));

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoActivo));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(detallePedidoRepository.save(any())).thenReturn(detalleSaved);
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(pedidoActivo);

        // Execute
        var response = pedidoService.addDetalle(1L, request);

        // Assert - Verificar descuento de stock
        assertEquals(5, response.getCantidad());

        // Capturar la llamada a productoRepository.save() y verificar
        var captor = org.mockito.ArgumentCaptor.forClass(Producto.class);
        verify(productoRepository).save(captor.capture());
        Producto productoGuardado = captor.getValue();
        assertEquals(15, productoGuardado.getStock());  // 20 - 5 = 15
    }


    @Test
    @DisplayName("Agregar detalle con producto INACTIVO debe lanzar InactiveResourceException")
    void testAddDetalleWithInactiveProductThrowsException() {
        // Setup
        Pedido pedidoActivo = new Pedido();
        pedidoActivo.setId(1L);
        pedidoActivo.setEstado(true);

        Producto productoInactivo = new Producto();
        productoInactivo.setId(1L);
        productoInactivo.setNombre("Café Viejo");
        productoInactivo.setStock(100);
        productoInactivo.setEstado(false);  // Producto inactivo

        DetallePedidoRequest request = new DetallePedidoRequest();
        request.setProductoId(1L);
        request.setCantidad(5);
        request.setPrecioUnitario(BigDecimal.valueOf(5.00));

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoActivo));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoInactivo));

        // Execute & Assert
        assertThrows(InactiveResourceException.class, () -> pedidoService.addDetalle(1L, request));

        verify(productoRepository, never()).save(any());
    }

    // ================== TESTS: DEVOLUCIÓN DE STOCK AL BORRAR DETALLE ==================

    @Test
    @DisplayName("Borrar detalle debe DEVOLVER el stock correctamente")
    void testDeleteDetalleReturnsStockCorrectly() {
        // Setup
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Café Minerva");
        producto.setStock(15);  // Ahora quedan 15 (después del descuento)

        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setTotal(BigDecimal.valueOf(25.00));

        DetallePedido detalle = new DetallePedido();
        detalle.setId(1L);
        detalle.setPedido(pedido);
        detalle.setProducto(producto);
        detalle.setCantidad(5);  // Se devuelven 5
        detalle.setPrecioUnitario(BigDecimal.valueOf(5.00));

        when(detallePedidoRepository.findById(1L)).thenReturn(Optional.of(detalle));
        when(detallePedidoRepository.findByPedidoId(1L)).thenReturn(new ArrayList<>());

        // Execute
        pedidoService.deleteDetalle(1L);

        // Assert - Verificar devolución de stock
        var captor = org.mockito.ArgumentCaptor.forClass(Producto.class);
        verify(productoRepository).save(captor.capture());
        Producto productoGuardado = captor.getValue();
        assertEquals(20, productoGuardado.getStock());  // 15 + 5 = 20

        verify(detallePedidoRepository).delete(detalle);
    }

    // ================== TESTS: VALIDACIÓN DE EXISTENCIA (NotFoundException) ==================

    @Test
    @DisplayName("Crear pedido con cliente NO ENCONTRADO debe lanzar NotFoundException")
    void testCreatePedidoWithClienteNotFoundThrowsException() {
        // Setup
        PedidoRequest request = new PedidoRequest();
        request.setClienteId(999L);
        request.setEmpleadoId(1L);
        request.setMetodoPago("EFECTIVO");

        when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

        // Execute & Assert
        assertThrows(NotFoundException.class, () -> pedidoService.create(request));

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Crear pedido con empleado NO ENCONTRADO debe lanzar NotFoundException")
    void testCreatePedidoWithEmpleadoNotFoundThrowsException() {
        // Setup
        Cliente clienteActivo = new Cliente();
        clienteActivo.setId(1L);
        clienteActivo.setEstado(true);

        PedidoRequest request = new PedidoRequest();
        request.setClienteId(1L);
        request.setEmpleadoId(999L);
        request.setMetodoPago("TARJETA");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteActivo));
        when(empleadoRepository.findById(999L)).thenReturn(Optional.empty());

        // Execute & Assert
        assertThrows(NotFoundException.class, () -> pedidoService.create(request));

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Agregar detalle con producto NO ENCONTRADO debe lanzar NotFoundException")
    void testAddDetalleWithProductoNotFoundThrowsException() {
        // Setup
        Pedido pedidoActivo = new Pedido();
        pedidoActivo.setId(1L);
        pedidoActivo.setEstado(true);

        DetallePedidoRequest request = new DetallePedidoRequest();
        request.setProductoId(999L);
        request.setCantidad(5);
        request.setPrecioUnitario(BigDecimal.valueOf(5.00));

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoActivo));
        when(productoRepository.findById(999L)).thenReturn(Optional.empty());

        // Execute & Assert
        assertThrows(NotFoundException.class, () -> pedidoService.addDetalle(1L, request));

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Agregar detalle a pedido NO ENCONTRADO debe lanzar NotFoundException")
    void testAddDetalleToPedidoNotFoundThrowsException() {
        // Setup
        DetallePedidoRequest request = new DetallePedidoRequest();
        request.setProductoId(1L);
        request.setCantidad(5);
        request.setPrecioUnitario(BigDecimal.valueOf(5.00));

        when(pedidoRepository.findById(999L)).thenReturn(Optional.empty());

        // Execute & Assert
        assertThrows(NotFoundException.class, () -> pedidoService.addDetalle(999L, request));

        verify(productoRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Borrar detalle NO ENCONTRADO debe lanzar NotFoundException")
    void testDeleteDetalleNotFoundThrowsException() {
        // Setup
        when(detallePedidoRepository.findById(999L)).thenReturn(Optional.empty());

        // Execute & Assert
        assertThrows(NotFoundException.class, () -> pedidoService.deleteDetalle(999L));

        verify(productoRepository, never()).save(any());
        verify(detallePedidoRepository, never()).delete(any());
    }

    // ================== TESTS: CASOS POSITIVOS (Happy Path) ==================

    @Test
    @DisplayName("Crear pedido EXITOSO con detalles y calcular total correcto")
    void testCreatePedidoSuccessfullyWithCorrectTotal() {
        // Setup
        Cliente clienteActivo = new Cliente();
        clienteActivo.setId(1L);
        clienteActivo.setEstado(true);

        Empleado empleadoActivo = new Empleado();
        empleadoActivo.setId(1L);
        empleadoActivo.setEstado(true);

        Producto producto1 = new Producto();
        producto1.setId(1L);
        producto1.setNombre("Café Americano");
        producto1.setStock(50);
        producto1.setPrecio(3.50);
        producto1.setEstado(true);

        Producto producto2 = new Producto();
        producto2.setId(2L);
        producto2.setNombre("Croissant");
        producto2.setStock(30);
        producto2.setPrecio(2.00);
        producto2.setEstado(true);

        DetallePedidoRequest detalle1 = new DetallePedidoRequest();
        detalle1.setProductoId(1L);
        detalle1.setCantidad(2);
        detalle1.setPrecioUnitario(BigDecimal.valueOf(3.50));

        DetallePedidoRequest detalle2 = new DetallePedidoRequest();
        detalle2.setProductoId(2L);
        detalle2.setCantidad(1);
        detalle2.setPrecioUnitario(BigDecimal.valueOf(2.00));

        PedidoRequest request = new PedidoRequest();
        request.setClienteId(1L);
        request.setEmpleadoId(1L);
        request.setMetodoPago("EFECTIVO");
        request.setDetalles(List.of(detalle1, detalle2));

        Pedido pedidoSaved = new Pedido();
        pedidoSaved.setId(1L);
        pedidoSaved.setCliente(clienteActivo);
        pedidoSaved.setEmpleado(empleadoActivo);
        pedidoSaved.setMetodoPago("EFECTIVO");
        pedidoSaved.setEstado(true);
        pedidoSaved.setTotal(BigDecimal.ZERO);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteActivo));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleadoActivo));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto1));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(producto2));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> {
            Pedido p = invocation.getArgument(0);
            if (p.getId() == null) {
                p.setId(1L);
            }
            return p;
        });
        when(detallePedidoRepository.save(any(DetallePedido.class))).thenReturn(new DetallePedido());
        when(detallePedidoRepository.findByPedidoId(1L)).thenReturn(new ArrayList<>());

        // Execute
        var response = pedidoService.create(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        // El total se calcula como suma de subtotales: 2*3.50 + 1*2.00 = 9.00
        assertTrue(response.getTotal().compareTo(BigDecimal.valueOf(8.99)) > 0);
        assertTrue(response.getTotal().compareTo(BigDecimal.valueOf(9.01)) < 0);

        // Verificar que se guardó el pedido
        verify(pedidoRepository, times(2)).save(any(Pedido.class));

        // Verificar que se descontó el stock
        var captorProducto = org.mockito.ArgumentCaptor.forClass(Producto.class);
        verify(productoRepository, times(2)).save(captorProducto.capture());
        List<Producto> productosGuardados = captorProducto.getAllValues();
        assertEquals(48, productosGuardados.get(0).getStock()); // 50 - 2 = 48
        assertEquals(29, productosGuardados.get(1).getStock()); // 30 - 1 = 29

        // Verificar que se emitió el evento
        verify(pedidoStreamRepository).emitirNuevoPedido(any());
    }

    @Test
    @DisplayName("Obtener pedido por ID exitosamente")
    void testGetPedidoByIdSuccessfully() {
        // Setup
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("Juan Pérez");

        Empleado empleado = new Empleado();
        empleado.setId(1L);
        empleado.setNombre("María López");

        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setCliente(cliente);
        pedido.setEmpleado(empleado);
        pedido.setTotal(BigDecimal.valueOf(15.50));
        pedido.setMetodoPago("TARJETA");
        pedido.setEstado(true);

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        // Execute
        var response = pedidoService.getById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(BigDecimal.valueOf(15.50), response.getTotal());
        assertEquals("TARJETA", response.getMetodoPago());
        assertTrue(response.getEstado());

        verify(pedidoRepository).findById(1L);
        verify(pedidoRepository, never()).save(any());
    }
}
