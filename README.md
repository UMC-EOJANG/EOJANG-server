# 🐟 어장관리

낚시 활동을 기록하고, 잡은 물고기를 수집하며,
다른 낚시인들과 경험을 공유할 수 있는 낚시 기록 서비스입니다.

## 백엔드 팀원 및 역할 분담

| 팀원 | 역할 | 담당 기능 |
| --- | --- | --- |
| 윤샘 | BE Lead | 프로젝트 공통 설정, 인프라, 회원·인증, 약관, 친구, 커뮤니티, 신고, 알림 |
| 제이드 | BE | 출조, 낚시터, 조과 기록, 리포트, 통계, 어항, 경험치 및 배지 |
| 제이 | BE | 이미지 업로드 및 전처리, AI 어종 분석, 어종 도감, 어종별 규정 |

## 기술 스택

| 구분 | 기술 |
| --- | --- |
| Language | Java 25 (Eclipse Temurin) |
| Framework | Spring Boot 4.2.1 |
| Build | Gradle 9.9.4 |
| Database | PostgreSQL 18.7, Redis 8.12.2 |
| ORM | Spring Data JPA |
| Test | JUnit, Testcontainers |
| Infrastructure | Docker, Docker Compose |
| CI | GitHub Actions |
| DB Migration | Flyway |

## 프로젝트 구조

도메인별 패키지 구조를 사용하며, 각 도메인에 필요한 계층을 구성합니다.

```text
EOJANG-server
├── .github
│   ├── ISSUE_TEMPLATE
│   ├── workflows
│   └── PULL_REQUEST_TEMPLATE.md
├── gradle
│   └── wrapper
├── src
│   ├── main
│   │   ├── java/com/eojang
│   │   │   ├── common
│   │   │   │   ├── code
│   │   │   │   ├── config
│   │   │   │   ├── entity
│   │   │   │   ├── exception
│   │   │   │   └── response
│   │   │   └── EojangServerApplication.java
│   │   └── resources
│   │       ├── db/migration
│   │       │   └── V1__init_schema.sql
│   │       └── application.yaml
│   └── test
│       └── java/com/eojang
├── .env.example
├── build.gradle
├── compose.yaml
└── settings.gradle
```

### 패키지 구성

| 패키지 | 역할 |
| --- | --- |
| `common` | 공통 응답, 에러 코드, 예외 처리, 공통 설정 및 엔티티 |
| `domain` | 도메인별 비즈니스 로직 및 데이터 접근 |
| `security` | 인증·인가 및 보안 설정 |
| `infra` | 외부 API, Object Storage 등 외부 시스템 연동 |

각 도메인은 기능 구현 시 다음 구조를 기준으로 구성합니다.

```text
domain
└── member
    ├── controller
    ├── service
    ├── repository
    ├── entity
    ├── dto
    │   ├── request
    │   └── response
    └── code
```

## 로컬 실행 방법

### 실행 환경

- Eclipse Temurin JDK 25
- Docker Desktop

### 환경변수 설정

`.env.example`을 복사하여 `.env`를 생성합니다.

| OS | 명령어 |
| --- | --- |
| macOS | `cp .env.example .env` |
| Windows (PowerShell) | `Copy-Item .env.example .env` |

`POSTGRES_PASSWORD`를 입력하고, 필요에 따라 포트를 변경합니다.

### 서버 실행

```bash
docker compose up -d --wait
```

| 구분 | macOS | Windows (PowerShell) |
| --- | --- | --- |
| 서버 실행 | `./gradlew bootRun` | `.\gradlew.bat bootRun` |
| 빌드 및 테스트 | `./gradlew clean build` | `.\gradlew.bat clean build` |

테스트는 Testcontainers를 사용하므로 Docker가 실행 중이어야 합니다.

## API 문서

`local`, `dev` 프로필에서는 Swagger UI를 통해 API 명세를 확인하고
요청을 테스트할 수 있습니다.

