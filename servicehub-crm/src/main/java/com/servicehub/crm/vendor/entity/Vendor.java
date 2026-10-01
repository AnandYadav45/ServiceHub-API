package com.servicehub.crm.vendor.entity;


import com.servicehub.common.entity.BaseEntity;
import com.servicehub.common.enums.UserRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vendor",
indexes = {
        @Index(name = "idx_vendor_full_name", columnList = "full_name"),
        @Index(name = "idx_vendor_phone_number", columnList = "phone_number"),
        @Index(name = "idx_vendor_email", columnList = "email"),
        @Index(name = "idx_vendor_phone_number_active", columnList = "phone_number, active")
})
@Getter @Setter
@NoArgsConstructor
public class Vendor extends BaseEntity {

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "phone_number", nullable = false, unique = true, length = 15)
    private String phoneNumber;

    @Column(name = "email", unique = true, length = 150)
    private String email;

    @Column(name = "password", nullable = false, length = 150)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role", nullable = false, length = 20)
    private UserRole role = UserRole.CUSTOMER;

    @Column(name = "active", nullable = false)
    private boolean active = true;

}
