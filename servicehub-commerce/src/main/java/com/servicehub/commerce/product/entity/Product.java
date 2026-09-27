package com.servicehub.commerce.product.entity;

import com.servicehub.commerce.product.enums.ProductCondition;
import com.servicehub.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Indexed;

import java.math.BigDecimal;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_products_brand_name", columnList = "brand_name", unique = true),
        @Index(name = "idx_products_model_name",columnList = "model_name" ),
        @Index(name = "idx_products_vendor_id", columnList = "vendor_id")
})
@Getter @Setter
@NoArgsConstructor
public class Product extends BaseEntity {

    @Column(name = "vendor_id", nullable = false)
    private Integer vendorId;   // CRM service now — a different deployable. Plain ID.

    @Column(name = "brand_name", nullable = false, length = 50)
    private String brandName;

    @Column(name = "model_name", nullable = false, length = 100)
    private String modelName;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_condition", nullable = false, length = 20)
    private ProductCondition condition;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;
}
