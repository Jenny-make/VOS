package com.vos.platform.domain;

import com.vos.platform.common.enums.CallOrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "call_order")
public class CallOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String workOrderNumber;

    @Column(length = 64)
    private String calledNumber;

    @Column(length = 64)
    private String callerNumber;

    private LocalDateTime callTime;

    @Column(length = 64)
    private String lineProviderName;

    @Column(length = 128)
    private String gatewayName;

    @Column(nullable = false)
    private Boolean virtualCaller = Boolean.FALSE;

    @Column(length = 64)
    private String realCallerNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CallOrderStatus status;

    @Column(length = 64)
    private String checkResult;

    @Column(nullable = false)
    private Integer challengeCount = 0;

    @Column(nullable = false)
    private Integer applyBackfillCount = 0;
}
