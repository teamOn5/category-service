package com.teamon5.livepick.category.repository;

import com.teamon5.livepick.category.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    Category save(Category category);

    Optional<Category> findById(String categoryId);

    List<Category> findAll();

    List<Category> findAllByActive(boolean active);

    boolean existsByCategoryName(String categoryName);

    boolean existsByCategoryNameAndCategoryIdNot(String categoryName, String categoryId);

    void delete(Category category);
}
