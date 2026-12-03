package com.teamon5.livepick.category.repository;

import com.teamon5.livepick.category.config.JpaAuditingConfig;
import com.teamon5.livepick.category.entity.Category;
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
        Category saved = categoryRepository.save(Category.create("패션", "의류", 2));
        entityManager.flush();
        entityManager.clear();

        Category found = categoryRepository.findById(saved.getCategoryId()).orElseThrow();

        assertThat(found.getCategoryId()).isEqualTo(saved.getCategoryId());
        assertThat(found.getParentCategoryId()).isNull();
        assertThat(found.getCategoryName()).isEqualTo("패션");
        assertThat(found.getCategoryDescription()).isEqualTo("의류");
        assertThat(found.getCategoryLevel()).isEqualTo(1);
        assertThat(found.getSortOrder()).isEqualTo(2);
        assertThat(found.isActive()).isTrue();
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
        assertThat(found.isNew()).isFalse();
    }

    @Test
    void 새_엔티티_저장은_select_없이_insert만_나간다() {
        Statistics statistics = entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        categoryRepository.save(Category.create("디지털", null, 0));
        entityManager.flush();

        assertThat(statistics.getEntityInsertCount()).isEqualTo(1);
        assertThat(statistics.getEntityLoadCount()).isZero();
        assertThat(statistics.getQueryExecutionCount()).isZero();
    }

    @Test
    void 같은_이름을_두_번_저장하면_unique_제약을_위반한다() {
        categoryRepository.save(Category.create("패션", null, 0));
        entityManager.flush();

        assertThatThrownBy(() -> {
            categoryRepository.save(Category.create("패션", "중복", 1));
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
    void 이름_중복_확인은_자기_자신을_제외한다() {
        Category first = categoryRepository.save(Category.create("패션", null, 0));
        Category second = categoryRepository.save(Category.create("뷰티", null, 1));
        entityManager.flush();

        assertThat(categoryRepository.existsByCategoryNameAndCategoryIdNot("패션", first.getCategoryId()))
                .isFalse();
        assertThat(categoryRepository.existsByCategoryNameAndCategoryIdNot("패션", second.getCategoryId()))
                .isTrue();
    }

    @Test
    void 목록은_정렬순서_다음_이름_오름차순이다() {
        categoryRepository.save(Category.create("식품", null, 2));
        categoryRepository.save(Category.create("뷰티", null, 1));
        categoryRepository.save(Category.create("패션", null, 1));
        entityManager.flush();
        entityManager.clear();

        List<String> names = categoryRepository.findAll().stream()
                .map(Category::getCategoryName)
                .toList();

        assertThat(names).containsExactly("뷰티", "패션", "식품");
    }

    @Test
    void 활성_여부_조회도_같은_정렬을_따른다() {
        Category hidden = Category.create("디지털", null, 0);
        hidden.deactivate();
        categoryRepository.save(hidden);
        categoryRepository.save(Category.create("식품", null, 2));
        categoryRepository.save(Category.create("패션", null, 1));
        entityManager.flush();
        entityManager.clear();

        List<String> activeNames = categoryRepository.findAllByActive(true).stream()
                .map(Category::getCategoryName)
                .toList();

        assertThat(activeNames).containsExactly("패션", "식품");
    }

    @Test
    void 생성된_컬럼이_product_category_DDL과_대응한다() {
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, IS_NULLABLE, COLUMN_DEFAULT
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_NAME = 'PRODUCT_CATEGORY'
                ORDER BY ORDINAL_POSITION
                """).getResultList();

        Map<String, Object[]> columns = rows.stream()
                .collect(Collectors.toMap(row -> String.valueOf(row[0]), row -> row));

        assertThat(columns.keySet()).containsExactlyInAnyOrder(
                "CATEGORY_ID",
                "PARENT_CATEGORY_ID",
                "CATEGORY_NAME",
                "CATEGORY_DESCRIPTION",
                "CATEGORY_LEVEL",
                "SORT_ORDER",
                "IS_ACTIVE",
                "CREATED_AT",
                "UPDATED_AT"
        );
        assertThat(nullable(columns, "CATEGORY_ID")).isEqualTo("NO");
        assertThat(nullable(columns, "PARENT_CATEGORY_ID")).isEqualTo("YES");
        assertThat(nullable(columns, "CATEGORY_NAME")).isEqualTo("NO");
        assertThat(nullable(columns, "CATEGORY_DESCRIPTION")).isEqualTo("YES");
        assertThat(length(columns, "CATEGORY_ID")).isEqualTo(36);
        assertThat(length(columns, "CATEGORY_NAME")).isEqualTo(100);
        assertThat(length(columns, "CATEGORY_DESCRIPTION")).isEqualTo(500);
        assertThat(defaultValue(columns, "CATEGORY_LEVEL")).isNull();
        assertThat(defaultValue(columns, "IS_ACTIVE")).isNull();
        assertThat(dataType(columns, "CATEGORY_ID")).isIn("CHARACTER VARYING", "VARCHAR", "CHAR");
        assertThat(dataType(columns, "IS_ACTIVE")).isIn("TINYINT", "BOOLEAN", "SMALLINT");
        assertThat(dataType(columns, "CREATED_AT")).matches(".*(TIMESTAMP|DATETIME).*");
        assertThat(dataType(columns, "CATEGORY_LEVEL")).isIn("INTEGER", "INT");

        @SuppressWarnings("unchecked")
        List<Object> uniqueConstraints = entityManager.createNativeQuery("""
                SELECT CONSTRAINT_TYPE
                FROM INFORMATION_SCHEMA.CONSTRAINTS
                WHERE TABLE_NAME = 'PRODUCT_CATEGORY'
                  AND CONSTRAINT_TYPE = 'UNIQUE'
                """).getResultList();
        assertThat(uniqueConstraints).isNotEmpty();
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

    private Object defaultValue(Map<String, Object[]> columns, String name) {
        return columns.get(name)[4];
    }
}
