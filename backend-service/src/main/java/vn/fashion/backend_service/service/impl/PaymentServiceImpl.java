package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fashion.backend_service.common.OrderStatus;
import vn.fashion.backend_service.common.PaymentStatus;
import vn.fashion.backend_service.exception.BadRequestException;
import vn.fashion.backend_service.exception.ResourceNotFoundException;
import vn.fashion.backend_service.model.Order;
import vn.fashion.backend_service.model.Payment;
import vn.fashion.backend_service.model.request.PaymentRequest;
import vn.fashion.backend_service.model.response.PaymentResponse;
import vn.fashion.backend_service.repository.OrderRepository;
import vn.fashion.backend_service.repository.PaymentRepository;
import vn.fashion.backend_service.service.PaymentService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentResponse create(PaymentRequest req) {
        if (paymentRepository.existsByOrderId(req.getOrderId())) {
            throw new BadRequestException("Đơn hàng này đã có thanh toán");
        }

        Order order = orderRepository.findById(req.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng không tồn tại với id: " + req.getOrderId()));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Không thể thanh toán đơn hàng đã hủy");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalPrice());
        payment.setPaymentMethod(req.getPaymentMethod());
        payment.setTransactionCode(req.getTransactionCode());
        payment.setProvider(req.getProvider());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setIsRevoked(false); // khởi tạo rõ ràng

        return toResponse(paymentRepository.save(payment));
    }

    @Override
    @Transactional
    public PaymentResponse revokePayment(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment không tồn tại với id: " + id));

        if (Boolean.TRUE.equals(payment.getIsRevoked())) {
            throw new BadRequestException("Thanh toán này đã bị thu hồi trước đó");
        }
        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new BadRequestException("Chỉ có thể thu hồi thanh toán đã thành công");
        }

        payment.setIsRevoked(true);
        payment.setStatus(PaymentStatus.FAILED);

        // Hoàn trạng thái order về CONFIRMED → PENDING hoặc CANCELLED tùy nghiệp vụ
        Order order = payment.getOrder();
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        return toResponse(paymentRepository.save(payment));
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getByOrderId(Long orderId) {
        return toResponse(paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Chưa có thanh toán cho đơn hàng id: " + orderId)));
    }

    @Override
    @Transactional
    public PaymentResponse confirmPayment(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment không tồn tại với id: " + id));

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            throw new BadRequestException("Thanh toán này đã được xác nhận trước đó");
        }

        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());

        // Cập nhật trạng thái order sang CONFIRMED
        Order order = payment.getOrder();
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        return toResponse(paymentRepository.save(payment));
    }

    private PaymentResponse toResponse(Payment p) {
        PaymentResponse res = new PaymentResponse();
        res.setId(p.getId());
        res.setOrderId(p.getOrder().getId());
        res.setTransactionCode(p.getTransactionCode());
        res.setProvider(p.getProvider());
        res.setAmount(p.getAmount());
        res.setPaymentMethod(p.getPaymentMethod());
        res.setStatus(p.getStatus());
        res.setPaidAt(p.getPaidAt());
        res.setIsRevoked(p.getIsRevoked()); // thêm dòng này
        return res;
    }
}