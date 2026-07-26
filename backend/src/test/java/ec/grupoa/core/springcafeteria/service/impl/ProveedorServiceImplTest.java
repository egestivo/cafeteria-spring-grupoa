package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Proveedor;
import ec.grupoa.core.springcafeteria.dto.provider.ProveedorCreateRequest;
import ec.grupoa.core.springcafeteria.dto.provider.ProveedorPatchRequest;
import ec.grupoa.core.springcafeteria.dto.provider.ProveedorResponse;
import ec.grupoa.core.springcafeteria.dto.provider.ProveedorUpdateRequest;
import ec.grupoa.core.springcafeteria.repository.ProductoRepository;
import ec.grupoa.core.springcafeteria.repository.ProveedorRepository;
import ec.grupoa.core.springcafeteria.web.advice.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProveedorServiceImplTest {

    @Mock
    private ProveedorRepository proveedorRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProveedorServiceImpl proveedorService;

    private Proveedor proveedorExistent;

    @BeforeEach
    void setUp() {
        proveedorExistent = new Proveedor();
        proveedorExistent.setId(1L);
        proveedorExistent.setNombreEmpresa("Distribuidora Cafe S.A.");
        proveedorExistent.setContacto("0991234567");
        proveedorExistent.setTipoInsumo("Granos de Cafe");
        proveedorExistent.setEstado(true);
        proveedorExistent.setProductos(new ArrayList<>());
    }

    @Nested
    @DisplayName("Pruebas para Crear Proveedor (create)")
    class CreateTests {

        @Test
        @DisplayName("Debe crear un proveedor exitosamente")
        void create_Success() {
            // Arrange
            ProveedorCreateRequest req = new ProveedorCreateRequest();
            req.setNombreEmpresa("Nuevo Proveedor");
            req.setContacto("0987654321");
            req.setTipoInsumo("Lácteos");

            when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(invocation -> {
                Proveedor p = invocation.getArgument(0);
                p.setId(2L);
                return p;
            });
            when(productoRepository.findByProveedorIdAndEstadoTrue(anyLong())).thenReturn(Collections.emptyList());

            // Act
            ProveedorResponse response = proveedorService.create(req);

            // Assert
            assertNotNull(response);
            assertEquals(2L, response.getId());
            assertEquals("Nuevo Proveedor", response.getNombreEmpresa());
            assertEquals("0987654321", response.getContacto());
            assertEquals("Lácteos", response.getTipoInsumo());
            assertTrue(response.getEstado());
            verify(proveedorRepository, times(1)).save(any(Proveedor.class));
        }
    }

    @Nested
    @DisplayName("Pruebas para Buscar por ID (getById)")
    class GetByIdTests {

        @Test
        @DisplayName("Debe retornar el proveedor cuando existe")
        void getById_Success() {
            // Arrange
            when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedorExistent));
            when(productoRepository.findByProveedorIdAndEstadoTrue(1L)).thenReturn(Collections.emptyList());

            // Act
            ProveedorResponse response = proveedorService.getById(1L);

            // Assert
            assertNotNull(response);
            assertEquals(1L, response.getId());
            assertEquals("Distribuidora Cafe S.A.", response.getNombreEmpresa());
            verify(proveedorRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Debe lanzar NotFoundException si el proveedor no existe")
        void getById_NotFound() {
            // Arrange
            when(proveedorRepository.findById(99L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class, () -> proveedorService.getById(99L));
            verify(proveedorRepository, times(1)).findById(99L);
        }
    }

    @Nested
    @DisplayName("Pruebas para Listar Proveedores")
    class ListTests {

        @Test
        @DisplayName("listActive - Debe listar solo proveedores activos")
        void listActive_Success() {
            // Arrange
            when(proveedorRepository.findAllByEstadoTrue()).thenReturn(List.of(proveedorExistent));
            when(productoRepository.findByProveedorIdAndEstadoTrue(1L)).thenReturn(Collections.emptyList());

            // Act
            List<ProveedorResponse> list = proveedorService.listActive();

            // Assert
            assertEquals(1, list.size());
            assertTrue(list.get(0).getEstado());
            verify(proveedorRepository, times(1)).findAllByEstadoTrue();
        }

        @Test
        @DisplayName("listAll - Debe listar todos los proveedores sin importar estado")
        void listAll_Success() {
            // Arrange
            Proveedor inactivo = new Proveedor();
            inactivo.setId(2L);
            inactivo.setEstado(false);

            when(proveedorRepository.findAll()).thenReturn(List.of(proveedorExistent, inactivo));
            when(productoRepository.findByProveedorIdAndEstadoTrue(anyLong())).thenReturn(Collections.emptyList());

            // Act
            List<ProveedorResponse> list = proveedorService.listAll();

            // Assert
            assertEquals(2, list.size());
            verify(proveedorRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("Pruebas para Actualización Completa (putProveedor)")
    class PutTests {

        @Test
        @DisplayName("Debe actualizar completamente los datos del proveedor")
        void putProveedor_Success() {
            // Arrange
            ProveedorUpdateRequest req = new ProveedorUpdateRequest();
            req.setNombreEmpresa("Cafe Express R.L.");
            req.setContacto("0911111111");
            req.setTipoInsumo("Empaques");
            req.setEstado(true);

            when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedorExistent));
            when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(i -> i.getArgument(0));
            when(productoRepository.findByProveedorIdAndEstadoTrue(1L)).thenReturn(Collections.emptyList());

            // Act
            ProveedorResponse response = proveedorService.putProveedor(1L, req);

            // Assert
            assertEquals("Cafe Express R.L.", response.getNombreEmpresa());
            assertEquals("0911111111", response.getContacto());
            assertEquals("Empaques", response.getTipoInsumo());
            verify(proveedorRepository, times(1)).save(proveedorExistent);
        }
    }

    @Nested
    @DisplayName("Pruebas para Actualización Parcial (patchProveedor)")
    class PatchTests {

        @Test
        @DisplayName("Debe actualizar únicamente los campos enviados en el patch")
        void patchProveedor_Success() {
            // Arrange
            ProveedorPatchRequest patch = new ProveedorPatchRequest();
            patch.setContacto("0988888888");

            when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedorExistent));
            when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(i -> i.getArgument(0));
            when(productoRepository.findByProveedorIdAndEstadoTrue(1L)).thenReturn(Collections.emptyList());

            // Act
            ProveedorResponse response = proveedorService.patchProveedor(1L, patch);

            // Assert
            assertEquals("0988888888", response.getContacto());
            assertEquals("Distribuidora Cafe S.A.", response.getNombreEmpresa());
            verify(proveedorRepository, times(1)).save(proveedorExistent);
        }
    }

    @Nested
    @DisplayName("Pruebas para Desactivar, Reactivar y Eliminar (Soft Delete)")
    class LifecycleTests {

        @Test
        @DisplayName("deactivate - Debe cambiar el estado del proveedor a false")
        void deactivate_Success() {
            // Arrange
            when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedorExistent));

            // Act
            proveedorService.deactivate(1L);

            // Assert
            assertFalse(proveedorExistent.isEstado());
            verify(proveedorRepository, times(1)).save(proveedorExistent);
        }

        @Test
        @DisplayName("reactivate - Debe cambiar el estado del proveedor a true")
        void reactivate_Success() {
            // Arrange
            proveedorExistent.setEstado(false);
            when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedorExistent));

            // Act
            proveedorService.reactivate(1L);

            // Assert
            assertTrue(proveedorExistent.isEstado());
            verify(proveedorRepository, times(1)).save(proveedorExistent);
        }

        @Test
        @DisplayName("delete - Debe marcar estado como false (Soft Delete) cuando existe el proveedor")
        void delete_Success() {
            // Arrange
            when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedorExistent));

            // Act
            proveedorService.delete(1L);

            // Assert
            assertFalse(proveedorExistent.isEstado());
            verify(proveedorRepository, times(1)).save(proveedorExistent);
        }

        @Test
        @DisplayName("delete - Debe lanzar NotFoundException si el proveedor no existe")
        void delete_NotFoundException() {
            // Arrange
            when(proveedorRepository.findById(99L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(NotFoundException.class, () -> proveedorService.delete(99L));
            verify(proveedorRepository, never()).save(any(Proveedor.class));
        }
    }
}