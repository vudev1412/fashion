package vn.fashion.backend_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import vn.fashion.backend_service.common.OrderStatus;
import vn.fashion.backend_service.common.ProductStatus;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_orders_user", columnList = "user_id"),
        @Index(name = "idx_orders_status", columnList = "status")
})
@Getter
@Setter
public class Order extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double totalPrice;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    // snapshot address
    private String receiverName;
    private String receiverPhone;
    private String address;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items = new ArrayList<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    private Payment payment;
}