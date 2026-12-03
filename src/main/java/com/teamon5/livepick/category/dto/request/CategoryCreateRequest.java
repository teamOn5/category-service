package com.teamon5.livepick.category.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryCreateRequest(
        @NotBlank @Size(max = 100) String categoryName,
        @Size(max = 500) String categoryDescription,
        @NotNull Integer sortOrder
) {
}
