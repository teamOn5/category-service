package com.teamon5.livepick.category.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.category.dto.request.CategoryActiveRequest;
import com.teamon5.livepick.category.dto.request.CategoryCreateRequest;
import com.teamon5.livepick.category.dto.request.CategoryUpdateRequest;
import com.teamon5.livepick.category.dto.response.CategoryResponse;
import com.teamon5.livepick.category.entity.Category;
import com.teamon5.livepick.category.error.CategoryErrorCode;
import com.teamon5.livepick.category.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryResponse create(CategoryCreateRequest request) {
        if (categoryRepository.existsByCategoryName(request.categoryName())) {
            throw new BusinessException(
                    CategoryErrorCode.CATEGORY_NAME_DUPLICATED,
                    "categoryName=" + request.categoryName()
            );
        }
        Category category = Category.create(
                request.categoryName(),
                request.categoryDescription(),
                request.sortOrder()
        );
        return CategoryResponse.from(categoryRepository.save(category));
    }

    public List<CategoryResponse> findAll(Boolean active) {
        List<Category> categories = active == null
                ? categoryRepository.findAll()
                : categoryRepository.findAllByActive(active);
        return categories.stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse findById(String categoryId) {
        return CategoryResponse.from(getCategory(categoryId));
    }

    public List<CategoryResponse> findActive() {
        return categoryRepository.findAllByActive(true).stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public CategoryResponse findActiveById(String categoryId) {
        Category category = getCategory(categoryId);
        if (!category.isActive()) {
            throw new BusinessException(
                    CategoryErrorCode.CATEGORY_NOT_FOUND,
                    "categoryId=" + categoryId
            );
        }
        return CategoryResponse.from(category);
    }

    @Transactional
    public CategoryResponse update(String categoryId, CategoryUpdateRequest request) {
        if (categoryRepository.existsByCategoryNameAndCategoryIdNot(request.categoryName(), categoryId)) {
            throw new BusinessException(
                    CategoryErrorCode.CATEGORY_NAME_DUPLICATED,
                    "categoryName=" + request.categoryName()
            );
        }
        Category category = getCategory(categoryId);
        category.update(request.categoryName(), request.categoryDescription(), request.sortOrder());
        return CategoryResponse.from(category);
    }

    @Transactional
    public CategoryResponse changeActive(String categoryId, CategoryActiveRequest request) {
        Category category = getCategory(categoryId);
        if (request.active()) {
            category.activate();
        } else {
            category.deactivate();
        }
        return CategoryResponse.from(category);
    }

    @Transactional
    public void delete(String categoryId) {
        categoryRepository.delete(getCategory(categoryId));
    }

    private Category getCategory(String categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessException(
                        CategoryErrorCode.CATEGORY_NOT_FOUND,
                        "categoryId=" + categoryId
                ));
    }
}
