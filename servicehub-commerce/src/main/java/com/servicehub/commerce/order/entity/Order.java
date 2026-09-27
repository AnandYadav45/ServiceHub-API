package com.servicehub.commerce.order.entity;

import com.servicehub.commerce.product.enums.OrderStatus;
import com.servicehub.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_orders_order_code",columnList = "order_code",unique = true),
        @Index(name = "idx_orders_customer_id",columnList = "customer_id",unique = false),
        @Index(name = "idx_orders_order_status",columnList = "order_status",unique = false)
})
@Getter @Setter
@NoArgsConstructor
public class Order extends BaseEntity {

    @Column(name = "order_code", nullable = false, unique = true, length = 20)
    private String orderCode;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;         // auth service — plain ID

    @Column(name = "delivery_address_id", nullable = false)
    private Long deliveryAddressId;  // CRM service — plain ID

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

}
