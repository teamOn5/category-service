CREATE TABLE category (
    category_id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '카테고리 내부 식별자',
    category_uuid       CHAR(36)     NOT NULL COMMENT '카테고리 외부 식별자',
    parent_category_id  BIGINT       NULL     COMMENT '상위 카테고리 내부 식별자',
    category_name       VARCHAR(50)  NOT NULL COMMENT '카테고리명',
    depth               INT          NOT NULL COMMENT '카테고리 깊이',
    display_order       INT          NOT NULL DEFAULT 0 COMMENT '노출 순서',
    status              VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' COMMENT '카테고리 상태',
    version             BIGINT       NOT NULL DEFAULT 0 COMMENT '낙관적 락',
    created_at          DATETIME(6)  NOT NULL COMMENT '등록 일시',
    updated_at          DATETIME(6)  NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (category_id),
    UNIQUE KEY uk_category_uuid (category_uuid)
);
