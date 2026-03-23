package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fashion.backend_service.exception.BadRequestException;
import vn.fashion.backend_service.exception.ResourceNotFoundException;
import vn.fashion.backend_service.model.Cart;
import vn.fashion.backend_service.model.CartItem;
import vn.fashion.backend_service.model.ProductVariant;
import vn.fashion.backend_service.model.User;
import vn.fashion.backend_service.model.request.CartItemRequest;
import vn.fashion.backend_service.model.response.CartResponse;
import vn.fashion.backend_service.repository.CartItemRepository;
import vn.fashion.backend_service.repository.CartRepository;
import vn.fashion.backend_service.repository.ProductVariantRepository;
import vn.fashion.backend_service.repository.UserRepository;
import vn.fashion.backend_service.service.CartService;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository productVariantRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addItem(Long userId, CartItemRequest req) {
        Cart cart = getOrCreateCart(userId);
        ProductVariant variant = findVariant(req.getProductVariantId());

        if (variant.getQuantity() < req.getQuantity()) {
            throw new BadRequestException("Sản phẩm không đủ số lượng trong kho");
        }

        // Nếu variant đã có trong cart thì cộng thêm số lượng
        cartItemRepository.findByCartIdAndProductVariantId(cart.getId(), variant.getId())
                .ifPresentOrElse(
                        item -> item.setQuantity(item.getQuantity() + req.getQuantity()),
                        () -> {
                            CartItem newItem = new CartItem();
                            newItem.setCart(cart);
                            newItem.setProductVariant(variant);
                            newItem.setQuantity(req.getQuantity());
                            cart.getItems().add(newItem);
                        }
                );

        return toResponse(cartRepository.findByUserIdWithItems(userId).orElse(cart));
    }

    @Override
    @Transactional
    public CartResponse updateItem(Long userId, Long cartItemId, CartItemRequest req) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = findCartItem(cartItemId, cart.getId());
        ProductVariant variant = item.getProductVariant();

        if (variant.getQuantity() < req.getQuantity()) {
            throw new BadRequestException("Sản phẩm không đủ số lượng trong kho");
        }

        item.setQuantity(req.getQuantity());

        return toResponse(cartRepository.findByUserIdWithItems(userId).orElse(cart));
    }

    @Override
    @Transactional
    public CartResponse removeItem(Long userId, Long cartItemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = findCartItem(cartItemId, cart.getId());
        cart.getItems().remove(item);
        cartItemRepository.delete(item);

        return toResponse(cartRepository.findByUserIdWithItems(userId).orElse(cart));
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
    }

    // ============ PRIVATE HELPER ============

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserIdWithItems(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User không tồn tại với id: " + userId));
            Cart cart = new Cart();
            cart.setUser(user);
            cart.setItems(new ArrayList<>());
            return cartRepository.save(cart);
        });
    }

    private ProductVariant findVariant(Long variantId) {
        return productVariantRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant không tồn tại với id: " + variantId));
    }

    private CartItem findCartItem(Long cartItemId, Long cartId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item không tồn tại với id: " + cartItemId));
        if (!item.getCart().getId().equals(cartId)) {
            throw new BadRequestException("Cart item không thuộc cart của bạn");
        }
        return item;
    }

    private CartResponse toResponse(Cart cart) {
        CartResponse res = new CartResponse();
        res.setId(cart.getId());
        res.setUserId(cart.getUser().getId());

        List<CartResponse.CartItemInfo> items = cart.getItems().stream().map(item -> {
            CartResponse.CartItemInfo info = new CartResponse.CartItemInfo();
            info.setId(item.getId());
            info.setProductVariantId(item.getProductVariant().getId());
            info.setProductName(item.getProductVariant().getProduct().getName());
            info.setSize(item.getProductVariant().getSize());
            info.setColor(item.getProductVariant().getColor());
            info.setSku(item.getProductVariant().getSku());
            info.setPrice(item.getProductVariant().getPrice());
            info.setQuantity(item.getQuantity());
            info.setSubtotal(item.getProductVariant().getPrice() * item.getQuantity());
            return info;
        }).toList();

        res.setItems(items);
        res.setTotalPrice(items.stream().mapToDouble(CartResponse.CartItemInfo::getSubtotal).sum());
        return res;
    }
}