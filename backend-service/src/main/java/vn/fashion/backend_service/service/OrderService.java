package vn.fashion.backend_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fashion.backend_service.common.OrderStatus;
import vn.fashion.backend_service.model.request.OrderRequest;
import vn.fashion.backend_service.model.response.OrderResponse;

public interface OrderService {
    OrderResponse create(OrderRequest req);
    OrderResponse getById(Long id);
    Page<OrderResponse> getByUser(Long userId, Pageable pageable);
    Page<OrderResponse> getAll(Pageable pageable);
    OrderResponse updateStatus(Long id, OrderStatus status);
    void cancel(Long id);
}