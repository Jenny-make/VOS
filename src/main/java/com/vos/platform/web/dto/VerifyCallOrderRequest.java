package com.vos.platform.web.dto;

import jakarta.validation.constraints.NotBlank;

public record VerifyCallOrderRequest(
        @NotBlank String realCallerNumber,
        @NotBlank String checkResult
) {
}

