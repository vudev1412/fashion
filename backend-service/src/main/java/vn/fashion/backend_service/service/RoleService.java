package vn.fashion.backend_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fashion.backend_service.model.request.RoleRequest;
import vn.fashion.backend_service.model.response.RoleResponse;

import java.util.List;

public interface RoleService {

    RoleResponse create(RoleRequest req);
    RoleResponse getById(Long id);
    Page<RoleResponse> getAll(Pageable pageable);
    RoleResponse update(Long id, RoleRequest req);
    void delete(Long id);
}
