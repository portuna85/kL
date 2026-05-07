-- ====================================================================
-- Kraft Lotto: 추천 / 당첨번호 / 구매티켓 / 당첨결과
--
-- 컬럼 타입 컨벤션
--   - 정수형은 모두 INT 사용.
--     TINYINT/SMALLINT 는 JDBC가 Types#TINYINT / Types#SMALLINT 로 보고하지만
--     JPA 엔티티의 Java int/Integer 는 Hibernate가 Types#INTEGER 를 기대하기
--     때문에 schema validate 단계에서 부팅이 실패함.
--     로또 도메인 수치(번호 1~45, 라인 수, 회차, match_count, rank 등)는 모두
--     INT 범위 내라 데이터 손실 없이 안전.
--   - boolean 은 BOOLEAN(=TINYINT(1)) 로 두며, MariaDB Dialect 에서 Hibernate가
--     Java boolean 매핑을 허용함.
-- ====================================================================

-- --------------------------------------------------------------------
-- 번호 추천 (배치 + 아이템)
-- --------------------------------------------------------------------
CREATE TABLE kraft_lotto.recommendation_batch (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    member_id       BIGINT       NOT NULL,
    mode            VARCHAR(20)  NOT NULL,
    requested_lines INT          NOT NULL,
    memo            VARCHAR(200) NULL,
    created_at      DATETIME(6)  NOT NULL,
    updated_at      DATETIME(6)  NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE kraft_lotto.recommendation_item (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    batch_id   BIGINT      NOT NULL,
    n1         INT         NOT NULL,
    n2         INT         NOT NULL,
    n3         INT         NOT NULL,
    n4         INT         NOT NULL,
    n5         INT         NOT NULL,
    n6         INT         NOT NULL,
    sum        INT         NOT NULL,
    odd_count  INT         NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_recommendation_item_batch
        FOREIGN KEY (batch_id) REFERENCES kraft_lotto.recommendation_batch (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_rec_batch_member ON kraft_lotto.recommendation_batch (member_id);
CREATE INDEX idx_rec_item_batch   ON kraft_lotto.recommendation_item  (batch_id);

-- 주의: member_id 는 kraft_core.member.id 를 가리키지만, 교차 스키마 FK 는 사용하지 않는다.
--       회원 삭제 처리는 애플리케이션 레벨 또는 별도 정책에서 처리.

-- --------------------------------------------------------------------
-- 회차별 당첨번호
-- --------------------------------------------------------------------
CREATE TABLE kraft_lotto.winning_number (
    round_no    INT         NOT NULL,
    n1          INT         NOT NULL,
    n2          INT         NOT NULL,
    n3          INT         NOT NULL,
    n4          INT         NOT NULL,
    n5          INT         NOT NULL,
    n6          INT         NOT NULL,
    bonus       INT         NOT NULL,
    drawn_at    DATE        NOT NULL,
    fetched_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (round_no)
);

CREATE INDEX idx_winning_number_drawn_at ON kraft_lotto.winning_number (drawn_at);

-- --------------------------------------------------------------------
-- 실물 구매 티켓 (QR 스캔 또는 수동 입력) + 행
-- --------------------------------------------------------------------
CREATE TABLE kraft_lotto.purchase_ticket (
    id             BIGINT         NOT NULL AUTO_INCREMENT,
    member_id      BIGINT         NOT NULL,
    round_no       INT            NOT NULL,
    raw_qr_hash    CHAR(64)       NOT NULL,
    raw_qr_cipher  VARBINARY(512) NULL,
    key_id         INT            NOT NULL DEFAULT 1,
    source         VARCHAR(20)    NOT NULL,
    scanned_at     DATETIME(6)    NOT NULL,
    created_at     DATETIME(6)    NOT NULL,
    updated_at     DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_purchase_ticket_raw_qr_hash UNIQUE (raw_qr_hash)
);

CREATE TABLE kraft_lotto.purchase_ticket_row (
    id        BIGINT  NOT NULL AUTO_INCREMENT,
    ticket_id BIGINT  NOT NULL,
    row_label CHAR(1) NOT NULL,
    n1        INT     NOT NULL,
    n2        INT     NOT NULL,
    n3        INT     NOT NULL,
    n4        INT     NOT NULL,
    n5        INT     NOT NULL,
    n6        INT     NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_purchase_ticket_row_ticket
        FOREIGN KEY (ticket_id) REFERENCES kraft_lotto.purchase_ticket (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_ticket_member     ON kraft_lotto.purchase_ticket     (member_id);
CREATE INDEX idx_ticket_row_ticket ON kraft_lotto.purchase_ticket_row (ticket_id);

-- --------------------------------------------------------------------
-- 당첨 결과 (추천 / 구매티켓 모두 합류; 폴리모픽)
--   source_type = RECOMMENDATION → source_id = recommendation_item.id
--   source_type = TICKET         → source_id = purchase_ticket_row.id
-- --------------------------------------------------------------------
CREATE TABLE kraft_lotto.winning_result (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    source_type  VARCHAR(20) NOT NULL,
    source_id    BIGINT      NOT NULL,
    round_no     INT         NOT NULL,
    match_count  INT         NOT NULL,
    bonus_match  BOOLEAN     NOT NULL DEFAULT FALSE,
    rank_no      INT         NULL,
    computed_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_winning_result_source_round UNIQUE (source_type, source_id, round_no)
);

CREATE INDEX idx_wr_source ON kraft_lotto.winning_result (source_type, source_id);
CREATE INDEX idx_wr_round  ON kraft_lotto.winning_result (round_no);

