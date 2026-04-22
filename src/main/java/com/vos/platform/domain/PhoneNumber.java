package com.vos.platform.domain;

import com.vos.platform.common.enums.RoutingStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "phone_number")
public class PhoneNumber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String phoneNumber;

    @Column(length = 64)
    private String lineProviderName;

    @Column(length = 64)
    private String tenantShortName;

    @Column(length = 64)
    private String businessType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RoutingStatus status = RoutingStatus.READY;
}
