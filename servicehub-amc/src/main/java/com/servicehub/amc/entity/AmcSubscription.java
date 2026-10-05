package com.servicehub.amc.entity;


import com.servicehub.amc.enums.AmcStatus;
import com.servicehub.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "amc_subscriptions",indexes = {
        @Index(name = "idx_amc_subscriptions_subscription_code",columnList = "subscription_code"),
        @Index(name = "idx_amc_subscriptions_customer_id",columnList = "customer_id"),
        @Index(name = "idx_amc_subscriptions_amc_plan_id",columnList = "amc_plan_id"),
        @Index(name = "idx_amc_subscriptions_status",columnList = "subscriptions_status")
})
@Getter
@Setter
@NoArgsConstructor
public class AmcSubscription extends BaseEntity {

    @Column(name = "subscription_code", nullable = false, unique = true, length = 20)
    private String subscriptionCode;

    @Column( name = "customer_id", nullable = false)
    private Long customerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "amc_plan_id", nullable = false)
    private AmcPlan amcPlan;   // same service — real relation

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "visits_used", nullable = false)
    private Integer visitsUsed = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "subscriptions_status", nullable = false, length = 20)
    private AmcStatus status = AmcStatus.ACTIVE;
}
