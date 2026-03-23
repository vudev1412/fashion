package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.fashion.backend_service.exception.ResourceNotFoundException;
import vn.fashion.backend_service.model.Category;
import vn.fashion.backend_service.model.request.CreateCategoryRequest;
import vn.fashion.backend_service.model.response.CategoryResponse;
import vn.fashion.backend_service.repository.CategoryRepository;
import vn.fashion.backend_service.service.CategoryService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    // CREATE
    @Override
    public CategoryResponse create(CreateCategoryRequest request) {

        Category c = new Category();
        c.setName(request.getName());

        return map(categoryRepository.save(c));
    }

    // GET ALL
    @Override
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll()
                .stream().map(this::map).toList();
    }

    // GET BY ID
    @Override
    public CategoryResponse getById(Long id) {

        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        return map(c);
    }

    // UPDATE
    @Override
    public CategoryResponse update(Long id, CreateCategoryRequest request) {

        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        c.setName(request.getName());

        return map(categoryRepository.save(c));
    }

    // DELETE
    @Override
    public void delete(Long id) {

        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category not found");
        }

        categoryRepository.deleteById(id);
    }

    // MAP ENTITY → DTO
    private CategoryResponse map(Category c) {
        CategoryResponse res = new CategoryResponse();
        res.setId(c.getId());
        res.setName(c.getName());
        return res;
    }
}