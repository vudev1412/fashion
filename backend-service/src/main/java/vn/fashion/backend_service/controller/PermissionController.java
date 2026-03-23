package vn.fashion.backend_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fashion.backend_service.model.request.PermissionRequest;
import vn.fashion.backend_service.model.response.PermissionResponse;
import vn.fashion.backend_service.model.response.RestResponse;
import vn.fashion.backend_service.service.PermissionService;
import vn.fashion.backend_service.util.annotation.ApiMessage;

@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService; // inject interface

    @PostMapping
    @ApiMessage("Tạo permission thành công")
    public ResponseEntity<PermissionResponse> create(@Valid @RequestBody PermissionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(permissionService.create(req));
    }

    @GetMapping("/{id}")
    @ApiMessage("Lấy permission thành công")
    public ResponseEntity<PermissionResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(permissionService.getById(id));
    }

    @GetMapping
    @ApiMessage("Lấy danh sách permission thành công")
    public ResponseEntity<Page<PermissionResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(permissionService.getAll(pageable));
    }

    @PutMapping("/{id}")
    @ApiMessage("Cập nhật permission thành công")
    public ResponseEntity<PermissionResponse> update(@PathVariable Long id,
                                                     @Valid @RequestBody PermissionRequest req) {
        return ResponseEntity.ok(permissionService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @ApiMessage("Xóa permission thành công")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        permissionService.delete(id);
        return ResponseEntity.ok(null);
    }
}
