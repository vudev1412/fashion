package vn.fashion.backend_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.fashion.backend_service.model.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
}
