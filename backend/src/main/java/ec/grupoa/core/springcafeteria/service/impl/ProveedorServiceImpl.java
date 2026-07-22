package ec.grupoa.core.springcafeteria.service.impl;

import ec.grupoa.core.springcafeteria.domain.Proveedor;
import ec.grupoa.core.springcafeteria.dto.provider.*;
import ec.grupoa.core.springcafeteria.repository.ProveedorRepository;
import ec.grupoa.core.springcafeteria.repository.ProductoRepository;
import ec.grupoa.core.springcafeteria.service.ProveedorService;
import ec.grupoa.core.springcafeteria.web.advice.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProveedorServiceImpl implements ProveedorService {

    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;

    @Autowired
    public ProveedorServiceImpl(ProveedorRepository proveedorRepository, ProductoRepository productoRepository) {
        this.proveedorRepository = proveedorRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional
    public ProveedorResponse create(ProveedorCreateRequest req) {
        Proveedor p = new Proveedor();
        p.setNombreEmpresa(req.getNombreEmpresa());
        p.setContacto(req.getContacto());
        p.setTipoInsumo(req.getTipoInsumo());
        p.setEstado(true);
        p = proveedorRepository.save(p);
        return mapToResponse(p);
    }

    @Override
    @Transactional
    public ProveedorResponse putProveedor(Long id, ProveedorUpdateRequest req) {
        Proveedor p = proveedorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Proveedor No Encontrado"));

        p.setNombreEmpresa(req.getNombreEmpresa());
        p.setContacto(req.getContacto());
        p.setTipoInsumo(req.getTipoInsumo());
        p.setEstado(req.getEstado() != null ? req.getEstado() : p.isEstado());
        p = proveedorRepository.save(p);
        return mapToResponse(p);
    }

    @Override
    @Transactional
    public ProveedorResponse patchProveedor(Long id, ProveedorPatchRequest patch) {
        Proveedor p = proveedorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Proveedor No Encontrado"));

        if (patch.getNombreEmpresa() != null) p.setNombreEmpresa(patch.getNombreEmpresa());
        if (patch.getContacto() != null) p.setContacto(patch.getContacto());
        if (patch.getTipoInsumo() != null) p.setTipoInsumo(patch.getTipoInsumo());
        if (patch.getEstado() != null) p.setEstado(patch.getEstado());

        p = proveedorRepository.save(p);
        return mapToResponse(p);
    }

    @Override
    @Transactional(readOnly = true)
    public ProveedorResponse getById(Long id) {
        Proveedor p = proveedorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Proveedor No Encontrado"));
        return mapToResponse(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProveedorResponse> listActive() {
        return proveedorRepository.findAllByEstadoTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProveedorResponse> listAll() {
        return proveedorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deactivate(Long id) {
        Proveedor p = proveedorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Proveedor No Encontrado"));
        p.setEstado(false);
        proveedorRepository.save(p);
    }

    @Override
    @Transactional
    public void reactivate(Long id) {
        Proveedor p = proveedorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Proveedor No Encontrado"));
        p.setEstado(true);
        proveedorRepository.save(p);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Proveedor p = proveedorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Proveedor No Encontrado"));
        p.setEstado(false);
        proveedorRepository.save(p);
    }

    private ProveedorResponse mapToResponse(Proveedor p) {
        ProveedorResponse r = new ProveedorResponse();
        r.setId(p.getId());
        r.setNombreEmpresa(p.getNombreEmpresa());
        r.setContacto(p.getContacto());
        r.setTipoInsumo(p.getTipoInsumo());
        r.setEstado(p.isEstado());
        long totalProductos = productoRepository.findByProveedorIdAndEstadoTrue(p.getId()).size();
        r.setTotalProductos((int) totalProductos);
        return r;
    }
}

