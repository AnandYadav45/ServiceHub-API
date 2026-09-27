package com.servicehub.crm.catalog.entity;

import com.servicehub.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;


@Entity
@Table(name = "sub_category",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_sub_category_category_name",
                        columnNames = {"category_id", "subcategory_name"}
                ),
                @UniqueConstraint(
                        name = "uk_sub_category_category_slug",
                        columnNames = {"category_id", "slug_name-"}
                )
        })
@Getter @Setter
@NoArgsConstructor
public class SubCategory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "subcategory_name", nullable = false, length = 100)
    private String name;

    @Column(name = "slug_name", nullable = false, length = 100)
    private String slug;

    @Column(name = "requires_quote", nullable = false)
    private boolean requiresQuote = false;

    @Column(name = "base_price", precision = 12, scale = 2)
    private BigDecimal basePrice;
}
