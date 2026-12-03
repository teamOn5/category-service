# category-service

Livepick MSA의 Category Service입니다.

## 기술 스택

- Java 17
- Spring Boot 4.1.2
- Spring Cloud 2025.1.5
- Gradle Wrapper 9.6.0
- MySQL / Spring Data JPA
- Eureka Client
- common-core 0.1.0
- common-web 0.1.0
- common-monitoring 0.1.2

shop-service의 프로젝트 구조를 기준으로 초기화했습니다. Redis, MongoDB, Kafka는 사용하지 않습니다.

## 현재 범위

프로젝트 초기 설정만 포함되어 있습니다. Category Entity, Repository, CRUD API는 다음 작업입니다.

## 실행 환경변수

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`

GitHub Packages에서 공통 모듈을 받으려면 `GITHUB_USERNAME`, `GITHUB_TOKEN`(read:packages)이 필요합니다.

## 로컬 빌드

```bash
./gradlew clean build
```

Windows:

```bat
gradlew.bat clean build
```

## 배포

- 애플리케이션 포트: 8327
- 데이터베이스: `category_db`
- Docker 이미지: `${DOCKER_USERNAME}/category-service`
- 운영 compose: `docker-compose.prod.yml`
