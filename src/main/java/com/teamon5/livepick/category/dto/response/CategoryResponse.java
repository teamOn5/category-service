package com.teamon5.livepick.category.dto.response;

import com.teamon5.livepick.category.entity.Category;
import com.teamon5.livepick.category.entity.CategoryStatus;

import java.time.LocalDateTime;

public record CategoryResponse(
        Long categoryId,
        String categoryUuid,
        Long parentCategoryId,
        String categoryName,
        int depth,
        int displayOrder,
        CategoryStatus status,
        Long version,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getCategoryId(),
                category.getCategoryUuid(),
                category.getParentCategoryId(),
                category.getCategoryName(),
                category.getDepth(),
                category.getDisplayOrder(),
                category.getStatus(),
                category.getVersion(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
