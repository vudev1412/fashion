package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.fashion.backend_service.exception.BadRequestException;
import vn.fashion.backend_service.exception.ResourceNotFoundException;
import vn.fashion.backend_service.model.Role;
import vn.fashion.backend_service.model.User;
import vn.fashion.backend_service.model.UserRole;
import vn.fashion.backend_service.model.key.UserRoleId;
import vn.fashion.backend_service.model.response.UserRoleResponse;
import vn.fashion.backend_service.repository.RoleRepository;
import vn.fashion.backend_service.repository.UserRepository;
import vn.fashion.backend_service.repository.UserRoleRepository;
import vn.fashion.backend_service.service.UserRoleService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    public UserRoleResponse create(Long userId, Long roleId) {

        if (userRoleRepository.existsByUserIdAndRoleId(userId, roleId)) {
            throw new BadRequestException("User already has this role");
        }

        // get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // get role
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        // create entity
        UserRole userRole = new UserRole();

        UserRoleId id = new UserRoleId();
        id.setUserId(userId);
        id.setRoleId(roleId);

        userRole.setId(id);
        userRole.setUser(user);
        userRole.setRole(role);

        // save
        UserRole saved = userRoleRepository.save(userRole);

        // map → DTO
        UserRoleResponse res = new UserRoleResponse();
        res.setUserId(saved.getUser().getId());
        res.setRoleId(saved.getRole().getId());

        return res;
    }

    @Override
    public List<UserRole> getAll() {
        return userRoleRepository.findAll();
    }

    @Override
    public List<UserRole> getByUser(Long userId) {
        return userRoleRepository.findByUserId(userId);
    }

    @Override
    public void delete(Long userId, Long roleId) {
        UserRoleId id = new UserRoleId();
        id.setUserId(userId);
        id.setRoleId(roleId);

        if (!userRoleRepository.existsById(id)) {
            throw new RuntimeException("UserRole not found");
        }

        userRoleRepository.deleteById(id);
    }
}
