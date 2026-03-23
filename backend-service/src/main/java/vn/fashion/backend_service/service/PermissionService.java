package vn.fashion.backend_service.service;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fashion.backend_service.model.request.PermissionRequest;
import vn.fashion.backend_service.model.response.PermissionResponse;

public interface PermissionService {
    PermissionResponse create(PermissionRequest req);
    PermissionResponse getById(Long id);
    Page<PermissionResponse> getAll(Pageable pageable);
    PermissionResponse update(Long id, PermissionRequest req);
    void delete(Long id);
}
