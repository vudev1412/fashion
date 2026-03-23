package vn.fashion.backend_service.model.response;

import lombok.Getter;
import lombok.Setter;
import vn.fashion.backend_service.common.PaymentMethod;
import vn.fashion.backend_service.common.PaymentStatus;

import java.time.LocalDateTime;

@Getter
@Setter
public class PaymentResponse {
    private Long id;
    private Long orderId;
    private String transactionCode;
    private String provider;
    private Double amount;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private Boolean isRevoked;
    private LocalDateTime paidAt;
}