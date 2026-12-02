# category-service

Livepick MSA의 Category Service입니다.

## 기술 스택 및 초기 설정

- Java 17
- Spring Boot 4.0.9
- Spring Cloud 2025.1.4
- Gradle Wrapper 9.6.0
- MySQL / Spring Data JPA
- Redis
- Kafka
- Eureka Client
- Springdoc OpenAPI
- Common Monitoring 0.2.0

`teamOn5/user-service`의 프로젝트 기본 설정과 패키지 규칙을 기준으로 초기화했습니다. User Service 전용 JWT, SMTP, 비밀번호 암호화 의존성은 제외했습니다.

## 현재 범위

현재 저장소에는 프로젝트 초기 설정만 포함되어 있습니다. Category Entity, CRUD API, Outbox, Scheduler 등 도메인 기능은 아직 구현하지 않았습니다.

## 실행 환경변수

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_DATA_REDIS_HOST`
- `SPRING_DATA_REDIS_PORT`
- `SPRING_DATA_REDIS_PASSWORD`
- `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`

GitHub Packages에서 공통 모듈을 내려받으려면 `GITHUB_USERNAME`, `GITHUB_TOKEN` (read:packages 권한)이 필요합니다.

## 로컬 빌드

```bash
./gradlew clean build
```

Windows:

```bat
gradlew.bat clean build
```

## 배포 기본값

- Docker 내부 포트: 8080
- EC2 외부 포트: 8103
- 데이터베이스: `category_db`
- Docker 이미지: `${DOCKER_USERNAME}/category-service`

배포 전 인프라에 `category_db`가 생성되어 있는지, GitHub Actions Secrets 및 EC2 포트 허용 정책이 설정되어 있는지 확인해야 합니다.
