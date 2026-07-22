package ec.grupoa.core.springcafeteria.service;

import ec.grupoa.core.springcafeteria.dto.product.*;

import java.util.List;

public interface ProductoService {

    ProductResponse create(ProductCreateRequest req);

    ProductResponse put(Long id, ProductPutRequest req);

    ProductResponse patch(Long id, ProductPatchRequest patch);

    ProductResponse getById(Long id);

    List<ProductResponse> listActive();

    void softDelete(Long id);
}