| 구분 | 로컬 접속 주소 |
| --- | --- |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

## 데이터베이스 마이그레이션

데이터베이스 스키마 변경은 Flyway를 통해 관리합니다.

### 작성 규칙

- 경로는 `src/main/resources/db/migration`을 사용합니다.
- 파일명은 `V{버전}__{변경_내용}.sql` 형식을 사용합니다.
- 변경 내용은 영문 소문자와 snake_case로 작성합니다.
- 이미 공유 환경에 적용된 마이그레이션 파일은 수정하거나 삭제하지 않습니다.
- 스키마 변경이 필요한 경우 새로운 마이그레이션 파일을 추가합니다.
- 엔티티 변경에 따른 스키마 변경 사항은 동일한 PR에 포함합니다.

### 파일명 예시

- `V1__init_schema.sql`
- `V2__add_member_profile.sql`
- `V3__create_notification_index.sql`

### 버전 충돌 방지

- 마이그레이션 작성 전 최신 `dev` 브랜치의 버전을 확인합니다.
- 다음 버전 번호를 사용하여 작성합니다.
- PR 병합 전 최신 `dev` 브랜치를 반영하고 버전 중복 여부를 확인합니다.
- 버전이 중복된 경우 나중에 병합하는 작업자가 미공유 파일의 버전을 변경합니다.
- 변경 후 빌드 및 테스트를 통해 마이그레이션을 검증합니다.

### 버전 변경 후 로컬 DB 복구

이미 로컬 DB에 적용한 마이그레이션 파일의 버전을 변경하면
기존 마이그레이션 이력과의 불일치로 Flyway 검증이 실패할 수 있습니다.

1. 데이터 보존이 필요한 경우 사전에 필요한 데이터를 백업합니다.
2. 로컬 DB를 초기화하고 재생성합니다.
3. 서버를 실행하여 최신 마이그레이션을 적용합니다.
4. 마이그레이션이 정상적으로 적용되었는지 확인합니다.
5. 백업한 데이터가 있다면 기존 스키마와 Flyway 이력(`flyway_schema_history`)을 제외하고 필요한 데이터만 복원합니다.

> 공유 개발 및 운영 환경에서는 임의로 DB를 초기화하거나 마이그레이션 이력을 수정하지 않습니다.

## 브랜치 전략

| 브랜치 | 용도 |
| --- | --- |
| `main` | 운영 및 배포 |
| `dev` | 개발 통합 |
| `type/issue-feature` | 기능별 개발 및 유지보수 |

### 작업 흐름

1. 작업할 이슈를 생성합니다.
2. `dev`에서 작업 브랜치를 생성합니다.
3. 작업 완료 후 `dev`를 대상으로 Pull Request를 생성합니다.
4. 빌드 및 테스트 통과 후 리뷰어 1명 이상의 승인을 받아 병합합니다.
5. 배포 시 `dev`에서 `main`으로 Pull Request를 생성합니다.

모든 Pull Request는 `Create a merge commit` 방식으로 병합합니다.

### 브랜치 이름 예시

- `feat/12-login`
- `fix/15-token-expiration`
- `docs/18-update-readme`

## 개발 일정

| 기간 | 주요 작업 |
| --- | --- |
| 2026.12.28 ~ 2027.01.03 | 요구사항 분석, MVP 범위 확정, 협업 규칙 및 프로젝트 초기 설정 |
| 2027.01.04 ~ 2027.01.10 | ERD 확정, DB 마이그레이션, 엔티티 매핑 및 API 명세 작성 |
| 2027.01.11 ~ 2027.01.17 | MVP 핵심 기능 개발 (P0, P1) |
| 2027.01.18 ~ 2027.01.24 | 서버 배포, 프론트엔드 연동 및 MVP QA |
| 2027.01.25 ~ 2027.01.31 | 부가 기능 개발 (P2, P3) |
| 2027.02.01 ~ 2027.02.10 | 종합 QA, 오류 수정 및 서비스 안정화 |
