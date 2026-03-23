package vn.fashion.backend_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import vn.fashion.backend_service.model.UserRole;
import vn.fashion.backend_service.model.response.UserRoleResponse;
import vn.fashion.backend_service.service.UserRoleService;

import java.util.List;

@RestController
@RequestMapping("/api/user-roles")
@RequiredArgsConstructor
public class UserRoleController {

    private final UserRoleService userRoleService;

    // CREATE
    @PostMapping
    public UserRoleResponse create(
            @RequestParam Long userId,
            @RequestParam Long roleId
    ) {
        return userRoleService.create(userId, roleId);
    }

    // GET ALL
    @GetMapping
    public List<UserRole> getAll() {
        return userRoleService.getAll();
    }

    // GET BY USER
    @GetMapping("/user/{userId}")
    public List<UserRole> getByUser(@PathVariable Long userId) {
        return userRoleService.getByUser(userId);
    }

    // DELETE
    @DeleteMapping
    public void delete(
            @RequestParam Long userId,
            @RequestParam Long roleId
    ) {
        userRoleService.delete(userId, roleId);
    }
}
