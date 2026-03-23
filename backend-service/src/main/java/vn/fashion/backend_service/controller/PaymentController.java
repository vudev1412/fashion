package vn.fashion.backend_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fashion.backend_service.model.request.PaymentRequest;
import vn.fashion.backend_service.model.response.PaymentResponse;
import vn.fashion.backend_service.service.PaymentService;
import vn.fashion.backend_service.util.annotation.ApiMessage;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @ApiMessage("Tạo thanh toán thành công")
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody PaymentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.create(req));
    }

    @GetMapping("/order/{orderId}")
    @ApiMessage("Lấy thanh toán theo đơn hàng thành công")
    public ResponseEntity<PaymentResponse> getByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getByOrderId(orderId));
    }

    @PatchMapping("/{id}/confirm")
    @ApiMessage("Xác nhận thanh toán thành công")
    public ResponseEntity<PaymentResponse> confirmPayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.confirmPayment(id));
    }
    @PatchMapping("/{id}/revoke")
    @ApiMessage("Thu hồi thanh toán thành công")
    public ResponseEntity<PaymentResponse> revokePayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.revokePayment(id));
    }
}