# User Service API

Spring Boot 기반의 사용자 관리 API 서비스입니다.

## 기술 스택

- **Java**: 17
- **Spring Boot**: 3.5.7
- **Spring Data JPA**: 데이터베이스 연동
- **Spring Security**: 비밀번호 암호화
- **MySQL**: 데이터베이스
- **Lombok**: 보일러플레이트 코드 감소
- **Gradle**: 빌드 도구

## 데이터베이스 설정

### MySQL 연결 정보

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mannal
    username: admin
    password: VeryStrongPassword123!@#
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### Users 테이블 스키마

```sql
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(255) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('ROLE_ADMIN','ROLE_USER') NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_active` bit(1) NOT NULL,
  `is_super_user` tinyint(1) DEFAULT '0',
  `account_locked_until` datetime(6) DEFAULT NULL,
  `email_verified_at` datetime(6) DEFAULT NULL,
  `failed_login_attempts` int NOT NULL,
  `last_login_at` datetime(6) DEFAULT NULL,
  `last_login_ip` varchar(45) DEFAULT NULL,
  `status` enum('ACTIVE','DELETED','INACTIVE','PENDING_VERIFICATION','SUSPENDED') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
);
```

## 프로젝트 구조

```
src/main/java/com/example/user/
├── config/
│   └── SecurityConfig.java          # Spring Security 설정
├── controller/
│   └── UserController.java          # REST API 엔드포인트
├── dto/
│   ├── SignupDTO.java               # 회원가입 요청 DTO
│   └── UserApiResponse.java         # API 응답 포맷
├── entity/
│   ├── User.java                    # 사용자 엔티티
│   ├── Role.java                    # 역할 Enum
│   └── Status.java                  # 상태 Enum
├── repository/
│   └── UserRepository.java          # 데이터베이스 접근
└── service/
    └── UserService.java             # 비즈니스 로직
```

## 주요 기능

### 1. UserRepository (`/repository/UserRepository.java`)

사용자 데이터베이스 접근 계층

- `findByEmail(String email)`: 이메일로 사용자 찾기
- `existsByEmail(String email)`: 이메일 중복 체크

### 2. UserService (`/service/UserService.java`)

사용자 관련 비즈니스 로직

- `signup(SignupDTO signupDTO)`: 회원가입 처리
  - 이메일 중복 체크
  - 비밀번호 BCrypt 암호화
  - 기본값 설정 (role=ROLE_USER, status=ACTIVE, isActive=true)
  - 데이터베이스 저장

### 3. SecurityConfig (`/config/SecurityConfig.java`)

Spring Security 설정

- BCryptPasswordEncoder Bean 등록 (비밀번호 암호화)
- Spring Security 설정 (모든 엔드포인트 허용)
- CSRF 비활성화 (REST API 서버용)

### 4. UserController (`/controller/UserController.java`)

REST API 엔드포인트 제공

- `GET /api/users/health`: 헬스체크
- `POST /api/users/signup`: 회원가입

## API 명세

### 1. 헬스체크

서비스 상태를 확인합니다.

**요청**
```bash
GET /api/users/health
```

**응답 (200 OK)**
```json
{
  "status": "success",
  "message": "User service is running",
  "content": "OK"
}
```

### 2. 회원가입

새로운 사용자를 등록합니다.

**요청**
```bash
POST /api/users/signup
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123",
  "name": "홍길동"
}
```

**성공 응답 (201 Created)**
```json
{
  "status": "success",
  "message": "User registered successfully",
  "content": {
    "id": 1,
    "email": "test@example.com",
    "name": "홍길동",
    "password": null,
    "role": "ROLE_USER",
    "status": "ACTIVE",
    "isActive": true,
    "isSuperUser": false,
    "failedLoginAttempts": 0,
    "createdAt": "2025-11-01T01:20:00",
    "updatedAt": "2025-11-01T01:20:00"
  }
}
```

**실패 응답 (400 Bad Request)**
```json
{
  "status": "error",
  "message": "Email already exists: test@example.com",
  "content": null
}
```

**입력 검증 실패 (400 Bad Request)**
```json
{
  "status": "error",
  "message": "Email is required",
  "content": null
}
```

## 실행 방법

### 1. 프로젝트 빌드

```bash
./gradlew clean build
```

### 2. 애플리케이션 실행

```bash
./gradlew bootRun
```

또는

```bash
java -jar build/libs/user-0.0.1-SNAPSHOT.jar
```

### 3. 테스트

```bash
# 헬스체크
curl http://localhost:8080/api/users/health

# 회원가입
curl -X POST http://localhost:8080/api/users/signup \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123",
    "name": "홍길동"
  }'
```

## API 응답 포맷

모든 API 응답은 `UserApiResponse<T>` 형식을 따릅니다.

```json
{
  "status": "success" | "error",
  "message": "응답 메시지",
  "content": <데이터 또는 null>
}
```

### HTTP 상태 코드

- `200 OK`: 요청 성공
- `201 Created`: 리소스 생성 성공
- `400 Bad Request`: 잘못된 요청 (입력 검증 실패, 중복 이메일 등)
- `404 Not Found`: 리소스를 찾을 수 없음
- `500 Internal Server Error`: 서버 내부 오류

## 보안

- 비밀번호는 **BCrypt 알고리즘**으로 암호화하여 저장
- Spring Security를 통한 보안 설정
- API 응답 시 비밀번호 필드는 `null`로 반환

## 개발 환경 설정

### 필수 요구사항

- JDK 17 이상
- MySQL 8.0 이상
- Gradle 8.x

### 데이터베이스 준비

1. MySQL 서버 실행
2. `mannal` 데이터베이스 생성
3. `users` 테이블 생성 (위의 스키마 참고)
4. `application.yml`에 데이터베이스 연결 정보 설정

### application.yml 설정

```yaml
spring:
  application:
    name: user
  datasource:
    url: jdbc:mysql://localhost:3306/mannal
    username: admin
    password: VeryStrongPassword123!@#
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
    show-sql: true
```

## 문제 해결

### 404 에러 발생 시

1. 애플리케이션 재시작
2. 프로젝트 클린 빌드: `./gradlew clean build`
3. 캐시 삭제 후 재시작

### 데이터베이스 연결 실패 시

1. MySQL 서버가 실행 중인지 확인
2. 데이터베이스 이름, 사용자명, 비밀번호 확인
3. MySQL 포트 번호 확인 (기본: 3306)

## 라이선스

이 프로젝트는 데모 목적으로 작성되었습니다.