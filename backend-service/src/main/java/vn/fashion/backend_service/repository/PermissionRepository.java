package vn.fashion.backend_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.fashion.backend_service.model.Permission;

import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    boolean existsByUrlAndMethod(String url, vn.fashion.backend_service.common.HttpMethodEnum method);
    Optional<Permission> findByUrlAndMethod(String url, vn.fashion.backend_service.common.HttpMethodEnum method);
}
