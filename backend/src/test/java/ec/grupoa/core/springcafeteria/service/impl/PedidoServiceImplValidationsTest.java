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
import ec.grupoa.core.springcafeteria.web.advice.PedidoClosedException;
import ec.grupoa.core.springcafeteria.web.advice.StockInsuffientException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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
    @DisplayName("Agregar detalle con STOCK INSUFICIENTE debe lanzar StockInsuffientException")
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
        StockInsuffientException ex = assertThrows(StockInsuffientException.class, () ->
                pedidoService.addDetalle(1L, request));

        assertTrue(ex.getMessage().contains("Stock insuficiente"));
        assertTrue(ex.getMessage().contains("Disponible: 10"));
        assertTrue(ex.getMessage().contains("Solicitado: 15"));

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Agregar detalle con stock SUFICIENTE y DESCUENTO correcto")
    void testAddDetalleWithSufficientStockAndCorrectDiscount() {
        // Setup
        Pedido pedidoActivo = new Pedido();
        pedidoActivo.setId(1L);
        pedidoActivo.setEstado(true);

        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Café Minerva");
        producto.setStock(20);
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
        when(detallePedidoRepository.findByPedidoId(1L)).thenReturn(java.util.List.of(detalleSaved));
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
    @DisplayName("Agregar detalle a pedido CERRADO debe lanzar PedidoClosedException")
    void testAddDetalleToClosedPedidoThrowsException() {
        // Setup
        Pedido pedidoCerrado = new Pedido();
        pedidoCerrado.setId(1L);
        pedidoCerrado.setEstado(false);  // Pedido cerrado

        DetallePedidoRequest request = new DetallePedidoRequest();
        request.setProductoId(1L);
        request.setCantidad(5);
        request.setPrecioUnitario(BigDecimal.valueOf(5.00));

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoCerrado));

        // Execute & Assert
        assertThrows(PedidoClosedException.class, () -> pedidoService.addDetalle(1L, request));

        verify(productoRepository, never()).save(any());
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

        DetallePedido detalle = new DetallePedido();
        detalle.setId(1L);
        detalle.setPedido(pedido);
        detalle.setProducto(producto);
        detalle.setCantidad(5);  // Se devuelven 5
        detalle.setPrecioUnitario(BigDecimal.valueOf(5.00));

        when(detallePedidoRepository.findById(1L)).thenReturn(Optional.of(detalle));
        when(detallePedidoRepository.findByPedidoId(1L)).thenReturn(java.util.List.of());
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(pedido);

        // Execute
        pedidoService.deleteDetalle(1L);

        // Assert - Verificar devolución de stock
        var captor = org.mockito.ArgumentCaptor.forClass(Producto.class);
        verify(productoRepository).save(captor.capture());
        Producto productoGuardado = captor.getValue();
        assertEquals(20, productoGuardado.getStock());  // 15 + 5 = 20

        verify(detallePedidoRepository).delete(detalle);
    }
}
