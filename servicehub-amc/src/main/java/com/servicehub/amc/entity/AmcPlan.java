package com.servicehub.amc.entity;

import com.servicehub.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "amc_plan",indexes = {
        @Index(name = "idx_amc_plan_amc_plan_name",columnList = "amc_plan_name",unique = false)
})
@Getter @Setter
@NoArgsConstructor
public class AmcPlan extends BaseEntity {

    @Column(name = "amc_plan_name", nullable = false, length = 100)
    private String name;

    @Column(name = "duration_months", nullable = false)
    private Integer durationMonths = 12;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "included_visits", nullable = false)
    private Integer includedVisits;
}
