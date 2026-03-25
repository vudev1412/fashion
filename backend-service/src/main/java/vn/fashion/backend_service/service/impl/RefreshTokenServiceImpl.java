package vn.fashion.backend_service.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.fashion.backend_service.model.RefreshToken;
import vn.fashion.backend_service.model.User;
import vn.fashion.backend_service.repository.RefreshTokenRepository;
import vn.fashion.backend_service.repository.UserRepository;
import vn.fashion.backend_service.service.RefreshTokenService;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    @Override
    public String createRefreshToken(Long userId, String deviceInfo) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String rawToken = UUID.randomUUID().toString(); // token gửi cho client

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(rawToken); // ⚠️ thực tế nên hash
        refreshToken.setDeviceInfo(deviceInfo);
        refreshToken.setIsRevoked(false);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshToken.setUser(user);

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Override
    @Transactional
    public String refreshAccessToken(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (Boolean.TRUE.equals(token.getIsRevoked())) {
            throw new RuntimeException("Token revoked");
        }

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expired");
        }

        User user = token.getUser();

        // 👉 gọi lại JWT service của bạn
        return "NEW_ACCESS_TOKEN"; // bạn replace bằng createAccessToken(...)
    }

    @Override
    @Transactional
    public void revokeRefreshToken(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(refreshToken)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        token.setIsRevoked(true);
    }

    @Override
    public void saveRefreshToken(String rawToken, User user, String deviceInfo) {

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setTokenHash(rawToken); // ⚠️ production nên hash
        refreshToken.setUser(user);
        refreshToken.setDeviceInfo(deviceInfo);
        refreshToken.setIsRevoked(false);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(7));

        refreshTokenRepository.save(refreshToken);
    }
}
