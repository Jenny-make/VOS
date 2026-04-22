package com.vos.platform.web.dto;

import java.time.LocalDateTime;

public record RoutingProjectionResponse(
        Long id,
        String phoneNumber,
        String gatewayName,
        String lineProviderName,
        String operationType,
        String effectiveStatus,
        String sourceEventId,
        LocalDateTime lastSyncTime
) {
}

