package com.teamon5.livepick.category.repository;

import com.teamon5.livepick.category.config.JpaAuditingConfig;
import com.teamon5.livepick.category.entity.Category;
import com.teamon5.livepick.category.entity.CategoryStatus;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({JpaAuditingConfig.class, CategoryRepositoryImpl.class})
class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void 저장_후_조회하면_모든_컬럼과_등록_수정_시각이_채워진다() {
        Category saved = categoryRepository.save(Category.create("패션", 2));
        entityManager.flush();
        entityManager.clear();

        Category found = categoryRepository.findByCategoryUuid(saved.getCategoryUuid()).orElseThrow();

        assertThat(found.getCategoryId()).isNotNull();
        assertThat(found.getCategoryUuid()).isEqualTo(saved.getCategoryUuid());
        assertThat(found.getParentCategoryId()).isNull();
        assertThat(found.getCategoryName()).isEqualTo("패션");
        assertThat(found.getDepth()).isEqualTo(1);
        assertThat(found.getDisplayOrder()).isEqualTo(2);
        assertThat(found.getStatus()).isEqualTo(CategoryStatus.ACTIVE);
        assertThat(found.getVersion()).isNotNull();
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
    }

    @Test
    void 새_엔티티_저장은_select_없이_insert만_나간다() {
        Statistics statistics = entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        categoryRepository.save(Category.create("디지털", 0));
        entityManager.flush();

        assertThat(statistics.getEntityInsertCount()).isEqualTo(1);
        assertThat(statistics.getEntityLoadCount()).isZero();
        assertThat(statistics.getQueryExecutionCount()).isZero();
    }

    @Test
    void 같은_uuid를_두_번_저장하면_unique_제약을_위반한다() {
        String categoryUuid = "22222222-2222-2222-2222-222222222222";
        categoryRepository.save(Category.create(categoryUuid, "패션", 0));
        entityManager.flush();

        assertThatThrownBy(() -> {
            categoryRepository.save(Category.create(categoryUuid, "뷰티", 1));
            entityManager.flush();
        }).satisfies(thrown -> {
            Throwable current = thrown;
            boolean uniqueViolation = false;
            while (current != null) {
                if (current instanceof ConstraintViolationException
                        || current instanceof DataIntegrityViolationException) {
                    uniqueViolation = true;
                    break;
                }
                current = current.getCause();
            }
            assertThat(uniqueViolation).as(thrown.toString()).isTrue();
        });
    }

    @Test
    void 목록은_노출순서_다음_이름_오름차순이다() {
        categoryRepository.save(Category.create("식품", 2));
        categoryRepository.save(Category.create("뷰티", 1));
        categoryRepository.save(Category.create("패션", 1));
        entityManager.flush();
        entityManager.clear();

        List<String> names = categoryRepository.findAll().stream()
                .map(Category::getCategoryName)
                .toList();

        assertThat(names).containsExactly("뷰티", "패션", "식품");
    }

    @Test
    void 상태_조회도_같은_정렬을_따른다() {
        Category hidden = Category.create("디지털", 0);
        hidden.changeStatus(CategoryStatus.INACTIVE);
        categoryRepository.save(hidden);
        categoryRepository.save(Category.create("식품", 2));
        categoryRepository.save(Category.create("패션", 1));
        entityManager.flush();
        entityManager.clear();

        List<String> activeNames = categoryRepository.findAllByStatus(CategoryStatus.ACTIVE).stream()
                .map(Category::getCategoryName)
                .toList();

        assertThat(activeNames).containsExactly("패션", "식품");
    }

    @Test
    void 생성된_컬럼이_category_DDL과_대응한다() {
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, IS_NULLABLE
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_NAME = 'CATEGORY'
                ORDER BY ORDINAL_POSITION
                """).getResultList();

        Map<String, Object[]> columns = rows.stream()
                .collect(Collectors.toMap(row -> String.valueOf(row[0]), row -> row));

        assertThat(columns.keySet()).containsExactlyInAnyOrder(
                "CATEGORY_ID",
                "CATEGORY_UUID",
                "PARENT_CATEGORY_ID",
                "CATEGORY_NAME",
                "DEPTH",
                "DISPLAY_ORDER",
                "STATUS",
                "VERSION",
                "CREATED_AT",
                "UPDATED_AT"
        );
        assertThat(nullable(columns, "CATEGORY_ID")).isEqualTo("NO");
        assertThat(nullable(columns, "CATEGORY_UUID")).isEqualTo("NO");
        assertThat(nullable(columns, "PARENT_CATEGORY_ID")).isEqualTo("YES");
        assertThat(nullable(columns, "CATEGORY_NAME")).isEqualTo("NO");
        assertThat(nullable(columns, "DEPTH")).isEqualTo("NO");
        assertThat(nullable(columns, "STATUS")).isEqualTo("NO");
        assertThat(length(columns, "CATEGORY_UUID")).isEqualTo(36);
        assertThat(length(columns, "CATEGORY_NAME")).isEqualTo(50);
        assertThat(length(columns, "STATUS")).isEqualTo(20);
        assertThat(dataType(columns, "CATEGORY_ID")).isIn("BIGINT", "BIGINT UNSIGNED");
        assertThat(dataType(columns, "CATEGORY_UUID")).isIn("CHARACTER VARYING", "VARCHAR", "CHAR");
        assertThat(dataType(columns, "DEPTH")).isIn("INTEGER", "INT");
        assertThat(dataType(columns, "VERSION")).isIn("BIGINT", "BIGINT UNSIGNED");
        assertThat(dataType(columns, "CREATED_AT")).matches(".*(TIMESTAMP|DATETIME).*");
    }

    private String dataType(Map<String, Object[]> columns, String name) {
        return String.valueOf(columns.get(name)[1]);
    }

    private String nullable(Map<String, Object[]> columns, String name) {
        return String.valueOf(columns.get(name)[3]);
    }

    private Integer length(Map<String, Object[]> columns, String name) {
        Number length = (Number) columns.get(name)[2];
        return length == null ? null : length.intValue();
    }
}
