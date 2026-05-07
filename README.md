# Kraft (통합 플랫폼)

> **Lotto**와 **News** 기능을 통합한 Spring Boot 모놀리식 플랫폼입니다.  
> 사용자가 로또 번호를 생성·관리하고, IT 관련 뉴스를 제공받을 수 있는 통합 환경을 지향합니다.

---

## 🛠 기술 스택

| 분류 | 기술 |
|---|---|
| **Language** | Java 25 |
| **Framework** | Spring Boot 4.0.6 |
| **Build** | Gradle (Kotlin DSL) |
| **Database** | MariaDB (3개 스키마: `kraft_core`, `kraft_lotto`, `kraft_news`) |
| **ORM / Migration** | Spring Data JPA + Flyway |
| **Security** | Spring Security + JWT (JJWT 0.12.6) |
| **Encryption** | AES-256-GCM (QR 데이터 보호), SHA-256 (해시) |
| **Infra** | Docker Compose, GitHub Actions |

---

## 🏗 프로젝트 구조

프로젝트는 3개의 주요 서브시스템으로 구성되어 있습니다.

- **Core (`com.kraft.core`)**: 회원 관리, JWT 기반 인증, 공통 유틸리티(암호화, 예외 처리, 로깅).
- **Lotto (`com.kraft.lotto`)**: 
    - 로또 번호 추천 (Quick, Constraint, Coverage 모드 지원).
    - QR 코드 스캔 및 수동 입력을 통한 구매 티켓 등록.
    - 동행복권 API 연동을 통한 당첨 번호 조회 및 자동 매칭.
- **News (`com.kraft.news`)**: 
    - IT 뉴스 기사 작성, 관리 및 태그 시스템.
    - 슬러그(Slug) 기반의 SEO 친화적인 URL 지원.
    - 티스트리/네이버 블로그 발행 관리 기능.

---

## 🚀 주요 기능

### 1. 회원 및 인증 (Core)
- JWT를 이용한 Stateless 인증 체계.
- 회원가입, 로그인 및 내 정보 조회.
- 로그 마스킹을 통한 보안 강화 (토큰, 비밀번호 등 보호).

### 2. 로또 관리 (Lotto)
- **번호 추천**: 
    - `Quick`: 단순 랜덤 생성.
    - `Constraint`: 포함/제외 번호 및 중복 제한 적용.
    - `Coverage`: 번호 조합의 커버리지를 고려한 생성.
- **구매 관리**: QR 코드를 파싱하여 티켓을 등록하며, AES-256-GCM으로 안전하게 저장됩니다.
- **당첨 확인**: 매주 토요일 당첨 번호를 자동으로 수집(Cron)하고 구매한 티켓의 당첨 여부를 계산합니다.

### 3. IT 뉴스 (News)
- 마크다운 기반의 기사 작성 및 관리.
- 카테고리별 분류 및 태그 검색 기능.
- 기사 상태 관리 (DRAFT, PUBLISHED, ARCHIVED).

---

## ⚙️ 실행 방법

### 1. 환경 설정
프로젝트 루트에 `.env` 파일을 생성하고 필요한 환경 변수를 설정합니다.
```bash
KRAFT_JWT_SECRET=your_jwt_secret_key
KRAFT_AES_KEY=your_aes_encryption_key
KRAFT_CORS_ORIGINS=http://localhost:3000
```

### 2. DB 기동
Docker Compose를 사용하여 MariaDB를 실행합니다.
```bash
docker compose up -d db
```

### 3. 애플리케이션 실행
```bash
./gradlew bootRun
```
애플리케이션은 기본적으로 `8080` 포트에서 실행됩니다.

---

## 📝 API 문서

- **Auth**: `/api/auth/signup`, `/api/auth/login`, `/api/auth/me`
- **Lotto**:
    - 추천: `/api/lotto/recommendations`
    - 티켓: `/api/lotto/tickets/qr`, `/api/lotto/tickets/manual`
    - 당첨번호: `/api/lotto/winning-numbers`
- **News**: `/api/news/articles`, `/api/news/tags`

---

## 📜 라이선스
Private - Steve (Bae Jin-seok) 개인 프로젝트.
