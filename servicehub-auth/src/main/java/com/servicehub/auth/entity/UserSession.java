package com.servicehub.auth.entity;


import com.servicehub.auth.enums.UserSessionStatus;
import com.servicehub.common.entity.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "user_sessions",
        indexes = {
                @Index(name = "idx_user_sessions_user_id", columnList = "user_id"),
                @Index(name = "idx_user_sessions_status", columnList = "status"),
                @Index(name = "idx_user_sessions_last_seen_at", columnList = "last_seen_at"),
                @Index(name = "idx_user_sessions_created_at", columnList = "created_at")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSession extends BaseEntity {
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotBlank(message = "Session ID is required")
    @Size(
            min = 20,
            max = 255,
            message = "Session ID must be between 20 and 255 characters"
    )
    @Column(
            name = "session_id",
            nullable = false,
            unique = true,
            length = 255
    )
    private String sessionId;

    @Column(
            name = "login_at",
            nullable = false
    )
    private OffsetDateTime loginAt;

    @Column(name = "last_seen_at")
    private OffsetDateTime lastSeenAt;

    @Column(name = "logout_at")
    private OffsetDateTime logoutAt;

    @Size(max = 45, message = "IP address must not exceed 45 characters")
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Size(max = 2000, message = "User agent must not exceed 2000 characters")
    @Column(name = "user_agent", length = 2000)
    private String userAgent;

    @Size(max = 50, message = "Device type must not exceed 50 characters")
    @Column(name = "device_type", length = 50)
    private String deviceType;

    @Size(max = 100, message = "Browser must not exceed 100 characters")
    @Column(name = "browser", length = 100)
    private String browser;

    @Size(max = 100, message = "Operating system must not exceed 100 characters")
    @Column(name = "operating_system", length = 100)
    private String operatingSystem;

    @Size(max = 100, message = "Country must not exceed 100 characters")
    @Column(name = "country", length = 100)
    private String country;

    @Size(max = 100, message = "City must not exceed 100 characters")
    @Column(name = "city", length = 100)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 20
    )
    private UserSessionStatus status;
}
