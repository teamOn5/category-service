package com.teamon5.livepick.category.repository;

import com.teamon5.livepick.category.entity.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryRepositoryImpl implements CategoryRepository {

    private final CategoryJpaRepository categoryJpaRepository;

    @Override
    public Category save(Category category) {
        return categoryJpaRepository.save(category);
    }

    @Override
    public Optional<Category> findById(String categoryId) {
        return categoryJpaRepository.findById(categoryId);
    }

    @Override
    public List<Category> findAll() {
        return categoryJpaRepository.findAllByOrderBySortOrderAscCategoryNameAsc();
    }

    @Override
    public List<Category> findAllByActive(boolean active) {
        return categoryJpaRepository.findAllByActiveOrderBySortOrderAscCategoryNameAsc(active);
    }

    @Override
    public boolean existsByCategoryName(String categoryName) {
        return categoryJpaRepository.existsByCategoryName(categoryName);
    }

    @Override
    public boolean existsByCategoryNameAndCategoryIdNot(String categoryName, String categoryId) {
        return categoryJpaRepository.existsByCategoryNameAndCategoryIdNot(categoryName, categoryId);
    }

    @Override
    public void delete(Category category) {
        categoryJpaRepository.delete(category);
    }
}
