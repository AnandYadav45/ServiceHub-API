package com.servicehub.crm.vendor.entity;

import com.servicehub.common.entity.BaseEntity;
import com.servicehub.crm.catalog.entity.SubCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "vendor_commission_rate",
indexes = {
        @Index(name = "idx_vendor_comm_rate_vendor_id",columnList = "vendor_id"),
        @Index(name = "idx_vendor_comm_rate_sub_category_id",columnList = "sub_category_id")
})
@Setter @Getter
@NoArgsConstructor
public class VendorCommissionRate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_category_id", nullable = false)
    private SubCategory subCategory;   // vendor and catalog are the same service now — real relation is correct

    @Column(name = "commission_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal commissionValue;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom = LocalDate.now();
}
