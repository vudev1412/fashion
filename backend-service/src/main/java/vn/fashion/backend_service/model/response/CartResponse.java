package vn.fashion.backend_service.model.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CartResponse {
    private Long id;
    private Long userId;
    private List<CartItemInfo> items;
    private Double totalPrice;

    @Getter @Setter
    public static class CartItemInfo {
        private Long id;
        private Long productVariantId;
        private String productName;
        private String size;
        private String color;
        private String sku;
        private Double price;
        private Integer quantity;
        private Double subtotal;
    }
}