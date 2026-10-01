package com.servicehub.commerce.mapper;

import com.servicehub.commerce.order.dto.OrderResponse;
import com.servicehub.commerce.order.entity.Order;
import com.servicehub.commerce.order.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderResponse toResponse(Order order);

    List<OrderResponse.OrderItemResponse> toItemResponses(List<OrderItem> items);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productBrand", source = "product.brandName")
    @Mapping(target = "productModel", source = "product.modelName")
    @Mapping(target = "unitPrice", source = "unitPriceSnapshot")
    OrderResponse.OrderItemResponse toItemResponse(OrderItem item);
}
