package vn.fashion.backend_service.service;

import vn.fashion.backend_service.model.User;

public interface RefreshTokenService {
    String createRefreshToken(Long userId, String deviceInfo);

    String refreshAccessToken(String refreshToken);

    void revokeRefreshToken(String refreshToken);
    void saveRefreshToken(String rawToken, User user, String deviceInfo);
}
