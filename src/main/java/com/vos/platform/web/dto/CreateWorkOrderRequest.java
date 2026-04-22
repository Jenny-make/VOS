package com.vos.platform.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

public record CreateWorkOrderRequest(
        @NotBlank String submitName,
        boolean urgent,
        @Valid @NotEmpty List<CallRecordItem> records
) {
    public record CallRecordItem(
            @NotBlank String calledNumber,
            @NotBlank String displayNumber,
            LocalDateTime callTime,
            boolean virtualCaller,
            String lineProviderName,
            String gatewayName
    ) {
    }
}

