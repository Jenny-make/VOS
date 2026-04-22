package com.vos.platform.web.dto;

import com.vos.platform.common.enums.CallOrderStatus;
import com.vos.platform.common.enums.WorkOrderStatus;

import java.time.LocalDateTime;
import java.util.List;

public record WorkOrderResponse(
        Long id,
        String orderNumber,
        WorkOrderStatus status,
        boolean urgent,
        String submitName,
        LocalDateTime submitTime,
        LocalDateTime finishTime,
        List<CallOrderView> callOrders
) {
    public record CallOrderView(
            Long id,
            String calledNumber,
            String callerNumber,
            LocalDateTime callTime,
            boolean virtualCaller,
            String lineProviderName,
            String gatewayName,
            String realCallerNumber,
            CallOrderStatus status,
            String checkResult
    ) {
    }
}

