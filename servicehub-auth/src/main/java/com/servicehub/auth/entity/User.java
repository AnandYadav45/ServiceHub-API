package com.servicehub.auth.entity;

import com.servicehub.common.entity.BaseEntity;
import com.servicehub.common.enums.UserRole;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "users",indexes = {
        @Index(name = "idx_users_email", columnList = "email"),
        @Index(name = "idx_users_phone_number", columnList = "phone_number"),
        @Index(name = "idx_users_email_status", columnList = "email, is_active"),
        @Index(name = "idx_users_role", columnList = "user_role")
})
@Setter @Getter
@NoArgsConstructor
public class User extends BaseEntity {

    @NotNull(message = "Name can't be null")
    @Column(name = "first_name",length = 150, nullable = false)
    private String firstName;

    @NotNull(message = "LastName can't be null")
    @Column(name = "last_name",length = 150, nullable = true)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role", nullable = false)
    private UserRole role = UserRole.CUSTOMER;

    @Column(name = "email", length = 50, nullable = true,unique = true)
    private String email;

    @Column(name = "phone_number", length = 20, unique = true)
    private String phoneNumber;

    @Column(name = "password", length = 255 )
    private String password;

    @Column(name = "is_active", nullable = false)
    private boolean isActive= true;

    @Transient
    private String fullName;
}
