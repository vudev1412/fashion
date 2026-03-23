package vn.fashion.backend_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fashion.backend_service.model.request.CartItemRequest;
import vn.fashion.backend_service.model.response.CartResponse;
import vn.fashion.backend_service.service.CartService;
import vn.fashion.backend_service.util.annotation.ApiMessage;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/{userId}")
    @ApiMessage("Lấy giỏ hàng thành công")
    public ResponseEntity<CartResponse> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    @PostMapping("/{userId}/items")
    @ApiMessage("Thêm sản phẩm vào giỏ hàng thành công")
    public ResponseEntity<CartResponse> addItem(@PathVariable Long userId,
                                                @Valid @RequestBody CartItemRequest req) {
        return ResponseEntity.ok(cartService.addItem(userId, req));
    }

    @PutMapping("/{userId}/items/{cartItemId}")
    @ApiMessage("Cập nhật giỏ hàng thành công")
    public ResponseEntity<CartResponse> updateItem(@PathVariable Long userId,
                                                   @PathVariable Long cartItemId,
                                                   @Valid @RequestBody CartItemRequest req) {
        return ResponseEntity.ok(cartService.updateItem(userId, cartItemId, req));
    }

    @DeleteMapping("/{userId}/items/{cartItemId}")
    @ApiMessage("Xóa sản phẩm khỏi giỏ hàng thành công")
    public ResponseEntity<Void> removeItem(@PathVariable Long userId, @PathVariable Long cartItemId) {
        cartService.removeItem(userId, cartItemId);
        return ResponseEntity.ok(null);
    }

    @DeleteMapping("/{userId}/clear")
    @ApiMessage("Xóa toàn bộ giỏ hàng thành công")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok(null);
    }
}