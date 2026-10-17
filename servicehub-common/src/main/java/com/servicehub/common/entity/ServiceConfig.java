package com.servicehub.common.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name ="service_config")
@Setter
@Getter
public class ServiceConfig extends BaseEntity {

    @Size(min = 1, max = 100)
    @Column(length = 100,name = "config_key",nullable = false)
    private String configKey;

    @Size(min = 1, max = 100)
    @Column(name = "config_value" ,nullable = false, length = 200)
    private String configValue;

    @Column(name = "is_active",nullable = false)
    private boolean isActive = false;





}
