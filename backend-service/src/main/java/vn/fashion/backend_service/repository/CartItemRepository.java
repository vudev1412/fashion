package vn.fashion.backend_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.fashion.backend_service.model.CartItem;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartIdAndProductVariantId(Long cartId, Long productVariantId);
}