package vn.fashion.backend_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import vn.fashion.backend_service.model.request.CreateCategoryRequest;
import vn.fashion.backend_service.model.response.CategoryResponse;
import vn.fashion.backend_service.service.CategoryService;
import vn.fashion.backend_service.util.annotation.ApiMessage;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    // CREATE
    @PostMapping
    @ApiMessage("Create category success")
    public CategoryResponse create(@Valid @RequestBody CreateCategoryRequest request) {
        return categoryService.create(request);
    }

    // GET ALL
    @GetMapping
    @ApiMessage("Get categories success")
    public List<CategoryResponse> getAll() {
        return categoryService.getAll();
    }

    // GET BY ID
    @GetMapping("/{id}")
    @ApiMessage("Get category success")
    public CategoryResponse getById(@PathVariable Long id) {
        return categoryService.getById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    @ApiMessage("Update category success")
    public CategoryResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CreateCategoryRequest request
    ) {
        return categoryService.update(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @ApiMessage("Delete category success")
    public void delete(@PathVariable Long id) {
        categoryService.delete(id);
    }
}
