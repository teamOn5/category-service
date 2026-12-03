package com.teamon5.livepick.category.repository;

import com.teamon5.livepick.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryJpaRepository extends JpaRepository<Category, String> {

    List<Category> findAllByOrderBySortOrderAscCategoryNameAsc();

    List<Category> findAllByActiveOrderBySortOrderAscCategoryNameAsc(boolean active);

    boolean existsByCategoryName(String categoryName);

    boolean existsByCategoryNameAndCategoryIdNot(String categoryName, String categoryId);
}
