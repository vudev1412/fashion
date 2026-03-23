package vn.fashion.backend_service.service;

import vn.fashion.backend_service.model.request.CreateCategoryRequest;
import vn.fashion.backend_service.model.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse create(CreateCategoryRequest request);

    List<CategoryResponse> getAll();

    CategoryResponse getById(Long id);

    CategoryResponse update(Long id, CreateCategoryRequest request);

    void delete(Long id);
}
