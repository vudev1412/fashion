package vn.fashion.backend_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.fashion.backend_service.model.Payment;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrderId(Long orderId);
    boolean existsByOrderId(Long orderId);
}