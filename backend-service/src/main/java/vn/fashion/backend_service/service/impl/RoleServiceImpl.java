package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fashion.backend_service.exception.BadRequestException;
import vn.fashion.backend_service.exception.ResourceNotFoundException;
import vn.fashion.backend_service.model.Permission;
import vn.fashion.backend_service.model.Role;
import vn.fashion.backend_service.model.RolePermission;
import vn.fashion.backend_service.model.key.RolePermissionId;
import vn.fashion.backend_service.model.request.RoleRequest;
import vn.fashion.backend_service.model.response.RoleResponse;
import vn.fashion.backend_service.repository.PermissionRepository;
import vn.fashion.backend_service.repository.RolePermissionRepository;
import vn.fashion.backend_service.repository.RoleRepository;
import vn.fashion.backend_service.service.RoleService;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;

    @Override
    @Transactional
    public RoleResponse create(RoleRequest req) {
        if (roleRepository.existsByName(req.getName())) {
            throw new BadRequestException("Role '" + req.getName() + "' đã tồn tại");
        }

        Role role = new Role();
        role.setName(req.getName());
        role.setDescription(req.getDescription());
        role = roleRepository.saveAndFlush(role); // flush để có ID ngay

        assignPermissions(role, req.getPermissionIds());

        // Load lại để có đủ dữ liệu permissions trong response
        return toResponse(roleRepository.findByIdWithPermissions(role.getId()).get());
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse getById(Long id) {
        return toResponse(findRoleWithPermissions(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoleResponse> getAll(Pageable pageable) {
        return roleRepository.findAll(pageable).map(role ->
                toResponse(roleRepository.findByIdWithPermissions(role.getId()).orElse(role))
        );
    }

    @Override
    @Transactional
    public RoleResponse update(Long id, RoleRequest req) {
        Role role = findRoleWithPermissions(id);

        if (!role.getName().equals(req.getName()) && roleRepository.existsByName(req.getName())) {
            throw new BadRequestException("Role '" + req.getName() + "' đã tồn tại");
        }

        role.setName(req.getName());
        role.setDescription(req.getDescription());
        roleRepository.save(role);

        // Xóa toàn bộ permission cũ rồi gán mới
        rolePermissionRepository.deleteByRoleId(id);
        rolePermissionRepository.flush();

        assignPermissions(role, req.getPermissionIds());

        return toResponse(roleRepository.findByIdWithPermissions(id).get());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Role không tồn tại với id: " + id);
        }
        rolePermissionRepository.deleteByRoleId(id);
        roleRepository.deleteById(id);
    }

    // ============ PRIVATE HELPER ============

    private Role findRoleWithPermissions(Long id) {
        return roleRepository.findByIdWithPermissions(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role không tồn tại với id: " + id));
    }

    private void assignPermissions(Role role, List<Long> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) return;

        List<RolePermission> list = permissionIds.stream().map(permissionId -> {
            Permission permission = permissionRepository.findById(permissionId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Permission không tồn tại với id: " + permissionId));

            RolePermission rp = new RolePermission();
            rp.setId(new RolePermissionId(role.getId(), permissionId));
            rp.setRole(role);
            rp.setPermission(permission);
            return rp;
        }).toList();

        rolePermissionRepository.saveAll(list);
    }

    private RoleResponse toResponse(Role role) {
        RoleResponse res = new RoleResponse();
        res.setId(role.getId());
        res.setName(role.getName());
        res.setDescription(role.getDescription());

        List<RoleResponse.PermissionInfo> permissions = role.getRolePermissions().stream()
                .map(rp -> {
                    RoleResponse.PermissionInfo info = new RoleResponse.PermissionInfo();
                    info.setId(rp.getPermission().getId());
                    info.setUrl(rp.getPermission().getUrl());
                    info.setDescription(rp.getPermission().getDescription());
                    info.setMethod(rp.getPermission().getMethod());
                    return info;
                })
                .toList();

        res.setPermissions(permissions);
        return res;
    }
}