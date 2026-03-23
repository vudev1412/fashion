package vn.fashion.backend_service.model.response;

import lombok.Getter;
import lombok.Setter;
import vn.fashion.backend_service.common.OrderStatus;

import java.util.List;

@Getter
@Setter
public class OrderResponse {
    private Long id;
    private Long userId;
    private String receiverName;
    private String receiverPhone;
    private String address;
    private Double totalPrice;
    private OrderStatus status;
    private List<OrderItemInfo> items;

    @Getter @Setter
    public static class OrderItemInfo {
        private Long id;
        private Long productVariantId;
        private String sku;
        private String size;
        private String color;
        private Double price;
        private Integer quantity;
        private Double subtotal;
    }
}