package vn.fashion.backend_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fashion.backend_service.common.OrderStatus;
import vn.fashion.backend_service.model.request.OrderRequest;
import vn.fashion.backend_service.model.response.OrderResponse;
import vn.fashion.backend_service.service.OrderService;
import vn.fashion.backend_service.util.annotation.ApiMessage;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ApiMessage("Tạo đơn hàng thành công")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(req));
    }

    @GetMapping("/{id}")
    @ApiMessage("Lấy đơn hàng thành công")
    public ResponseEntity<OrderResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @GetMapping("/user/{userId}")
    @ApiMessage("Lấy đơn hàng theo user thành công")
    public ResponseEntity<Page<OrderResponse>> getByUser(@PathVariable Long userId, Pageable pageable) {
        return ResponseEntity.ok(orderService.getByUser(userId, pageable));
    }

    @GetMapping
    @ApiMessage("Lấy danh sách đơn hàng thành công")
    public ResponseEntity<Page<OrderResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(orderService.getAll(pageable));
    }

    @PatchMapping("/{id}/status")
    @ApiMessage("Cập nhật trạng thái đơn hàng thành công")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id,
                                                      @RequestParam OrderStatus status) {
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }

    @PatchMapping("/{id}/cancel")
    @ApiMessage("Hủy đơn hàng thành công")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return ResponseEntity.ok(null);
    }
}