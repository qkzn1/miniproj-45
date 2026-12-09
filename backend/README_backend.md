# Bookworm Backend — AI 표지 생성 도서 관리 시스템

> KT AIVLE School 10기 | AI 04-06반 12조 | 미니프로젝트 5차

## 1. 프로젝트 소개

4차 미니프로젝트에서 구현한 React 기반 도서 관리 서비스의 json-server를 Spring Boot 기반 REST API 서버로 전환한 프로젝트입니다.
Spring Data JPA와 H2 Database를 활용하여 도서 CRUD, 입력값 검증, 트랜잭션, 공통 예외 처리 및 AI 표지 저장 기능을 제공합니다.

## 2. 기술 스택

| 구분 | 기술 |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.2.0, Spring MVC |
| Build | Gradle |
| ORM | Spring Data JPA, Hibernate |
| Database | H2 (In-memory) |
| Validation | Jakarta Bean Validation |
| Test | JUnit 5, Postman |
| Frontend | React, Vite |
| AI | OpenAI Image API (Frontend에서 호출하는 기존 구조) |
| Collaboration | Git, GitHub |

## 3. 프로젝트 구조

```text
backend/
├── build.gradle
├── gradlew / gradlew.bat
├── README_backend.md
└── src/
    ├── main/
    │   ├── java/com/aivle/bookapp/
    │   │   ├── BookappApplication.java
    │   │   ├── config/WebConfig.java
    │   │   ├── controller/BookController.java
    │   │   ├── domain/Book.java
    │   │   ├── repository/BookRepository.java
    │   │   ├── service/BookService.java
    │   │   └── exception/
    │   │       ├── BookNotFoundException.java
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/application.yaml
    └── test/java/com/aivle/bookapp/
        ├── BookappApplicationTests.java
        ├── domain/BookValidationTest.java
        └── repository/BookRepositoryTest.java
```

**처리 흐름:** React → Controller → Service → Repository → H2 Database

## 4. 실행 방법

### Backend (Windows / Git Bash)

프로젝트 최상위 폴더에서 실행합니다.

```bash
cd backend
./gradlew bootRun
```

Windows CMD에서는 `gradlew.bat bootRun`을 실행하거나 IntelliJ에서 `BookappApplication.java`를 실행합니다.

### Frontend

별도 터미널에서 프로젝트 최상위 폴더로 이동하여 실행합니다.

```bash
npm install
npm run dev
```

| 항목 | 주소 / 설정 |
|---|---|
| Backend | http://localhost:8080 |
| API Base URL | http://localhost:8080/books |
| Frontend | http://localhost:5173 |
| H2 Console | http://localhost:8080/h2-console |
| JDBC URL | jdbc:h2:mem:bookdb |
| User / Password | sa / 빈 값 |
| JPA ddl-auto | create |

- `WebConfig.java`에서 `http://localhost:5173`의 CORS 요청을 허용합니다.
- 기존 json-server는 실행하지 않습니다.
- H2 메모리 DB는 서버 재시작 시 데이터가 초기화됩니다.

## 5. 데이터 모델

| 필드 | Java 타입 | 설명 |
|---|---|---|
| id | Long | 도서 ID, 자동 생성 |
| title | String | 제목, 필수, 최대 50자 |
| author | String | 작가, 필수, 최대 30자 |
| type | String | 장르, 필수, 최대 30자 |
| content | String | 내용, 필수 |
| likes | Integer | 좋아요 개수, 기본 0, 음수 불가 |
| liked | Boolean | 좋아요 상태, 기본 false |
| coverImageUrl | String | 표지 URL 또는 Data URL, 기본 빈 문자열, TEXT 저장 |
| createdAt | LocalDateTime | 등록 시간 |
| updatedAt | LocalDateTime | 수정 시간 |

`@PrePersist`, `@PreUpdate`로 날짜를 서버에서 관리합니다. 기존 코드의 날짜 기준은 KST(Asia/Seoul)이며, 응답의 LocalDateTime 자체에는 시간대 오프셋이 포함되지 않습니다.

## 6. REST API

| Method | Endpoint | 기능 | 정상 응답 |
|---|---|---|---|
| GET | `/books` | 전체 도서 조회 | 200 OK |
| GET | `/books/{id}` | 상세 조회 | 200 OK |
| POST | `/books` | 도서 등록 | 201 Created |
| PATCH | `/books/{id}` | 도서 부분 수정 | 200 OK |
| DELETE | `/books/{id}` | 도서 삭제 | 204 No Content |

- 빈 목록은 `200 OK`와 `[]`를 반환합니다.
- POST, PATCH는 변경 후 도서 객체를 반환합니다.
- DELETE는 응답 본문을 반환하지 않습니다.

### 등록 요청 예시

`POST /books` — Content-Type: application/json

```json
{
  "title": "여름 이야기",
  "author": "김작가",
  "type": "소설",
  "content": "여름에 관한 도서입니다."
}
```

### 부분 수정 요청 예시

`PATCH /books/1` (실제 등록된 ID 사용)

```json
{
  "title": "새로운 여름 이야기"
}
```

좋아요 변경 및 AI 표지 저장도 동일한 PATCH API를 사용합니다.

```json
{
  "likes": 1,
  "liked": true
}
```

## 7. Service 및 트랜잭션

| 메서드 | 트랜잭션 |
|---|---|
| findAll(), getBookById() | `@Transactional(readOnly = true)` |
| createBook(), updateBook(), deleteBook() | `@Transactional` |

