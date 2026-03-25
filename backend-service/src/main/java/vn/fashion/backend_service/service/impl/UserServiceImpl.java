package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fashion.backend_service.exception.BadRequestException;
import vn.fashion.backend_service.model.User;
import vn.fashion.backend_service.model.request.UserRequest;
import vn.fashion.backend_service.repository.UserRepository;
import vn.fashion.backend_service.service.EmailService;
import vn.fashion.backend_service.service.UserService;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User createUser(UserRequest request) {
        userRepository.findByEmail(request.getEmail())
                .ifPresent(u -> {
                    throw new BadRequestException("Email đã tồn tại");
                });

        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user); // lưu trước

        // Gửi mail sau — nếu lỗi chỉ log, không rollback user
        try {
            emailService.emailVerification(request.getEmail(), request.getName());
        } catch (IOException e) {
            log.error("Gửi email xác thực thất bại cho: {}", request.getEmail(), e);
            // không throw — user vẫn được tạo thành công
        }

        return savedUser;
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User updateUser(Long id, User user) {
        User existingUser = getUserById(id);

        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhone(user.getPhone());

        return userRepository.save(existingUser);
    }

    @Override
    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    @Override
    public Optional<User> getUserByUserName(String username) {
        return userRepository.findByEmail(username);
    }

    @Override
    public User handleGetUserByUsername(String email) {
        return null;
    }
}
