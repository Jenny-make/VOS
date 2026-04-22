package com.vos.platform.domain;

import com.vos.platform.common.enums.WorkOrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "work_order")
public class WorkOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String orderNumber;

    @Column(length = 64)
    private String calledNumber;

    @Column(length = 1024)
    private String displayNumbers;

    @Column(length = 1024)
    private String callTimes;

    @Column(nullable = false)
    private Boolean urgent = Boolean.FALSE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private WorkOrderStatus status;

    private Long taskId;

    @Column(length = 64)
    private String submitName;

    private LocalDateTime submitTime;

    private LocalDateTime finishTime;
}

