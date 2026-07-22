package ec.grupoa.core.springcafeteria.service;

import ec.grupoa.core.springcafeteria.domain.Proveedor;
import ec.grupoa.core.springcafeteria.dto.provider.*;

import java.util.List;

public interface ProveedorService {

    ProveedorResponse create(ProveedorCreateRequest req);

    ProveedorResponse putProveedor(Long id, ProveedorUpdateRequest req);

    ProveedorResponse patchProveedor(Long id, ProveedorPatchRequest patch);

    ProveedorResponse getById(Long id);

    List<ProveedorResponse> listActive();

    List<ProveedorResponse> listAll();

    void deactivate(Long id);

    void reactivate(Long id);

    void delete(Long id);
}
