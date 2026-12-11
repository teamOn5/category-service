package com.teamon5.livepick.category.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "category")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {

    private static final int ROOT_DEPTH = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id", nullable = false, updatable = false)
    private Long categoryId;

    @Column(name = "category_uuid", nullable = false, updatable = false, length = 36, unique = true)
    private String categoryUuid;

    @Column(name = "parent_category_id")
    private Long parentCategoryId;

    @Column(name = "category_name", nullable = false, length = 50)
    private String categoryName;

    @Column(name = "depth", nullable = false)
    private int depth;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private CategoryStatus status;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime updatedAt;

    private Category(String categoryUuid, String categoryName, int displayOrder) {
        this.categoryUuid = categoryUuid;
        this.parentCategoryId = null;
        this.categoryName = categoryName;
        this.depth = ROOT_DEPTH;
        this.displayOrder = displayOrder;
        this.status = CategoryStatus.ACTIVE;
    }

    public static Category create(String categoryName, int displayOrder) {
        return new Category(UUID.randomUUID().toString(), categoryName, displayOrder);
    }

    public static Category create(String categoryUuid, String categoryName, int displayOrder) {
        return new Category(categoryUuid, categoryName, displayOrder);
    }

    public void update(String categoryName, int displayOrder) {
        this.categoryName = categoryName;
        this.displayOrder = displayOrder;
    }

    public void changeStatus(CategoryStatus status) {
        this.status = status;
    }

    public boolean isActive() {
        return status == CategoryStatus.ACTIVE;
    }
}
