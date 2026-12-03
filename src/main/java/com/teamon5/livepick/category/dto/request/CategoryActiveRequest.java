package com.teamon5.livepick.category.dto.request;

import jakarta.validation.constraints.NotNull;

public record CategoryActiveRequest(
        @NotNull Boolean active
) {
}
