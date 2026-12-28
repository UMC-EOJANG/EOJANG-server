# 🐟 어장관리

낚시 활동을 기록하고, 잡은 물고기를 수집하며,
다른 낚시인들과 경험을 공유할 수 있는 낚시 기록 서비스입니다.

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

## 브랜치 전략

| 브랜치 | 용도 |
| --- | --- |
| `main` | 운영 및 배포 |
| `dev` | 개발 통합 |
| `type/issue-feature` | 기능별 개발 |

기능 개발 브랜치는 `dev`에서 분기하고,
작업 완료 후 `dev`를 대상으로 Pull Request를 생성합니다.
