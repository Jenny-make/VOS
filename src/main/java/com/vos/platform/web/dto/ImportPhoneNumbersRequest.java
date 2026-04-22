package com.vos.platform.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ImportPhoneNumbersRequest(
        @NotEmpty List<@NotBlank String> phoneNumbers,
        String lineProviderName,
        String tenantShortName,
        String businessType
) {
}

