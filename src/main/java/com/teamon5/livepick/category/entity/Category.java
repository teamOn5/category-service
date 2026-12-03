package com.teamon5.livepick.category.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "product_category")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category implements Persistable<String> {

    private static final int ROOT_LEVEL = 1;

    @Id
    @Column(name = "category_id", nullable = false, updatable = false, length = 36)
    private String categoryId;

    // 1단계 구조라 항상 null, 단계 확장 시 사용
    @Column(name = "parent_category_id", length = 36)
    private String parentCategoryId;

    @Column(name = "category_name", nullable = false, length = 100, unique = true)
    private String categoryName;

    @Column(name = "category_description", length = 500)
    private String categoryDescription;

    @Column(name = "category_level", nullable = false)
    private int categoryLevel;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    // MySQL TINYINT(1)과 맞추기 위해 지정 (기본 매핑은 BIT)
    @JdbcTypeCode(SqlTypes.TINYINT)
    @Column(name = "is_active", nullable = false)
    private boolean active;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    private Category(String categoryName, String categoryDescription, int sortOrder) {
        this.categoryId = UUID.randomUUID().toString();
        this.parentCategoryId = null;
        this.categoryName = categoryName;
        this.categoryDescription = categoryDescription;
        this.categoryLevel = ROOT_LEVEL;
        this.sortOrder = sortOrder;
        this.active = true;
    }

    public static Category create(String categoryName, String categoryDescription, int sortOrder) {
        return new Category(categoryName, categoryDescription, sortOrder);
    }

    public void update(String categoryName, String categoryDescription, int sortOrder) {
        this.categoryName = categoryName;
        this.categoryDescription = categoryDescription;
        this.sortOrder = sortOrder;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    @Override
    public String getId() {
        return categoryId;
    }

    // ID를 직접 생성하므로, 저장 전(createdAt 없음)이면 새 엔티티로 판단해 merge 대신 persist 하도록 함
    @Override
    public boolean isNew() {
        return createdAt == null;
    }
}
