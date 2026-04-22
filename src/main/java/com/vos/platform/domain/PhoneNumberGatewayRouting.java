package com.vos.platform.domain;

import com.vos.platform.common.enums.RoutingStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "phone_number_gateway_routing")
public class PhoneNumberGatewayRouting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long phoneId;

    @Column(nullable = false, length = 128)
    private String gatewayName;

    @Column(length = 32)
    private String ruleType = "DEFAULT";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RoutingStatus status;
}
