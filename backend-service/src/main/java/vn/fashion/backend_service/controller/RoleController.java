package vn.fashion.backend_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fashion.backend_service.model.request.RoleRequest;
import vn.fashion.backend_service.model.response.RoleResponse;
import vn.fashion.backend_service.service.RoleService;
import vn.fashion.backend_service.util.annotation.ApiMessage;

import java.util.List;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @PostMapping
    @ApiMessage("Tạo role thành công")
    public ResponseEntity<RoleResponse> create(@Valid @RequestBody RoleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roleService.create(req));
    }

    @GetMapping("/{id}")
    @ApiMessage("Lấy role thành công")
    public ResponseEntity<RoleResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(roleService.getById(id));
    }

    @GetMapping
    @ApiMessage("Lấy danh sách role thành công")
    public ResponseEntity<Page<RoleResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(roleService.getAll(pageable));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cập nhật role thành công")
    public ResponseEntity<RoleResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody RoleRequest req) {
        return ResponseEntity.ok(roleService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xóa role thành công")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return ResponseEntity.ok(null);
    }
}
