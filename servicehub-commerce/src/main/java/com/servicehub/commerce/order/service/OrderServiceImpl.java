package com.servicehub.commerce.order.service;

import com.servicehub.commerce.mapper.OrderMapper;
import com.servicehub.commerce.order.dto.OrderResponse;
import com.servicehub.commerce.order.dto.OrderSaveRequest;
import com.servicehub.commerce.order.entity.Order;
import com.servicehub.commerce.order.entity.OrderItem;
import com.servicehub.commerce.order.repository.OrderRepository;
import com.servicehub.commerce.product.entity.Product;
import com.servicehub.commerce.product.enums.OrderStatus;
import com.servicehub.commerce.product.repository.ProductRepository;
import com.servicehub.common.exception.UnauthorizedException;
import com.servicehub.common.security.CurrentUser;
import com.servicehub.common.util.CodeGeneratorUtil;
import com.servicehub.common.exception.BusinessValidationException;
import com.servicehub.common.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService{
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderRepository orderRepository, ProductRepository productRepository, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderMapper = orderMapper;
    }

    @Override
    @Transactional
    public OrderResponse createOrUpdate(OrderSaveRequest request) {
        Long currentUserId =  CurrentUser.getUserId();
        if (currentUserId == null) {
            log.error("Current user id is null, Unauthorized Exception");
            throw new UnauthorizedException(
                    HttpStatus.UNAUTHORIZED,
                    "SECURITY-401-003",
                    "Authentication required"
            );
        }
        Order order;
        boolean isCreate = request.id() == null;
        if (isCreate) {
            log.info("Creating new order !!!");
            order = new Order();
            order.setCustomerId(currentUserId);
            order.setOrderCode(CodeGeneratorUtil.generate("ORD"));
            order.setStatus(OrderStatus.PENDING);
        } else {
            log.info("Updating existing order of OrderId: {}", request.id());
            order = orderRepository.findById(request.id())
                    .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND, "COMMERCE-404-002", "Order does not exist with orderId: " + request.id()));

            if (!order.getCustomerId().equals(currentUserId)) {
                throw new ResourceNotFoundException(HttpStatus.NOT_FOUND, "COMMERCE-404-002", "Order does not exist with orderId: " + request.id());
            }
        }

        order.setDeliveryAddressId(request.deliveryAddressId());

        List<OrderItem> newItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderSaveRequest.OrderItemRequest itemRequest : request.items()) {
            log.info("Order request for ");
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND, "COMMERCE-404-001", "Product not found: " + itemRequest.productId()));

            if (product.getStockQuantity() < itemRequest.quantity()) {
                throw new BusinessValidationException(HttpStatus.BAD_REQUEST, "COMMERCE-400-001",
                        "Insufficient stock for product " + product.getId() + " — requested " + itemRequest.quantity()
                                + ", available " + product.getStockQuantity());
            }

            // Decremented inside the SAME transaction as the order — if anything later in this
            // method throws, the stock decrement rolls back with it, not left half-applied
            product.setStockQuantity(product.getStockQuantity() - itemRequest.quantity());
            productRepository.save(product);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(itemRequest.quantity());
            item.setUnitPriceSnapshot(product.getPrice());   // captured now — never re-read later, even if price changes tomorrow
            newItems.add(item);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));
        }

        order.getItems().addAll(newItems);
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }
}
