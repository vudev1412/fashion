package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fashion.backend_service.common.OrderStatus;
import vn.fashion.backend_service.exception.BadRequestException;
import vn.fashion.backend_service.exception.ResourceNotFoundException;
import vn.fashion.backend_service.model.Order;
import vn.fashion.backend_service.model.OrderItem;
import vn.fashion.backend_service.model.ProductVariant;
import vn.fashion.backend_service.model.User;
import vn.fashion.backend_service.model.request.OrderRequest;
import vn.fashion.backend_service.model.response.OrderResponse;
import vn.fashion.backend_service.repository.OrderRepository;
import vn.fashion.backend_service.repository.ProductVariantRepository;
import vn.fashion.backend_service.repository.UserRepository;
import vn.fashion.backend_service.service.OrderService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository productVariantRepository;

    @Override
    @Transactional
    public OrderResponse create(OrderRequest req) {
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User không tồn tại với id: " + req.getUserId()));

        Order order = new Order();
        order.setUser(user);
        order.setReceiverName(req.getReceiverName());
        order.setReceiverPhone(req.getReceiverPhone());
        order.setAddress(req.getAddress());
        order.setStatus(OrderStatus.PENDING);
        order = orderRepository.saveAndFlush(order);

        double totalPrice = 0;
        for (var itemReq : req.getItems()) {
            ProductVariant variant = productVariantRepository.findById(itemReq.getProductVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Variant không tồn tại với id: " + itemReq.getProductVariantId()));

            if (variant.getQuantity() < itemReq.getQuantity()) {
                throw new BadRequestException("Sản phẩm '" + variant.getSku() + "' không đủ số lượng trong kho");
            }

            // Trừ stock
            variant.setQuantity(variant.getQuantity() - itemReq.getQuantity());
            productVariantRepository.save(variant);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductVariant(variant);
            item.setQuantity(itemReq.getQuantity());
            item.setPrice(variant.getPrice());
            order.getItems().add(item);

            totalPrice += variant.getPrice() * itemReq.getQuantity();
        }

        order.setTotalPrice(totalPrice);

        return toResponse(orderRepository.findByIdWithItems(order.getId()).get());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return toResponse(findOrderWithItems(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getByUser(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable)
                .map(o -> toResponse(orderRepository.findByIdWithItems(o.getId()).orElse(o)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAll(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(o -> toResponse(orderRepository.findByIdWithItems(o.getId()).orElse(o)));
    }

    @Override
    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus status) {
        Order order = findOrderWithItems(id);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Không thể cập nhật đơn hàng đã hủy");
        }
        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new BadRequestException("Không thể cập nhật đơn hàng đã giao");
        }

        order.setStatus(status);
        return toResponse(orderRepository.findByIdWithItems(id).get());
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        Order order = findOrderWithItems(id);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BadRequestException("Chỉ có thể hủy đơn hàng ở trạng thái PENDING");
        }

        // Hoàn trả stock
        order.getItems().forEach(item -> {
            ProductVariant variant = item.getProductVariant();
            variant.setQuantity(variant.getQuantity() + item.getQuantity());
            productVariantRepository.save(variant);
        });

        order.setStatus(OrderStatus.CANCELLED);
    }

    // ============ PRIVATE HELPER ============

    private Order findOrderWithItems(Long id) {
        return orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Đơn hàng không tồn tại với id: " + id));
    }

    private OrderResponse toResponse(Order o) {
        OrderResponse res = new OrderResponse();
        res.setId(o.getId());
        res.setUserId(o.getUser().getId());
        res.setReceiverName(o.getReceiverName());
        res.setReceiverPhone(o.getReceiverPhone());
        res.setAddress(o.getAddress());
        res.setTotalPrice(o.getTotalPrice());
        res.setStatus(o.getStatus());

        List<OrderResponse.OrderItemInfo> items = o.getItems().stream().map(item -> {
            OrderResponse.OrderItemInfo info = new OrderResponse.OrderItemInfo();
            info.setId(item.getId());
            info.setProductVariantId(item.getProductVariant().getId());
            info.setSku(item.getProductVariant().getSku());
            info.setSize(item.getProductVariant().getSize());
            info.setColor(item.getProductVariant().getColor());
            info.setPrice(item.getPrice());
            info.setQuantity(item.getQuantity());
            info.setSubtotal(item.getPrice() * item.getQuantity());
            return info;
        }).toList();

        res.setItems(items);
        return res;
    }
}