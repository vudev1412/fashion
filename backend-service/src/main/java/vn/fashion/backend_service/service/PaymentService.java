package vn.fashion.backend_service.service;

import vn.fashion.backend_service.model.request.PaymentRequest;
import vn.fashion.backend_service.model.response.PaymentResponse;

public interface PaymentService {
    PaymentResponse create(PaymentRequest req);
    PaymentResponse getByOrderId(Long orderId);
    PaymentResponse confirmPayment(Long id);
    PaymentResponse revokePayment(Long id);
}