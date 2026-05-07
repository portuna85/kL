# Kraft 로그 분석 및 운영 가이드

## 1. 분석 요약

최근 `logs/*.log`를 확인한 결과 주요 반복 패턴은 다음과 같았다.

| 분류 | 로그 패턴 | 원인 | 조치 |
|---|---|---|---|
| ERROR | `Schema validation: missing table [kraft_lotto.purchase_ticket]` | MariaDB 다중 DB를 JPA `schema`로 매핑해 Hibernate 검증이 테이블을 안정적으로 찾지 못할 수 있음 | 엔티티 `@Table(schema = ...)`를 `@Table(catalog = ...)`로 전환 |
| WARN | `Name 'pk_*' ignored for PRIMARY key` | MariaDB는 PRIMARY KEY 제약조건 이름을 보존하지 않아 Flyway 실행 시 경고 출력 | 마이그레이션의 named PK를 `PRIMARY KEY (...)` 형식으로 단순화 |
| WARN | `Using MariaDB 11.8 which is newer...` | 사용 중인 Flyway가 MariaDB 11.8 검증 전 버전 | 정보성 경고. Flyway 업그레이드 전까지 허용 |
| WARN | `ConversionRuleAction - [converterClass] attribute is deprecated` | Logback 최신 버전에서 `converterClass` 속성이 deprecated | `class` 속성으로 변경 |
| NOISE | Hibernate SQL/bind trace 과다 | local 기본값이 `show_sql=true`, bind `trace` | local 기본값을 `show_sql=false`, SQL/bind `info`로 낮춤 |

## 2. 로그 파일 구조

`logging.file.path` 아래에 현재 로그와 보관 로그를 분리한다.

```text
logs/
  current/
    kraft-debug.log
    kraft-info.log
    kraft-warn.log
    kraft-error.log
  archived/
    debug/
    info/
    warn/
    error/
```

테스트 프로파일은 `build/test-logs/current` 아래에 기록되도록 `application-test.yml`의 `logging.file.path`를 사용한다.

## 3. 레벨별 파일 정책

| 파일 | 필터 | 목적 |
|---|---|---|
| `kraft-debug.log` | 정확히 DEBUG | 개발 중 상세 흐름 |
| `kraft-info.log` | 정확히 INFO | 정상 상태와 주요 비즈니스 이벤트 |
| `kraft-warn.log` | 정확히 WARN | 즉시 장애는 아니지만 확인 필요한 이벤트 |
| `kraft-error.log` | 정확히 ERROR | 장애와 예외 스택트레이스 |

각 파일은 `LevelFilter`를 사용하므로 `info` 파일에 `warn/error`가 섞이지 않는다.

## 4. 민감정보 마스킹

`LogMaskingConverter`를 통해 다음 값은 로그 출력 전에 마스킹된다.

- `Authorization: Bearer ...`
- JSON `password` 필드
- JSON `rawPayload` 필드
- 이메일 주소 local-part

로그 메시지에는 가능하면 원문 토큰, 비밀번호, QR 원문을 직접 넣지 않는다.

## 5. 로컬 실행 권장값

IntelliJ에서 앱을 직접 실행하고 Docker Compose는 MariaDB만 실행한다.

- Active profile: `local`
- DB URL: `.env`의 `KRAFT_DB_LOCAL_URL`
- 로그 경로: `.env`의 `KRAFT_LOG_PATH` 또는 기본 `logs`

SQL 로그가 필요할 때만 IntelliJ Run Configuration 환경변수나 VM option으로 다음 값을 올린다.

```properties
logging.level.org.hibernate.SQL=debug
logging.level.org.hibernate.orm.jdbc.bind=trace
```

## 6. 검증 명령

```powershell
Set-Location -Path 'D:\workspace\spring\kraft'
$projectPath = (Get-Location).Path
docker run --rm -v "${projectPath}:/app" -w /app gradle:9.4.1-jdk25 gradle test --no-daemon
```