- PATCH는 null이 아닌 요청 필드만 반영하여 기존 값을 유지합니다. 명시적 null도 현재는 미전달 값처럼 처리합니다.
- `likes: 0`, `liked: false`도 유효한 변경값으로 처리합니다.
- POST는 Controller의 `@Valid`, PATCH는 Service에서 기존 데이터와 병합한 후 `Validator`로 검증합니다.
- 검증 실패 시 `ConstraintViolationException`을 발생시키며 쓰기 트랜잭션은 롤백되도록 구성합니다.
- 조회·수정·삭제 대상이 없으면 `BookNotFoundException`을 발생시킵니다.

## 8. 예외 처리

`@RestControllerAdvice`를 적용한 `GlobalExceptionHandler`에서 공통 오류 응답을 생성합니다.

| 상태 코드 | 예외 / 상황 | code |
|---|---|---|
| 400 | POST 입력값 검증 실패 (`MethodArgumentNotValidException`) | VALIDATION_FAILED |
| 400 | PATCH 검증 실패 (`ConstraintViolationException`) | VALIDATION_FAILED |
| 404 | 존재하지 않는 도서 (`BookNotFoundException`) | BOOK_NOT_FOUND |
| 500 | 기타 미처리 예외 | INTERNAL_SERVER_ERROR |

### 400 응답 예시

```json
{
  "status": 400,
  "error": "Bad Request",
  "code": "VALIDATION_FAILED",
  "message": "입력값 검증에 실패했습니다.",
  "fieldErrors": {
    "title": "제목을 입력해주세요."
  },
  "path": "/books/1"
}
```

### Day3 응답 명세 V1.1 대비 추가 확인 사항

| 상황 | V1.1 목표 메시지 |
|---|---|
| 장르 누락 | 장르를 선택해주세요. |
| POST 빈 객체 `{}` | 도서 정보를 입력해주세요. |
| 삭제 후 재조회·재삭제 | 이미 삭제 된 도서입니다. ID:2 (ID는 요청값에 따라 변경) |
| 서버 오류 | 서버 내부 오류가 발생했습니다. 잠시 후 다시 시도해주세요. |

12월 8일 공유 코드에서는 위 메시지 중 일부가 명세와 다릅니다. 삭제 이력 구분 및 메시지 보완 여부를 최종 통합 코드에서 확인해야 합니다. 기타 HTTP 오류(405·415 등)는 현재의 포괄 예외 처리기와 함께 별도 검토합니다.

## 9. AI 표지 저장 연동

1. 기존 Frontend에서 도서 정보를 바탕으로 AI 표지 이미지를 생성합니다.
2. 생성한 이미지의 Base64 데이터를 Data URL로 변환합니다.
3. `PATCH /books/{id}`로 `coverImageUrl`을 전달합니다.
4. Service에서 해당 필드만 변경하고 검증 후 DB에 저장합니다.
5. GET 재조회로 저장 결과 및 기존 도서 정보 유지 여부를 확인합니다.

```json
{
  "coverImageUrl": "data:image/png;base64,<실제 Base64 데이터>"
}
```

현재 공유 코드에는 별도 Spring Boot AI 생성 엔드포인트가 없습니다. OpenAI API Key는 GitHub에 커밋하지 않으며, 브라우저 직접 호출 방식은 실습용입니다. 실제 배포 시 서버 측 키 관리 및 호출 구조가 필요합니다.

## 10. 테스트

### 자동화 테스트 (backend 폴더)

```bash
./gradlew test
```

- `BookRepositoryTest`: CRUD, 기본값, 기존 필드 유지, 삭제 검증
- `BookValidationTest`: 필수값, 문자열 길이, 좋아요 개수 검증
- `BookappApplicationTests`: 애플리케이션 테스트

### Postman 및 통합 테스트

| 테스트 | 기대 결과 | 확인 상태 |
|---|---|---|
| Backend 실행 및 H2 연결 | 정상 실행 | 실행 로그 확인 |
| 등록 및 수정 | 201 / 200 | INSERT·UPDATE 로그 확인 |
| PATCH 빈 제목 | 400 | Service 예외 발생 확인, 통합 응답 재확인 필요 |
| 삭제 후 재조회·재삭제 | 404 | 최종 재검증 필요 |
| PATCH 검증 실패 전후 GET | 기존 데이터 및 updatedAt 유지 | 최종 확인 필요 |
| AI 표지 PATCH 및 GET | 표지 저장, 기존 정보 유지 | 확인 필요 |
| React–Backend 연동 | 목록·등록·수정·좋아요·삭제 | 기존 README에 2일차 완료 기록, 4일차 재검증 필요 |

테스트 결과는 최신 통합 코드의 실제 실행 결과에 따라 갱신합니다.

## 11. 팀원별 역할

| 팀원 | 담당 영역 |
|---|---|
| 윤인성 | 조장 / Domain, Repository |
| 박다인 | 서기 / Service, 트랜잭션, PATCH 검증 |
| 최신건 | PPT 제작 / Controller, API 정의서 |
| 김서현 | 검토 / Integration, Exception |
| 진수환 | 발표 / AI, Frontend 연동 |

## 12. 참고 자료

- [GitHub Repository](https://github.com/qkzn1/miniproj-45)
- Day3_CRUD_응답_명세_V1.1

> 작성 기준: 2026.12.09 초안. 12월 8일 공유 ZIP의 코드와 확인된 회의·테스트 기록을 기준으로 작성했으며, 4일차 변경 코드 및 최종 테스트 결과는 반영 전입니다.
