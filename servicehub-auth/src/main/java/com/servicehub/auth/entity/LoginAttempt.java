package com.servicehub.auth.entity;

import com.servicehub.auth.enums.LoginAttemptType;
import com.servicehub.common.entity.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Table(
        name = "login_attempts",
        indexes = {
                @Index(name = "idx_login_attempts_user_id", columnList = "user_id"),
                @Index(name = "idx_login_attempts_identifier", columnList = "username_or_identifier"),
                @Index(name = "idx_login_attempts_created_at", columnList = "created_at"),
                @Index(name = "idx_login_attempts_ip_address", columnList = "ip_address"),
                @Index(name = "idx_login_attempts_correlation_id", columnList = "correlation_id")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginAttempt extends BaseEntity {

    @Column(name = "user_id")
    private Long userId;

    @NotBlank(message = "Username or identifier is required")
    @Size(max = 255, message = "Username or identifier must not exceed 255 characters")
    @Column(
            name = "username_or_identifier",
            nullable = false,
            length = 255
    )
    private String usernameOrIdentifier;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "attempt_type",
            nullable = false,
            length = 30
    )
    private LoginAttemptType attemptType;

    @Column(nullable = false)
    private Boolean success = false;

    @Size(max = 500, message = "Failure reason must not exceed 500 characters")
    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    /**
     * PostgreSQL INET is mapped to String in Java.
     */
    @Size(max = 45, message = "IP address is invalid")
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Size(max = 2000, message = "User agent must not exceed 2000 characters")
    @Column(name = "user_agent", length = 2000)
    private String userAgent;

    @Size(max = 100, message = "Correlation ID must not exceed 100 characters")
    @Column(name = "correlation_id", length = 100)
    private String correlationId;



}
