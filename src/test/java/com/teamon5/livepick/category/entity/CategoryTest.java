package com.teamon5.livepick.category.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CategoryTest {

    @Test
    void create_시_식별자는_36자이고_최상위_활성_카테고리다() {
        Category category = Category.create("패션", "의류", 1);

        assertThat(category.getCategoryId()).hasSize(36);
        assertThat(category.getCategoryLevel()).isEqualTo(1);
        assertThat(category.getParentCategoryId()).isNull();
        assertThat(category.isActive()).isTrue();
        assertThat(category.getCategoryName()).isEqualTo("패션");
        assertThat(category.getCategoryDescription()).isEqualTo("의류");
        assertThat(category.getSortOrder()).isEqualTo(1);
        assertThat(category.isNew()).isTrue();
    }

    @Test
    void update_시_이름_설명_정렬순서만_바뀐다() {
        Category category = Category.create("패션", "의류", 1);
        String categoryId = category.getCategoryId();

        category.update("뷰티", "화장품", 3);

        assertThat(category.getCategoryId()).isEqualTo(categoryId);
        assertThat(category.getCategoryName()).isEqualTo("뷰티");
        assertThat(category.getCategoryDescription()).isEqualTo("화장품");
        assertThat(category.getSortOrder()).isEqualTo(3);
        assertThat(category.getCategoryLevel()).isEqualTo(1);
        assertThat(category.isActive()).isTrue();
    }

    @Test
    void activate와_deactivate로_활성_상태를_바꾼다() {
        Category category = Category.create("패션", null, 0);

        category.deactivate();
        assertThat(category.isActive()).isFalse();

        category.activate();
        assertThat(category.isActive()).isTrue();
    }
}
