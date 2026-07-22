package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Producto;
import ec.grupoa.core.springcafeteria.domain.Proveedor;
import ec.grupoa.core.springcafeteria.dto.product.*;
import ec.grupoa.core.springcafeteria.repository.ProveedorRepository;
import ec.grupoa.core.springcafeteria.repository.ProductoRepository;
import ec.grupoa.core.springcafeteria.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;

    @Autowired
    public ProductoServiceImpl(ProductoRepository productoRepository, ProveedorRepository proveedorRepository) {
        this.productoRepository = productoRepository;
        this.proveedorRepository = proveedorRepository;
    }

    @Override
    @Transactional
    public ProductResponse create(ProductCreateRequest req) {
        Proveedor prov = proveedorRepository.findByIdAndEstadoTrue(req.getProveedorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Proveedor inválido o inactivo"));

        Producto p = new Producto();
        p.setNombre(req.getNombre());
        p.setPrecio(req.getPrecio());
        p.setStock(req.getStock());
        p.setEstado(true);
        p.setProveedor(prov);
        p = productoRepository.save(p);
        return mapToResponse(p);
    }

    @Override
    @Transactional
    public ProductResponse put(Long id, ProductPutRequest req) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Producto no encontrado"));

        // Validar que el proveedor exista
        Proveedor prov = proveedorRepository.findById(req.getProveedorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Proveedor inválido"));

        p.setNombre(req.getNombre());
        p.setPrecio(req.getPrecio());
        p.setStock(req.getStock());
        p.setEstado(req.getEstado() != null ? req.getEstado() : p.isEstado());
        p.setProveedor(prov);

        p = productoRepository.save(p);
        return mapToResponse(p);
    }

    @Override
    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest patch) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Producto no encontrado"));

        if (patch.getNombre() != null) p.setNombre(patch.getNombre());
        if (patch.getPrecio() != null) p.setPrecio(patch.getPrecio());
        if (patch.getStock() != null) p.setStock(patch.getStock());
        if (patch.getEstado() != null) p.setEstado(patch.getEstado());
        if (patch.getProveedorId() != null) {
            Proveedor prov = proveedorRepository.findByIdAndEstadoTrue(patch.getProveedorId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Proveedor inválido o inactivo"));
            p.setProveedor(prov);
        }

        p = productoRepository.save(p);
        return mapToResponse(p);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Producto p = productoRepository.findByIdAndEstadoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Producto no encontrado o inactivo"));
        return mapToResponse(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> listActive() {
        return productoRepository.findAllByEstadoTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Producto no encontrado"));
        p.setEstado(false);
        productoRepository.save(p);
    }

    private ProductResponse mapToResponse(Producto p) {
        ProductResponse r = new ProductResponse();
        r.setId(p.getId());
        r.setNombre(p.getNombre());
        r.setPrecio(p.getPrecio());
        r.setStock(p.getStock());
        r.setEstado(p.isEstado());
        if (p.getProveedor() != null) {
            r.setProveedorId(p.getProveedor().getId());
            r.setProveedorNombreEmpresa(p.getProveedor().getNombreEmpresa());
        }
        return r;
    }
}

