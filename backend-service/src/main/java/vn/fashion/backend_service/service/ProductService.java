package vn.fashion.backend_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fashion.backend_service.model.request.ProductRequest;
import vn.fashion.backend_service.model.response.ProductResponse;

public interface ProductService {
    ProductResponse create(ProductRequest req);
    ProductResponse getById(Long id);
    Page<ProductResponse> getAll(Pageable pageable);
    Page<ProductResponse> getByCategory(Long categoryId, Pageable pageable);
    ProductResponse update(Long id, ProductRequest req);
    void delete(Long id);
}
