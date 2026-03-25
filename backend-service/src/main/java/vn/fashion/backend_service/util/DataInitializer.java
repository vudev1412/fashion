package vn.fashion.backend_service.util;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.fashion.backend_service.model.Role;
import vn.fashion.backend_service.model.User;
import vn.fashion.backend_service.model.UserRole;
import vn.fashion.backend_service.repository.RoleRepository;
import vn.fashion.backend_service.repository.UserRepository;
import vn.fashion.backend_service.repository.UserRoleRepository;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // 1. Tạo role ADMIN nếu chưa có
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("ADMIN");
                    role.setDescription("Administrator");
                    return roleRepository.save(role);
                });

        // 2. Check user admin
        if (userRepository.findByEmail("lehienvu5527@gmail.com").isPresent()) {
            return;
        }

        // 3. Tạo user
        User admin = new User();
        admin.setEmail("lehienvu5527@gmail.com");
        admin.setName("Admin");
        admin.setPassword(passwordEncoder.encode("123456"));

        userRepository.save(admin);

        // 4. Tạo UserRole
        UserRole userRole = new UserRole();
        userRole.setUser(admin);
        userRole.setRole(adminRole);

        // set composite key
        userRole.getId().setUserId(admin.getId());
        userRole.getId().setRoleId(adminRole.getId());

        userRoleRepository.save(userRole);

        System.out.println("Admin created!");
    }
}
