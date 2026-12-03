package com.teamon5.livepick.category.dto.request;

import com.teamon5.livepick.category.entity.CategoryStatus;
import jakarta.validation.constraints.NotNull;

public record CategoryStatusRequest(
        @NotNull CategoryStatus status
) {
}
