package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Producto;
import ec.grupoa.core.springcafeteria.domain.Proveedor;
import ec.grupoa.core.springcafeteria.dto.product.ProductCreateRequest;
import ec.grupoa.core.springcafeteria.dto.product.ProductPatchRequest;
import ec.grupoa.core.springcafeteria.dto.product.ProductPutRequest;
import ec.grupoa.core.springcafeteria.dto.product.ProductResponse;
import ec.grupoa.core.springcafeteria.repository.ProductoRepository;
import ec.grupoa.core.springcafeteria.repository.ProveedorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private ProveedorRepository proveedorRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Proveedor proveedorActivo;
    private Proveedor proveedorInactivo;
    private Producto productoExistente;

    @BeforeEach
    void setUp() {
        proveedorActivo = new Proveedor();
        proveedorActivo.setId(10L);
        proveedorActivo.setNombreEmpresa("Proveedor S.A.");
        proveedorActivo.setEstado(true);

        proveedorInactivo = new Proveedor();
        proveedorInactivo.setId(20L);
        proveedorInactivo.setNombreEmpresa("Proveedor Inactivo S.A.");
        proveedorInactivo.setEstado(false);

        productoExistente = new Producto();
        productoExistente.setId(1L);
        productoExistente.setNombre("Espresso");
        productoExistente.setPrecio(2.50);
        productoExistente.setStock(100);
        productoExistente.setEstado(true);
        productoExistente.setProveedor(proveedorActivo);
    }

    @Nested
    @DisplayName("Pruebas para Crear Producto (create)")
    class CreateTests {

        @Test
        @DisplayName("Debe crear un producto exitosamente asociándolo a un proveedor activo")
        void create_Success() {
            // Arrange
            ProductCreateRequest req = new ProductCreateRequest();
            req.setNombre("Cappuccino");
            req.setPrecio(3.50);
            req.setStock(50);
            req.setProveedorId(10L);

            // Se mockea findByIdAndEstadoTrue(10L) según la lógica interna de create()
            when(proveedorRepository.findByIdAndEstadoTrue(10L)).thenReturn(Optional.of(proveedorActivo));
            when(productoRepository.save(any(Producto.class))).thenAnswer(i -> {
                Producto p = i.getArgument(0);
                p.setId(2L);
                return p;
            });

            // Act
            ProductResponse response = productoService.create(req);

            // Assert
            assertNotNull(response);
            assertEquals(2L, response.getId());
            assertEquals("Cappuccino", response.getNombre());
            assertEquals(3.50, response.getPrecio());
            assertEquals(50, response.getStock());
            assertTrue(response.getEstado());
            assertEquals(10L, response.getProveedorId());
            assertEquals("Proveedor S.A.", response.getProveedorNombreEmpresa());
            verify(productoRepository, times(1)).save(any(Producto.class));
        }

        @Test
        @DisplayName("Debe lanzar ResponseStatusException (400) si el proveedor no existe al crear producto")
        void create_ProveedorNotFound() {
            // Arrange
            ProductCreateRequest req = new ProductCreateRequest();
            req.setProveedorId(99L);

            when(proveedorRepository.findByIdAndEstadoTrue(99L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ResponseStatusException.class, () -> productoService.create(req));
            verify(productoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar ResponseStatusException (400) si el proveedor está inactivo")
        void create_ProveedorInactivo() {
            // Arrange
            ProductCreateRequest req = new ProductCreateRequest();
            req.setProveedorId(20L);

            when(proveedorRepository.findByIdAndEstadoTrue(20L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ResponseStatusException.class, () -> productoService.create(req));
            verify(productoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Pruebas para Buscar por ID (getById)")
    class GetByIdTests {

        @Test
        @DisplayName("Debe retornar el producto activo cuando existe")
        void getById_Success() {
            // Arrange
            when(productoRepository.findByIdAndEstadoTrue(1L)).thenReturn(Optional.of(productoExistente));

            // Act
            ProductResponse response = productoService.getById(1L);

            // Assert
            assertNotNull(response);
            assertEquals(1L, response.getId());
            assertEquals("Espresso", response.getNombre());
            verify(productoRepository, times(1)).findByIdAndEstadoTrue(1L);
        }

        @Test
        @DisplayName("Debe lanzar ResponseStatusException (404) si el producto no existe o está inactivo")
        void getById_NotFound() {
            // Arrange
            when(productoRepository.findByIdAndEstadoTrue(99L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ResponseStatusException.class, () -> productoService.getById(99L));
        }
    }

    @Nested
    @DisplayName("Pruebas para Listar Productos Activos (listActive)")
    class ListActiveTests {

        @Test
        @DisplayName("Debe retornar la lista de productos activos mapeados correctamente")
        void listActive_Success() {
            // Arrange
            when(productoRepository.findAllByEstadoTrue()).thenReturn(List.of(productoExistente));

            // Act
            List<ProductResponse> list = productoService.listActive();

            // Assert
            assertEquals(1, list.size());
            assertEquals("Espresso", list.get(0).getNombre());
            verify(productoRepository, times(1)).findAllByEstadoTrue();
        }
    }

    @Nested
    @DisplayName("Pruebas para Actualización Completa (put)")
    class PutTests {

        @Test
        @DisplayName("Debe actualizar todos los campos del producto correctamente")
        void put_Success() {
            // Arrange
            ProductPutRequest req = new ProductPutRequest();
            req.setNombre("Latte Macchiato");
            req.setPrecio(4.00);
            req.setStock(80);
            req.setEstado(true);
            req.setProveedorId(10L);

            when(productoRepository.findById(1L)).thenReturn(Optional.of(productoExistente));
            when(proveedorRepository.findById(10L)).thenReturn(Optional.of(proveedorActivo));
            when(productoRepository.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));

            // Act
            ProductResponse response = productoService.put(1L, req);

            // Assert
            assertEquals("Latte Macchiato", response.getNombre());
            assertEquals(4.00, response.getPrecio());
            assertEquals(80, response.getStock());
            verify(productoRepository, times(1)).save(productoExistente);
        }
    }

    @Nested
    @DisplayName("Pruebas para Actualización Parcial (patch)")
    class PatchTests {

        @Test
        @DisplayName("Debe actualizar solo el precio y el stock sin modificar otros campos")
        void patch_Success() {
            // Arrange
            ProductPatchRequest patch = new ProductPatchRequest();
            patch.setPrecio(3.00);
            patch.setStock(150);

            when(productoRepository.findById(1L)).thenReturn(Optional.of(productoExistente));
            when(productoRepository.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));

            // Act
            ProductResponse response = productoService.patch(1L, patch);

            // Assert
            assertEquals(3.00, response.getPrecio());
            assertEquals(150, response.getStock());
            assertEquals("Espresso", response.getNombre());
            verify(productoRepository, times(1)).save(productoExistente);
        }
    }

    @Nested
    @DisplayName("Pruebas para Borrado Lógico (softDelete)")
    class SoftDeleteTests {

        @Test
        @DisplayName("Debe marcar el estado del producto como false (Soft Delete)")
        void softDelete_Success() {
            // Arrange
            when(productoRepository.findById(1L)).thenReturn(Optional.of(productoExistente));

            // Act
            productoService.softDelete(1L);

            // Assert
            assertFalse(productoExistente.isEstado());
            verify(productoRepository, times(1)).save(productoExistente);
        }

        @Test
        @DisplayName("Debe lanzar ResponseStatusException (404) al intentar hacer soft delete de un producto inexistente")
        void softDelete_NotFound() {
            // Arrange
            when(productoRepository.findById(99L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(ResponseStatusException.class, () -> productoService.softDelete(99L));
            verify(productoRepository, never()).save(any());
        }
    }
}