package com.teamon5.livepick.category.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CategoryTest {

    @Test
    void create_시_외부_식별자는_36자이고_최상위_활성_카테고리다() {
        Category category = Category.create("패션", 1);

        assertThat(category.getCategoryUuid()).hasSize(36);
        assertThat(category.getCategoryId()).isNull();
        assertThat(category.getDepth()).isEqualTo(1);
        assertThat(category.getParentCategoryId()).isNull();
        assertThat(category.getStatus()).isEqualTo(CategoryStatus.ACTIVE);
        assertThat(category.getCategoryName()).isEqualTo("패션");
        assertThat(category.getDisplayOrder()).isEqualTo(1);
        assertThat(category.isActive()).isTrue();
    }

    @Test
    void update_시_이름과_노출_순서만_바뀐다() {
        Category category = Category.create("11111111-1111-1111-1111-111111111111", "패션", 1);

        category.update("뷰티", 3);

        assertThat(category.getCategoryUuid()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(category.getCategoryName()).isEqualTo("뷰티");
        assertThat(category.getDisplayOrder()).isEqualTo(3);
        assertThat(category.getDepth()).isEqualTo(1);
        assertThat(category.getStatus()).isEqualTo(CategoryStatus.ACTIVE);
    }

    @Test
    void changeStatus로_노출_상태를_바꾼다() {
        Category category = Category.create("패션", 0);

        category.changeStatus(CategoryStatus.INACTIVE);
        assertThat(category.isActive()).isFalse();

        category.changeStatus(CategoryStatus.ACTIVE);
        assertThat(category.isActive()).isTrue();
    }
}
