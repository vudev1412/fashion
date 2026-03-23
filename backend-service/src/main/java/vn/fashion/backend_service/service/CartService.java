package vn.fashion.backend_service.service;

import vn.fashion.backend_service.model.request.CartItemRequest;
import vn.fashion.backend_service.model.response.CartResponse;

public interface CartService {
    CartResponse getCart(Long userId);
    CartResponse addItem(Long userId, CartItemRequest req);
    CartResponse updateItem(Long userId, Long cartItemId, CartItemRequest req);
    CartResponse removeItem(Long userId, Long cartItemId);
    void clearCart(Long userId);
}