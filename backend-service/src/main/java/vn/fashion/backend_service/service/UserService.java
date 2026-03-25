package vn.fashion.backend_service.service;

import vn.fashion.backend_service.model.User;
import vn.fashion.backend_service.model.request.UserRequest;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User createUser(UserRequest user);

    User getUserById(Long id);

    List<User> getAllUsers();

    User updateUser(Long id, User user);

    void deleteUser(Long id);

    Optional<User> getUserByUserName(String username);

    User handleGetUserByUsername(String email);
}
