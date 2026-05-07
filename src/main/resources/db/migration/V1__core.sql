-- ====================================================================
-- Kraft Core: 공유 회원 도메인
-- 모든 서브시스템(lotto, news)이 공유하는 단일 회원 테이블.
-- ====================================================================

CREATE TABLE kraft_core.member (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_member_email UNIQUE (email)
);

