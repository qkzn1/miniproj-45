# 📚 Bookworm — AI 표지 생성 도서 관리 시스템

> **KT AIVLE School 10기 | AI 04-06반 12조 | 미니프로젝트 4·5차 — Frontend / Backend 통합 프로젝트**
>
> 도서 CRUD, 검색·필터, 좋아요, 다크 모드 및 AI 표지 생성을 지원하는 개인 서재 관리 서비스입니다. 4차에서 구현한 React Frontend를 5차에서 Spring Boot REST API 및 H2 데이터베이스와 연동했습니다. 본 문서는 두 프로젝트의 구현 내용과 검증 결과를 통합 관리합니다.

| 항목 | 내용 |
| --- | --- |
| 프로젝트 | Bookworm (MP04 → MP05) |
| 개발 범위 | 4차 Frontend 구현 → 5차 Backend 개발 및 통합 검증 |
| 최종 정리일 | 2026.12.09 (DAY 4) |
| 통합 브랜치 | [`miniproj-5`](https://github.com/qkzn1/miniproj-45/tree/miniproj-5) |
| API v1.2 · AI E2E 검증 기준 | [`364d90a`](https://github.com/qkzn1/miniproj-45/commit/364d90a) |
| 후속 통합 변경 | [`2f2a64f`](https://github.com/qkzn1/miniproj-45/commit/2f2a64f) (필드별 오류 메시지 개선 및 README 이미지 추가 시점) |
| API 명세 | [v1.2 — 4일차 최종 정의서 #89](https://github.com/qkzn1/miniproj-45/issues/89) |
| 검증 결과 | **담당 영역 26/26 PASS · Backend 회귀 19/19 PASS · AI E2E PASS** |

## 목차

- [1. 프로젝트 개요](#1-프로젝트-개요)
- [2. 주요 화면 및 사용자 기능](#2-주요-화면-및-사용자-기능)
- [3. 기술 스택](#3-기술-스택)
- [4. 시스템 구조](#4-시스템-구조)
- [5. 실행 방법](#5-실행-방법)
- [6. 데이터 모델](#6-데이터-모델)
- [7. API 명세](#7-api-명세)
- [8. 주요 기술 구현](#8-주요-기술-구현)
- [9. 테스트 및 주요 구현 결과](#9-테스트-및-주요-구현-결과)
- [10. 팀원 역할 (R&R)](#10-팀원-역할-rr)
- [11. 트러블슈팅](#11-트러블슈팅)
- [12. 한계 및 향후 개선 방향](#12-한계-및-향후-개선-방향)
- [13. 관련 문서](#13-관련-문서)

## 1. 프로젝트 개요

### 개발 배경 및 목표

4차 미니프로젝트에서는 React와 json-server를 활용하여 개인 도서 관리 웹 애플리케이션을 구현했습니다. 5차에서는 기존 사용자 기능을 유지하면서 실제 서버의 계층형 구조를 설계하고 Spring Boot와 JPA 기반 데이터 처리 방식으로 전환했습니다.

- 기존 Frontend와 호환되는 REST API 설계 및 CRUD 구현
- Domain–Repository–Service–Controller 계층 분리와 H2 데이터베이스 연동
- 입력값 검증, 트랜잭션 및 공통 예외 처리를 통한 데이터 무결성 확보
- AI 생성 표지의 서버 저장 및 재조회, 재생성 시 이미지 교체 구현
- 계층별 자동화 테스트, Postman 검증 및 Frontend–Backend E2E 검증

### 주요 기능

| 기능 | 설명 |
| --- | --- |
| 도서 관리 | 도서 목록·상세 조회, 등록, 부분 수정, 삭제 |
| 탐색 | 제목·작가 검색, 장르 필터, 페이지당 8권 표시 (Frontend) |
| 화면 설정 | Settings 및 Library 상단의 다크 모드 전환 |
| 좋아요 | 좋아요 추가·해제 및 인기 도서 TOP 3 표시 |
| AI 표지 | 도서 정보 기반 이미지 생성, 미리보기, 저장 및 재생성 |
| 데이터 관리 | 도서 ID 자동 생성, 등록·수정 시각 관리, 기존 필드 유지 |
| 오류 처리 | 필수값 및 길이 검증, 존재하지 않는 도서 처리, 공통 오류 JSON 반환 |

### 4차 → 5차 변경 사항

| 구분 | 4차 | 5차 |
| --- | --- | --- |
| 서버 | json-server | Spring Boot REST API |
| 데이터 저장 | `db.json` | H2 In-Memory Database + JPA |
| API 처리 | 모의 REST 서버 | Controller / Service / Repository |
| 검증 | Frontend 중심 | Frontend + Jakarta Bean Validation |
| 데이터 일관성 | 클라이언트 수정 중심 | PATCH 부분 수정 및 트랜잭션 롤백 |
| ID·날짜 | 기존 모의 서버 및 클라이언트 처리 | 서버 자동 생성·관리 |
| 테스트 | 화면 중심 기능 확인 | JUnit, H2 Console, Postman, Chrome DevTools, E2E |

![Bookworm 메인 화면 — 4차 Frontend 구현](./public/cap1.png)

*4차에서 구현한 서비스 화면입니다. 5차에서는 기존 UI를 기반으로 서버 연동과 일부 입력 검증을 개선했습니다.*

## 2. 주요 화면 및 사용자 기능

> 기존 UI 캡처는 4차 구현 화면이며, 변경된 등록 화면은 5차 캡처를 함께 제공합니다. 서버 연동 및 테스트 결과는 [9. 테스트 및 주요 구현 결과](#9-테스트-및-주요-구현-결과)를 참고합니다.

### 2.1 My Library — 도서 목록

상단 검색창에서 제목·작가를 검색하고 장르별로 필터링할 수 있습니다. 도서 카드는 페이지당 8권씩 표시되며, 좋아요 기준 인기 도서 TOP 3을 확인할 수 있습니다. 5차에서는 `GET /books`를 호출해 서버 데이터를 가져옵니다.

![Library 탭](./public/cap2.png)

### 2.2 도서 등록

`+ New Book` 버튼으로 제목, 작가, 장르, 내용을 입력하고 도서를 등록합니다. Frontend에서 필수값과 길이를 검증하고 Backend의 `POST /books`에 등록을 요청합니다.

5차에서는 장르 기본값을 제거하고 `도서 종류를 선택하세요` 안내 옵션을 추가했습니다. 장르 미선택 시 등록을 제한하며, 후속 PR #91에서 등록·수정 시 빈 항목별 오류 메시지를 개선했습니다.

![5차 도서 등록 화면](./public/cap11.png)

*5차 등록 화면 — 장르 기본값 제거 및 선택 안내 추가*

<details>
<summary>4차 등록 화면 (개선 이전) 보기</summary>

![4차 도서 등록 화면](./public/cap3.png)

</details>

### 2.3 도서 상세 조회 및 수정·삭제

카드를 선택해 상세 모달에서 도서 정보와 표지를 확인합니다. 등록된 정보는 수정할 수 있으며, 삭제 확인창을 거쳐 도서를 삭제합니다. 5차에서는 상세 조회·수정·삭제에 서버 API를 사용하고, 부분 수정 시 미전달 필드를 유지합니다.

![도서 상세 정보](./public/cap4.png)

![도서 수정](./public/cap5.png)

### 2.4 AI Integration — AI 도서 표지 생성

1. AI Integration 탭에서 도서를 선택합니다.
2. OpenAI API Key를 입력하고 이미지 품질(`low`, `medium`, `high`, `auto`)을 선택합니다.
3. AI 표지 생성하기를 클릭하면 OpenAI Images API가 호출됩니다.
4. 생성된 이미지를 미리보기에서 확인하고, Data URL로 변환된 이미지가 `PATCH /books/{id}`로 서버에 저장됩니다.
5. 저장 성공 안내 후 도서 목록·상세 화면에서 표지를 확인합니다. 다시 생성하기를 실행하면 새로운 표지로 교체할 수 있습니다.

모델은 `gpt-image-2`, 크기는 `1024 × 1536` 세로형, 출력 형식은 PNG로 고정되며, 품질만 선택할 수 있습니다. 미리보기 자체만으로 저장 성공을 판단하지 않고 PATCH 응답 및 도서 재조회 결과를 확인합니다.

![AI Integration 초기 화면](./public/cap6.png)

![AI 표지 생성 성공 화면](./public/cap7.png)

![AI 생성 표지가 도서 카드에 반영된 모습](./public/cap8.png)

> AI Key는 입력창에서 마스킹되며 브라우저의 React 상태에서 사용됩니다. 서버나 DB에 저장하지 않지만 브라우저 직접 호출 방식은 공개 배포용 보안 구조가 아닙니다. 실제 이미지 생성 및 재생성에는 API 비용이 발생할 수 있습니다.

### 2.5 Settings — 화면 설정

Settings 탭이나 My Library 상단에서 다크 모드를 전환할 수 있습니다.

![Settings 탭 다크 모드 설정](./public/cap9.png)

## 3. 기술 스택

| 구분 | 기술 |
| --- | --- |
| Backend | Java 17, Spring Boot 4.2.0, Spring MVC |
| ORM | Spring Data JPA, Hibernate ORM 7.4.15.Final |
| Database | H2 2.5.252 (In-Memory) |
| Build | Gradle Wrapper 9.9.3 |
| Validation | Jakarta Bean Validation |
| 기타 | Lombok |
| Frontend | React 19, JavaScript (JSX), HTML, CSS, Vite 8, Fetch API |
| AI | OpenAI Images API (`gpt-image-2`, PNG, 1024 × 1536) |
| Test | JUnit 5, Spring Boot Test, Postman, H2 Console, Chrome DevTools |
| 개발·협업 | IntelliJ IDEA, VS Code, Git, Git Bash, GitHub Issues / Pull Requests |

## 4. 시스템 구조

```mermaid
flowchart LR
    U[사용자] --> F[React / Vite]
    F -->|HTTP JSON REST API| C[BookController]
    C --> S[BookService]
    S --> R[BookRepository]
    R -->|JPA / Hibernate| D[(H2 Database)]
    F -->|이미지 생성 요청| A[OpenAI Images API]
    A -->|b64_json| F
    C -. 예외 처리 .-> E[GlobalExceptionHandler]
    S -. 예외 처리 .-> E
```

Frontend는 `http://localhost:8080/books`로 도서 API를 호출합니다. OpenAI 이미지 생성은 Frontend에서 수행하며, 생성한 이미지의 Data URL을 기존 PATCH API로 저장합니다. 별도의 Backend AI 생성 엔드포인트는 사용하지 않습니다.

### 프로젝트 디렉터리

```text
miniproj-45/
├── README.md
├── package.json
├── package-lock.json
├── vite.config.js
├── public/                             # 정적 리소스 및 README 캡처 이미지
├── db.json                             # 4차 json-server용 데이터 (5차 미사용)
├── src/
│   ├── App.jsx                        # REST API 연동 및 화면 상태 관리
│   ├── App.css / index.css            # 스타일 및 테마
│   ├── main.jsx                       # React 진입점
│   ├── assets/
│   └── components/
│       ├── AiCover.jsx                # AI 표지 생성·미리보기
│       ├── BookCreate.jsx             # 도서 등록
│       ├── BookEdit.jsx               # 도서 수정
│       ├── BookForm.jsx               # 공통 입력 폼
│       ├── BookList.jsx               # 목록
│       └── BookDetail.jsx             # 상세 조회 화면
└── backend/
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
            ├── repository/BookRepositoryTest.java
            ├── repository/BookCoverRepositoryTest.java
            ├── service/BookTransactionTest.java
            └── service/BookCoverServiceTest.java
```

## 5. 실행 방법

### 5.1 사전 준비

- JDK 17
- Node.js 20.19 이상(20.x) 또는 22.12 이상 및 npm (Vite 의존성 기준)
- Git
- AI 표지 생성 기능 사용 시 유효한 OpenAI API Key (이미지 생성 비용 발생 가능)

### 5.2 프로젝트 다운로드

```bash
git clone -b miniproj-5 https://github.com/qkzn1/miniproj-45.git
cd miniproj-45
```

### 5.3 Backend 실행

프로젝트 최상위 폴더에서 Git Bash로 실행합니다.

```bash
cd backend
./gradlew bootRun
```

Windows CMD에서는 `gradlew.bat bootRun`을 실행하거나, IntelliJ IDEA에서 `backend` 프로젝트를 열어 `BookappApplication.java`를 실행해도 됩니다. 이미 `backend` 폴더에 있다면 `cd backend`는 생략합니다.

서버 실행 후 `http://localhost:8080/books`에 접속해 JSON 응답을 확인합니다. 초기 응답이 `[]`이면 정상이며, 도서를 등록한 뒤 재조회할 수 있습니다.

![5차 Spring Boot REST API 응답 화면](./public/cap12.png)

*5차 Spring Boot 서버 응답 (`localhost:8080/books`)*

<details>
<summary>4차 json-server 응답 화면 (3000번 포트) 보기</summary>

![4차 JSON 응답 화면](./public/cap10.png)

</details>

### 5.4 Frontend 실행

새 터미널을 열고 프로젝트 최상위 폴더(`miniproj-45`)에서 실행합니다.

```bash
npm ci
npm run dev
```

`http://localhost:5173`에서 접속합니다. 기존 json-server는 별도로 실행하지 않습니다.

| 항목 | 주소 / 설정 |
| --- | --- |
| Frontend | http://localhost:5173 |
| Backend Base URL | http://localhost:8080 |
| 도서 API | http://localhost:8080/books |
| H2 Console | http://localhost:8080/h2-console |
| JDBC URL | `jdbc:h2:mem:bookdb` |
| Driver Class | `org.h2.Driver` |
| User Name / Password | `sa` / 공란 |
| JPA ddl-auto | `create` |

H2 Console에 위 연결 정보를 입력한 후 다음 SQL로 저장 데이터를 조회할 수 있습니다.

```sql
SELECT * FROM BOOK;
```

> H2는 메모리 DB이며 서버 실행 시 테이블을 생성합니다. 브라우저 새로고침 후에는 서버에 저장된 데이터를 다시 조회할 수 있지만, 서버를 재시작하면 데이터가 초기화됩니다. 초기 목록이 비어 있으면 새 도서를 등록한 후 테스트합니다.

### 5.5 AI 표지 생성

도서를 등록한 후 AI Integration 메뉴에서 대상 도서와 품질을 선택하고 유효한 OpenAI API Key를 입력합니다. 이미지 생성 후 PATCH 응답과 도서 재조회로 저장 여부를 확인합니다. 상세 사용법은 [2.4 AI Integration](#24-ai-integration--ai-도서-표지-생성)을 참고합니다.

## 6. 데이터 모델

`Book` Entity는 `book` 테이블에 매핑됩니다.

| 필드 | Java 타입 | DB 컬럼 / 타입 | 제약 및 설명 |
| --- | --- | --- | --- |
| id | Long | id / BIGINT | PK, IDENTITY 자동 생성 |
| title | String | title / TEXT | 필수, 최대 50자 |
| author | String | author / VARCHAR(30) | 필수, 최대 30자 |
| type | String | type / VARCHAR(30) | 필수, 최대 30자 |
| content | String | content / TEXT | 필수 |
| likes | Integer | likes / INTEGER | 기본 0, 음수 불가 |
| liked | Boolean | liked / BOOLEAN | 기본 false |
| coverImageUrl | String | cover_image_url / TEXT | 기본 빈 문자열, URL 또는 Data URL |
| createdAt | LocalDateTime | created_at / TIMESTAMP | 최초 등록 시각, 수정 불가 |
| updatedAt | LocalDateTime | updated_at / TIMESTAMP | 등록 및 실제 데이터 변경 시 갱신 |

- `@PrePersist`: ID는 DB가 생성하며, Entity에서 미전달 `likes`, `liked`, `coverImageUrl` 기본값과 날짜를 설정합니다.
- `@PreUpdate`: 실제 Entity 변경에 따른 UPDATE 시 `updatedAt`을 갱신합니다.
- 날짜는 `Asia/Seoul` 기준으로 기록하며 JSON의 `LocalDateTime` 문자열에는 시간대 오프셋이 포함되지 않습니다. 소수초 자릿수는 달라질 수 있습니다.
- 요청의 ID와 날짜는 서버 관리 값으로 처리합니다. POST에서 별도로 제공한 `likes`, `liked`, `coverImageUrl`은 현 코드상 유지되므로 신규 등록 시 기본값을 원한다면 해당 필드를 생략합니다.

## 7. API 명세

최종 [API 정의서 v1.2 (#89)](https://github.com/qkzn1/miniproj-45/issues/89)를 기준으로 정리합니다. v1.1의 오류 메시지를 실제 응답에 맞게 정리하고 AI 표지 저장 예시를 보완했습니다.

- Base URL: `http://localhost:8080`
- 요청 데이터: JSON (`Content-Type: application/json`)
- 인증: 없음 (실습 환경)
- CORS: `http://localhost:5173` 허용
- 도서 ID: 숫자 (Long)

| API ID | Method | Endpoint | 기능 | 성공 응답 | 주요 오류 |
| --- | --- | --- | --- | --- | --- |
| API-01 | GET | `/books` | 전체 도서 조회 | 200 OK, 배열 | 500 |
| API-02 | GET | `/books/{id}` | 상세 조회 | 200 OK, Book 객체 | 404, 500 |
| API-03 | POST | `/books` | 신규 등록 | 201 Created, Book 객체 | 400, 500 |
| API-04 | PATCH | `/books/{id}` | 부분 수정·좋아요·표지 저장 | 200 OK, Book 객체 | 400, 404, 500 |
| API-05 | DELETE | `/books/{id}` | 도서 삭제 | 204 No Content | 404, 500 |

목록이 비어 있으면 `200 OK`와 `[]`를 반환하며, DELETE 성공 응답에는 본문이 없습니다. 아래 예시는 요청·응답 구조를 설명하기 위한 예시입니다.

### 7.1 신규 도서 등록

`POST /books`

```json
{
  "title": "너와 다시, 봄",
  "author": "김작가",
  "type": "로맨스",
  "content": "다시 시작되는 우리들의 봄 이야기"
}
```

응답 예시 — `201 Created`:

```json
{
  "id": 1,
  "title": "너와 다시, 봄",
  "author": "김작가",
  "type": "로맨스",
  "content": "다시 시작되는 우리들의 봄 이야기",
  "likes": 0,
  "liked": false,
  "coverImageUrl": "",
  "createdAt": "2026-12-09T11:30:43.946799",
  "updatedAt": "2026-12-09T11:30:43.946799"
}
```

### 7.2 도서 부분 수정 및 좋아요

`PATCH /books/1` (실제로 등록된 ID 사용)

```json
{
  "title": "너와 다시, 여름"
}
```

좋아요 변경도 같은 API를 사용합니다.

```json
{
  "likes": 1,
  "liked": true
}
```

전달하지 않은 필드는 기존 값을 유지하며 수정된 전체 도서 객체를 `200 OK`로 반환합니다. 현재 구현에서는 명시적으로 `null`을 전달한 경우도 미전달과 동일하게 처리합니다.

### 7.3 AI 표지 저장 및 교체

`PATCH /books/1`

```json
{
  "coverImageUrl": "data:image/png;base64,<실제 Base64 데이터>"
}
```

- 표지 저장 및 교체에 별도 엔드포인트를 추가하지 않고 기존 PATCH를 활용합니다.
- `GET /books/{id}`, `GET /books` 응답에 저장된 이미지가 포함됩니다.
- `createdAt` 및 기존 도서 정보는 유지되며 표지가 변경되면 `updatedAt`을 갱신합니다.
- 예시의 `<실제 Base64 데이터>`는 설명용 자리표시자입니다.

### 7.4 공통 오류 응답

| HTTP 상태 | code | message |
| --- | --- | --- |
| 400 Bad Request | VALIDATION_FAILED | 입력값 검증에 실패했습니다. |
| 404 Not Found | BOOK_NOT_FOUND | 도서를 찾을 수 없습니다. ID: {id} |
| 500 Internal Server Error | INTERNAL_SERVER_ERROR | 서버 내부 오류가 발생했습니다. |

400 응답 예시:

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

| 필드 | 검증 조건 | fieldErrors 메시지 |
| --- | --- | --- |
| title | 누락·공백 (POST), 공백 (PATCH) | 제목을 입력해주세요. |
| title | 50자 초과 | 제목은 50자 이하여야 합니다. |
| author | 누락·공백 (POST), 공백 (PATCH) | 작가를 입력해주세요. |
| author | 30자 초과 | 작가명은 30자 이하여야 합니다. |
| type | 누락·공백 (POST), 공백 (PATCH) | 장르를 선택해주세요. |
| type | 30자 초과 | 장르는 30자 이하여야 합니다. |
| content | 누락·공백 (POST), 공백 (PATCH) | 도서 내용을 입력해주세요. |
| likes | 음수 | 좋아요 개수는 0 이상이어야 합니다. |

- POST 요청이 빈 객체 `{}`이면 필수 필드 4개에 대한 오류를 `fieldErrors`에 포함합니다.
- 존재하지 않는 ID 또는 삭제된 도서의 재조회·재삭제는 동일한 404 응답으로 처리합니다.
- Backend는 공통 `message`와 필드별 상세 메시지인 `fieldErrors`를 제공합니다. Frontend 등록·수정 폼의 빈 항목별 안내는 후속 [PR #91](https://github.com/qkzn1/miniproj-45/pull/91)에서 개선되었습니다.
- 제목·장르 길이 및 좋아요 제약은 최종 Entity 코드에 정의된 추가 검증 규칙입니다.

## 8. 주요 기술 구현

### 8.1 Domain / Repository

`Book.java`에서 Entity 매핑, ID 자동 생성, 필수값 및 길이 제약, 좋아요 음수 제한, 날짜 생명주기 관리를 구현했습니다. `BookRepository`는 `JpaRepository<Book, Long>`을 상속하여 CRUD를 제공합니다. 이미지 Data URL을 수용하기 위해 `cover_image_url`을 TEXT로 정의했습니다.

### 8.2 Service 및 트랜잭션

`BookService.java`에서 도서 조회, 등록, 부분 수정, 삭제 비즈니스 로직을 담당합니다.

| 메서드 | 트랜잭션 | 역할 |
| --- | --- | --- |
| `findAll()` | `@Transactional(readOnly = true)` | 전체 조회 |
| `getBookById(id)` | `@Transactional(readOnly = true)` | 상세 조회 |
| `createBook(book)` | `@Transactional` | 신규 등록 및 ID 초기화 |
| `updateBook(id, changes)` | `@Transactional` | 부분 수정, 검증, 저장 |
| `deleteBook(id)` | `@Transactional` | 존재 여부 확인 및 삭제 |

PATCH 처리 순서: 기존 도서 조회 → null이 아닌 요청 필드만 병합 → `Validator.validate(book)` → 검증 실패 시 예외 및 롤백 / 성공 시 저장.

```java
if (changes.getCoverImageUrl() != null) {
    book.setCoverImageUrl(changes.getCoverImageUrl());
}

Set<ConstraintViolation<Book>> violations = validator.validate(book);
if (!violations.isEmpty()) {
    throw new ConstraintViolationException("입력값 검증에 실패했습니다.", violations);
}
return bookRepository.save(book);
```

- 일부 필드만 전달하는 PATCH를 지원하기 위해 `Integer`, `Boolean`을 사용하며 `0`, `false`도 변경값으로 처리합니다.
- 잘못된 값이 하나라도 있으면 변경 전체가 반영되지 않도록 합니다.
- 표지 변경 시 기존 제목·작가·장르·본문·좋아요를 유지하고, 다른 도서 정보 변경 시 미전달 표지는 보존합니다.

### 8.3 Controller / Exception

`BookController`는 HTTP 메서드와 상태 코드를 정의하고 Service를 호출합니다. POST에는 `@Valid`를 적용하며, PATCH는 부분 요청 자체에 `@Valid`를 적용하지 않고 Service에서 병합된 전체 Entity를 검증합니다.

`GlobalExceptionHandler`의 `@RestControllerAdvice`로 `MethodArgumentNotValidException`, `ConstraintViolationException`, `BookNotFoundException` 및 기타 예외를 공통 오류 응답으로 변환합니다.

### 8.4 Frontend 연동 및 AI 표지

- `App.jsx`: API 주소를 8080으로 전환하고 CRUD·좋아요·표지 저장 결과를 화면에 반영합니다. HTTP 실패 시 공통 응답 메시지를 추출하며, 기능별로 오류 팝업 또는 콘솔 로그로 처리합니다.
- `WebConfig.java`: `GET`, `POST`, `PATCH`, `DELETE`, `OPTIONS` 및 Frontend 개발 서버의 CORS 요청을 허용합니다.
- `AiCover.jsx`: 도서 정보를 프롬프트로 구성하고 OpenAI Images API에서 PNG 이미지를 생성합니다. `b64_json`을 `data:image/png;base64,...`로 변환한 뒤 저장 함수에 전달합니다.
- `BookCreate.jsx`, `BookForm.jsx`: 장르 기본값 제거 및 미선택 안내·검증을 추가했습니다. 등록·수정 폼의 빈 항목별 오류 메시지도 후속 개선했습니다 ([PR #91](https://github.com/qkzn1/miniproj-45/pull/91)).

## 9. 테스트 및 주요 구현 결과

### 9.1 자동화 테스트 실행

`backend` 폴더에서 실행합니다. 서버나 Frontend를 별도로 실행할 필요는 없습니다.

```bash
# 전체 Backend 테스트
./gradlew test --rerun-tasks

# Service 표지 부분 수정 검증
./gradlew test --tests "com.aivle.bookapp.service.BookCoverServiceTest"

# 트랜잭션 검증
./gradlew test --tests "com.aivle.bookapp.service.BookTransactionTest"

# 대용량 이미지 저장 및 무결성 검증
./gradlew test --tests "com.aivle.bookapp.repository.BookCoverRepositoryTest"
```

테스트 보고서: `backend/build/reports/tests/test/index.html`

**Backend 전체 회귀 테스트 — 19/19 PASS (100%)**

| 검증 일시 (보고서 생성 기준) | 테스트 클래스 | 전체 | 실패 | 건너뜀 | 성공률 | 보고서 소요 시간 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| 2026.12.09 15:14:43 | 6개 | 19건 | 0건 | 0건 | 100% | 22.257초 |

![Backend 전체 회귀 테스트 결과](./public/cap13.png)

| 테스트 클래스 | 검증 범위 | 결과 |
| --- | --- | --- |
| BookappApplicationTests | Spring 애플리케이션 Context 로딩 | 1/1 PASS |
| BookValidationTest | 도서 필수값·문자열 길이·좋아요 제약 | 6/6 PASS |
| BookRepositoryTest | JPA CRUD | 1/1 PASS |
| BookTransactionTest | 정상 수정, 검증 실패 후 데이터 유지, 없는 ID 예외, SQL flush 이후 롤백 | 4/4 PASS |
| BookCoverServiceTest | 표지 부분 수정, 기존 정보 유지, 날짜, 미전달 표지 유지 | 4/4 PASS |
| BookCoverRepositoryTest | 대용량 이미지 저장, 재조회·PNG 복원, 이미지 교체 | 3/3 PASS |
| **합계** | | **19/19 PASS** |

> Gradle HTML 보고서(9.9.3)에서 확인한 결과입니다. 담당 영역 검증 26건 및 AI E2E 검증과 범위가 다르므로 합산하지 않습니다. 회귀 테스트만으로 Frontend 동작이나 실제 AI 호출을 검증한 것은 아닙니다.

### 9.2 DAY 4 담당 영역 검증 결과

아래 결과는 팀원별 GitHub Issue 및 최종 API 정의서에 기록된 검증 항목을 취합한 것입니다. 담당 영역 검증은 총 **26/26 PASS (100%)**이며, 별도 회귀 테스트 및 E2E 검증을 중복 합산하지 않았습니다.

| 담당 영역 | 검증 ID | 주요 검증 내용 | 결과 | 증빙 |
| --- | --- | --- | --- | --- |
| Domain / Repository | DR-01~04 | TEXT 컬럼, 대용량 저장, 재조회 무결성, 교체 | **4/4 PASS** | [#85](https://github.com/qkzn1/miniproj-45/issues/85) |
| Service | SV-01~04 | 표지 부분 수정, 기존 정보 유지, 날짜, 미전달 필드 | **4/4 PASS** | [#81](https://github.com/qkzn1/miniproj-45/issues/81) |
| Controller | CT-01~04 | PATCH 200, 요청·응답 및 목록·상세 이미지 일치 | **4/4 PASS** | [#80](https://github.com/qkzn1/miniproj-45/issues/80) |
| AI / Frontend | FE-01~06 | 도서 선택, 이미지 생성·변환·저장·표시·재생성 | **6/6 PASS** | [#82](https://github.com/qkzn1/miniproj-45/issues/82) |
| Integration | TEST-01~08 | CRUD, 기존 데이터 조회, 화면 반영, 표지 상세 데이터 | **8/8 PASS** | [#88](https://github.com/qkzn1/miniproj-45/issues/88) |
| 합계 | | | **26/26 PASS** | [#89](https://github.com/qkzn1/miniproj-45/issues/89) |

### 9.3 Service 검증 상세

JUnit `@SpringBootTest`와 테스트 전용 H2 DB(`jdbc:h2:mem:book_cover_service_test`)를 이용해 Service 호출 후 DB를 재조회했습니다. 초기 통합 기준은 `fc3e006`, 테스트 코드 추가 커밋은 `cd4c9e6`입니다.

| ID | 실제 검증 결과 | 판정 |
| --- | --- | --- |
| SV-01 | `coverImageUrl`만 변경: cover1.png → cover2.png | PASS |
| SV-02 | id, title, author, type, content, likes, liked 유지 | PASS |
| SV-03 | createdAt 유지, updatedAt 갱신 | PASS |
| SV-04 | 제목 수정 후 기존 cover1.png 유지 | PASS |

Gradle 결과: 4건 성공, 실패 0건, 건너뜀 0건, 성공률 100% (2026.12.09 11:45:12, 보고서 기준 19.153초).

| 날짜 필드 | 변경 전 | 변경 후 |
| --- | --- | --- |
| createdAt | 11:45:12.473916 | 11:45:12.473916 |
| updatedAt | 11:45:12.473916 | 11:45:12.491735 |

기존 `BookService.java` 운영 로직을 수정하지 않고 신규 테스트 클래스 `BookCoverServiceTest.java`로 검증했습니다. 이 테스트는 HTTP 상태 코드나 실제 AI 호출을 검증하는 것이 아니라 Service 및 DB의 데이터 처리 결과를 검증합니다. HTTP·실제 이미지 생성은 Controller 및 E2E에서 별도 확인했습니다.

### 9.4 대용량 이미지 및 데이터 무결성

Domain / Repository 검증에서는 1024 × 1536 PNG를 Data URL로 변환하여 저장했습니다.

| 검증 항목 | 결과 |
| --- | --- |
| 원본 및 저장 Data URL 길이 | 각각 6,297,834자 (ASCII 기준 약 6.30 MB) |
| 재조회 문자열 비교 | 완전 일치 |
| Base64 디코딩 후 PNG 복원 | 4,723,359 bytes, 1024 × 1536 |
| 새 이미지 교체 | 새 이미지 일치, 기존 ID 및 도서 건수 유지 |
| 신규 테스트 클래스 실행 | BUILD SUCCESSFUL (71초) |
| 당시 Backend 회귀 테스트 | BUILD SUCCESSFUL (43초, 최초 팀 검증 기준) |

H2 Console에서 확인한 `COVER_IMAGE_URL`의 최대 문자 길이 1,000,000,000은 컬럼의 구조적 설정값입니다. 실제 최대 저장 성능을 측정한 값이 아닙니다. 상세 결과: [#85](https://github.com/qkzn1/miniproj-45/issues/85).

### 9.5 AI 기능 E2E 최종 검증

AI E2E 검증 당시 통합 커밋 `364d90a` 기준으로 Frontend(5173)와 Backend(8080)를 함께 실행하여 다음 흐름을 검증했습니다.

1. 도서 등록 및 장르 미선택 유효성 검사 반영 확인
2. OpenAI 이미지 생성 요청 200 및 Data URL 변환·미리보기 확인
3. `PATCH /books/{id}` 200과 `coverImageUrl` 저장 확인
4. 도서 목록·상세 이미지 표시 및 브라우저 새로고침 후 유지 확인
5. 다시 생성하기 실행 후 새 이미지로 교체 및 저장 확인

**최종 판정: PASS** — [AI 기능 E2E 통합 검증 #90](https://github.com/qkzn1/miniproj-45/issues/90).

## 10. 팀원 역할 (R&R)

| 팀원 | 프로젝트 역할 | 기술 담당 및 주요 업무 |
| --- | --- | --- |
| 윤인성 | 조장 | Domain / Repository, Entity·DB 구조 설계, 데이터 무결성 및 회귀 테스트, 통합 관리 |
| 박다인 | 서기 | Service, CRUD·PATCH·트랜잭션 로직, SV-01~04 및 후속 Backend 전체 회귀 테스트, 회의록·README·검증 결과 취합, 장르 기본값 개선 |
| 최신건 | PPT 제작 | Controller, REST API 및 상태 코드, API 정의서 작성·개정, Postman 검증 |
| 김서현 | 검토 담당 | Integration / Exception, 공통 예외 처리, Backend–Frontend 연동 및 CRUD 검증 |
| 진수환 | 발표 | AI / Frontend, OpenAI 이미지 생성·저장 연동, 화면 표시 및 E2E 검증 |

### 프로젝트 관리 및 협업

| 단계 | 주요 작업 | 산출물 및 관리 기준 |
| --- | --- | --- |
| 미니프로젝트 4차 | React 기반 도서 관리 UI 및 AI 표지 생성 기능 구현 | Frontend 코드, 화면 캡처, json-server 연동 |
| 미니프로젝트 5차 | Spring Boot REST API, Entity·Repository·Service·Controller 구현 및 H2 연동 | Backend 코드, API 정의서, 계층별 검증 |
| 5차 DAY 4 | 표지 저장·재생성, 데이터 무결성, Frontend–Backend 연동 검증 및 문서화 | 담당 영역 검증 Issue, API v1.2, E2E 보고서, 통합 README |

- 개인 작업 브랜치에서 개발하고 Pull Request를 통해 `miniproj-5`로 통합합니다.
- GitHub Issues에서 작업 내용·API 명세·검증 결과·변경 사항을 추적합니다.
- 최종 API 명세는 [#89](https://github.com/qkzn1/miniproj-45/issues/89), 최종 AI E2E 결과는 [#90](https://github.com/qkzn1/miniproj-45/issues/90)를 기준으로 합니다. 개별 검증의 커밋과 상세 증빙은 각 Issue를 참고합니다.

## 11. 트러블슈팅

| 문제 | 원인 | 해결 및 결과 |
| --- | --- | --- |
| 부분 수정 시 필수 필드 누락 검증 문제 | 일부 필드만 보내는 PATCH 요청을 전체 등록 객체처럼 검사하면 미전달 필드가 오류로 처리될 수 있음 | PATCH는 Service에서 기존 Entity와 병합 후 검증. SV-01~04 및 Controller 테스트 통과 |
| 수정 중 잘못된 입력으로 데이터 불일치 가능 | 유효한 값과 잘못된 값이 함께 전달되는 수정 요청의 원자성 필요 | `@Transactional` 및 `ConstraintViolationException` 적용, 검증 실패 후 데이터 유지와 flush 후 강제 예외 롤백 테스트 작성 |
| 입력값 오류 응답 불일치 | Service 예외 및 API 정의의 오류 메시지가 초기 통합 응답과 달랐음 | `@RestControllerAdvice`로 공통 JSON 구성, 실제 응답을 기준으로 API 정의서 v1.2 확정 (#89) |
| AI 화면에서 도서 선택 정보 불일치 | Backend 숫자 ID와 select 문자열 ID의 타입 차이 | `String(item.id) === String(bookId)`로 비교하여 도서 선택 및 생성 연동 확인 (#82) |
| OpenAI 요청 실패 (`Failed to fetch`) | AI 담당 검증 보고서에서 제공된 API Key 미적용으로 원인 기록 | 유효한 제공 API Key 입력 후 generations 및 PATCH 요청 200 확인 (#82) |
| 도서 등록 화면에서 장르가 로맨스로 자동 지정 | `BookCreate.jsx`의 초기값이 로맨스로 설정됨 | 초기값을 빈 문자열로 변경, `BookForm.jsx`에 안내 옵션 추가 및 장르 미선택 검증. 최종 E2E 확인 ([#86](https://github.com/qkzn1/miniproj-45/issues/86), #90) |
| 등록·수정 시 빈 항목 안내 개선 필요 | 필수값 오류 안내를 항목별로 구분할 필요 | 빈 항목별 오류 메시지 표시 개선 ([PR #91](https://github.com/qkzn1/miniproj-45/pull/91)) |
| DB 초기화 후 기존 ID 조회 실패 | H2 인메모리 DB 및 `ddl-auto: create` 설정 | 서버 재실행 시 테스트 도서를 다시 등록하고 실제 생성된 ID 사용. 새로고침 유지와 서버 재시작 영속성을 구분 |
| Gradle 실행 경로 오류 | 최상위 폴더에는 Backend Gradle Wrapper가 없거나 이미 backend에서 `cd backend` 실행 | `backend` 폴더에서 `./gradlew` 실행. Service와 Repository 테스트 정상 종료 |

추가 확인: JVM CDS 경고, 테스트 종료 시 `DROP TABLE`, HikariPool Shutdown은 해당 테스트 실행을 실패시키지 않았습니다. 테스트의 `create-drop` 설정에 따른 정리 동작과 정상 종료 로그를 구분했습니다.

## 12. 한계 및 향후 개선 방향

- **영속성:** H2 In-Memory DB는 실습 목적이며 서버 재시작 후 데이터 보존을 지원하지 않습니다. 운영 환경에서는 영구 DB 및 스키마 마이그레이션 적용이 필요합니다.
- **AI 키 관리:** 현재 API Key는 Frontend 상태에서 사용되며 서버나 DB에 저장하지 않습니다. 브라우저 직접 호출 방식은 공개 배포용 보안 구조가 아니므로 실제 서비스에서는 Backend 프록시와 서버 측 비밀키 관리가 필요합니다. 키를 코드·GitHub·스크린샷에 노출하지 않습니다.
- **저장 성공 및 오류 전달:** AI 미리보기는 PATCH 완료 전에 표시될 수 있으므로 실제 저장 성공 안내와 GET 재조회로 확인합니다. 향후 저장 실패 상태를 AI 컴포넌트에도 일관되게 전달하도록 개선할 수 있습니다.
- **AI 옵션:** 이미지 품질만 선택할 수 있고 모델 및 해상도는 고정되어 있습니다.
- **이미지 저장:** 대용량 Data URL 저장·재조회 및 실제 AI 이미지 저장을 검증했으나 최대 처리량·동시 요청·성능 한계는 별도 검증하지 않았습니다. 추후 이미지 파일 또는 Object Storage 기반 저장과 URL 참조, 목록 응답 크기 최적화를 고려합니다.
- **운영 안정성:** 인증·인가, 요청 DTO 분리, HTTP 형식 오류 세분화(405·415 등), 서버 측 검색·페이지네이션 등은 향후 개선 대상으로 남습니다. 현재 포괄 예외 처리기의 모든 HTTP 오류 동작까지 검증한 것은 아닙니다.

## 13. 관련 문서

이 문서는 4·5차 통합 관리용 README입니다. `backend/README_backend.md`는 기존 Backend 안내 문서이며, 최종 실행 설정과 API 명세는 본 문서 및 v1.2 정의서를 우선 참고합니다.

| 문서 | 링크 |
| --- | --- |
| GitHub Repository | [qkzn1/miniproj-45](https://github.com/qkzn1/miniproj-45) |
| API 정의서 v1.1 | [#69](https://github.com/qkzn1/miniproj-45/issues/69) |
| API 정의서 v1.2 최종 | [#89](https://github.com/qkzn1/miniproj-45/issues/89) |
| Controller 검증 | [#80](https://github.com/qkzn1/miniproj-45/issues/80) |
| Service 검증 | [#81](https://github.com/qkzn1/miniproj-45/issues/81) |
| AI / Frontend 검증 | [#82](https://github.com/qkzn1/miniproj-45/issues/82) |
| Domain / Repository 검증 | [#85](https://github.com/qkzn1/miniproj-45/issues/85) |
| 장르 기본값 제거 | [#86](https://github.com/qkzn1/miniproj-45/issues/86) |
| Backend–Frontend 통합 검증 | [#88](https://github.com/qkzn1/miniproj-45/issues/88) |
| AI E2E 최종 검증 | [#90](https://github.com/qkzn1/miniproj-45/issues/90) |
| 등록·수정 오류 메시지 개선 | [PR #91](https://github.com/qkzn1/miniproj-45/pull/91) |

---

**최종 결과:** React Frontend와 Spring Boot Backend를 통합하고 데이터 검증·트랜잭션·AI 표지 저장 기능을 구현했습니다. 담당 영역 검증 **26/26 PASS**, Backend 전체 회귀 테스트 **19/19 PASS**, AI E2E 검증 **PASS**를 기록했습니다.

> 문서 기준: 2026.12.09. API v1.2 및 AI E2E는 `364d90a` 기준이며, 후속 변경 내역과 회귀 테스트 결과는 별도로 기록했습니다. 회귀 테스트 보고서에는 커밋 번호가 포함되지 않아 정확한 실행 HEAD는 별도 확인이 필요합니다. Service 결과는 실제 Gradle 보고서 및 최종 API 정의서의 4/4 PASS를 반영했습니다.
