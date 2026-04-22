package com.vos.platform.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "routing_projection")
public class RoutingProjection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String phoneNumber;

    @Column(nullable = false, length = 128)
    private String gatewayName;

    @Column(length = 64)
    private String lineProviderName;

    @Column(nullable = false, length = 32)
    private String operationType;

    @Column(nullable = false, length = 32)
    private String effectiveStatus;

    @Column(nullable = false, unique = true, length = 64)
    private String sourceEventId;

    @Column(nullable = false)
    private LocalDateTime lastSyncTime = LocalDateTime.now();
}

