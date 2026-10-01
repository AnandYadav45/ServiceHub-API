package com.servicehub.crm.lead.entity;

import com.servicehub.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "address",
        indexes = {
                @Index(name = "idx_address_user_id", columnList = "user_id"),
                @Index(name = "idx_address_pin_code", columnList = "pin_code")
        }

)
@Getter @Setter
@NoArgsConstructor
public class Address extends BaseEntity {
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "address_line", nullable = false)
    private String addressLine1;

    @Column(name = "area",length = 150)
    private String area;

    @Column(name = "pin_code", nullable = false, length = 10)
    private String pinCode;

    @Column(name = "latitude", precision = 10, scale = 8)
    private Double latitude;

    @Column(name = "longitude", precision = 11, scale = 8)
    private Double longitude;
}
