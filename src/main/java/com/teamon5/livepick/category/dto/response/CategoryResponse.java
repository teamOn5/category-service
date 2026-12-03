package com.teamon5.livepick.category.dto.response;

import com.teamon5.livepick.category.entity.Category;

import java.time.LocalDateTime;

public record CategoryResponse(
        String categoryId,
        String parentCategoryId,
        String categoryName,
        String categoryDescription,
        int categoryLevel,
        int sortOrder,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getCategoryId(),
                category.getParentCategoryId(),
                category.getCategoryName(),
                category.getCategoryDescription(),
                category.getCategoryLevel(),
                category.getSortOrder(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
