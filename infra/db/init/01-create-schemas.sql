-- ====================================================================
-- Kraft 초기 DB 세팅 — 3개 스키마 생성
-- 컨테이너 첫 기동 시 1회만 자동 실행됨
-- ====================================================================

CREATE DATABASE IF NOT EXISTS kraft_core
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS kraft_lotto
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS kraft_news
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 애플리케이션 사용자에게 모든 스키마 권한 부여
GRANT ALL PRIVILEGES ON kraft_core.*  TO 'kraft'@'%';
GRANT ALL PRIVILEGES ON kraft_lotto.* TO 'kraft'@'%';
GRANT ALL PRIVILEGES ON kraft_news.*  TO 'kraft'@'%';
FLUSH PRIVILEGES;
