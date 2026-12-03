CREATE TABLE product_category (
    category_id           CHAR(36)      NOT NULL COMMENT '카테고리 고유 식별자',
    parent_category_id    CHAR(36)      NULL     COMMENT '상위 카테고리 식별자',
    category_name         VARCHAR(100)  NOT NULL COMMENT '카테고리명',
    category_description  VARCHAR(500)  NULL     COMMENT '카테고리 설명',
    category_level        INT           NOT NULL DEFAULT 1 COMMENT '카테고리 단계',
    sort_order            INT           NOT NULL DEFAULT 0 COMMENT '카테고리 정렬 순서',
    is_active             TINYINT(1)    NOT NULL DEFAULT 1 COMMENT '카테고리 활성 여부',
    created_at            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '카테고리 등록 일시',
    updated_at            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '카테고리 수정 일시',
    PRIMARY KEY (category_id),
    UNIQUE KEY uk_product_category_name (category_name)
);
