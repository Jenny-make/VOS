package com.vos.platform.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record LifecycleTaskRequest(
        @NotEmpty List<@NotBlank String> phoneNumbers,
        @NotBlank String gatewayName,
        String lineProviderName,
        String tenantShortName,
        String remoteIp,
        String operator
) {
}

