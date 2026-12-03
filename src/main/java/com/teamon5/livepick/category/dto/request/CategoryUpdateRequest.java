package com.teamon5.livepick.category.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryUpdateRequest(
        @NotBlank @Size(max = 50) String categoryName,
        @NotNull Integer displayOrder
) {
}
