package vn.fashion.backend_service.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import vn.fashion.backend_service.common.PaymentMethod;

@Getter
@Setter
public class PaymentRequest {

    @NotNull(message = "Order không được để trống")
    private Long orderId;

    @NotNull(message = "Phương thức thanh toán không được để trống")
    private PaymentMethod paymentMethod;

    private String transactionCode;
    private String provider;
}