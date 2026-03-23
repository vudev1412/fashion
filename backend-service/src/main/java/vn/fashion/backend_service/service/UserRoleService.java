package vn.fashion.backend_service.service;

import vn.fashion.backend_service.model.UserRole;
import vn.fashion.backend_service.model.response.UserRoleResponse;

import java.util.List;

public interface UserRoleService {
    UserRoleResponse create(Long userId, Long roleId);

    List<UserRole> getAll();

    List<UserRole> getByUser(Long userId);

    void delete(Long userId, Long roleId);
}
