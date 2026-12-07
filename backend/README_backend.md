# BookApp Backend

## 1. 프로젝트 개요

BookApp은 도서 정보를 등록·조회·수정·삭제하는 서비스를 위한 백엔드
프로젝트입니다.

이 문서는 **Backend 개발 및 통합 진행 상황**을 정리합니다. 프론트엔드
자체 구현은 범위에서 제외하고, Backend 실행 환경과 API, 데이터베이스,
예외 처리 및 통합 테스트를 중심으로 관리합니다.

## 2. 개발 환경

  구분           기술 / 설정
  -------------- -----------------------
  Language       Java
  Framework      Spring Boot
  Build Tool     Gradle
  ORM            Spring Data JPA
  Database       H2
  API Test       Postman
  Backend Port   `8080`
  JPA DDL 설정   `create`
  H2 Console     활성화 여부 확인 필요

※ 실제 Java 및 Spring Boot 버전, H2 접속 정보 등은 `build.gradle`,
`application.yaml`의 확정된 설정을 기준으로 추가합니다.

## 3. Backend 프로젝트 구조

``` text
bookapp/
├── build.gradle
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/aivle/bookapp/
        │       ├── domain/Book.java
        │       ├── repository/BookRepository.java
        │       ├── service/BookService.java
        │       ├── controller/BookController.java
        │       ├── config/WebConfig.java
        │       └── BookappApplication.java
        └── resources/
            └── application.yaml
```

※ 현재 공유된 구조를 기준으로 작성했으며, 실제 저장소의 파일명과 위치가
변경되면 갱신합니다.

## 4. 담당 영역 및 진행 상황

| 담당자 | 담당 파일 / 영역 | 주요 작업 | 진행 상황 |
|---|---|---|---|
| 윤인성 | `build.gradle`, `domain/Book.java`, `repository/BookRepository.java` | 빌드 및 의존성, 도서 Entity·Repository 구성, Repository CRUD 테스트 | 구현 및 테스트 완료 기록 |
| 박다인 | `service/BookService.java` | 도서 조회·등록·수정·삭제 비즈니스 로직 | 구현 완료, Controller 및 통합 테스트 연계 |
| 최신건 | `controller/BookController.java` | REST API 엔드포인트 및 HTTP 응답 연결 | DAY 1 골격 작성 후 DAY 2 CRUD 구현 |
| 진수환 | Frontend 영역 (`App.jsx`, `BookDetail.jsx`) | React 화면과 Backend API 연동, ID 타입 및 응답 호환성 수정, CRUD 통합 테스트 | API 연동 및 CRUD 통합 테스트 완료 기록 |
| 본인(통합·검증 담당) | `resources/application.yaml`, `config/WebConfig.java`, 테스트 및 문서 | 서버·DB 환경설정 및 CORS 검토, Postman 테스트 준비·수행, 풀스택 통합 확인, 오류 추적, README 정리 | 설정 및 테스트 항목 점검, 검증 진행 |

### 담당자별 작업 상세

#### 윤인성 — Domain / Repository

- `BookRepository`가 `JpaRepository<Book, Long>`을 상속하도록 구성
- 검색·필터링·정렬·페이지네이션은 Frontend에서 처리하기로 한 팀 합의에 따라 별도 쿼리 메서드 생략
- `@DataJpaTest` 기반 Repository 독립 테스트 구성
- H2 테스트 DB에서 Entity 필드 및 제약 조건, 등록·조회·수정·삭제 검증
- ID 자동 생성, `likes`, `liked`, `coverImageUrl` 기본값과 `createdAt`, `updatedAt` 자동 생성 확인
- 수정 시 변경하지 않은 작가 정보가 유지되는지 확인
- `BookRepositoryTest` 실행 결과 `BUILD SUCCESSFUL` 기록
- 관련 이슈: [#58 BookRepository 주석 처리 및 테스트 공유](https://github.com/qkzn1/miniproj-45/issues/58)

#### 박다인 — Service

- `findAll()` 전체 도서 조회 및 `getBookById(Long id)` 상세 조회 구현
- 존재하지 않는 ID 요청 시 `BookNotFoundException` 발생 처리
- `createBook(Book book)` 신규 등록 및 ID 자동 생성 처리
- `updateBook(Long id, Book changes)` 부분 수정 구현: 전달된 필드만 변경하고 나머지 기존 값 유지
- `deleteBook(Long id)` 삭제 및 대상 도서 존재 여부 확인
- Postman에서 목록·상세 조회 `200 OK` 확인 기록
- POST, PATCH, DELETE는 Controller 연동 후 추가 검증 대상으로 기록
- 관련 이슈: [#57 BookService CRUD 비즈니스 로직 구현](https://github.com/qkzn1/miniproj-45/issues/57)

#### 최신건 — Controller

- DAY 1에 API-01~API-05 엔드포인트와 메서드 골격 작성
- DAY 2에 `GET /books`, `GET /books/{id}`, `POST /books`, `PATCH /books/{id}`, `DELETE /books/{id}` 구현
- POST 요청에 `@Valid` 적용, PATCH는 부분 수정 요청 특성상 `@Valid` 미적용
- 응답 코드 기준: GET `200`, POST `201`, PATCH `200`, DELETE `204`
- 관련 이슈: [#45 DAY 1 BookController](https://github.com/qkzn1/miniproj-45/issues/45), [#59 DAY 2 BookController 구현](https://github.com/qkzn1/miniproj-45/issues/59)

#### 진수환 — Frontend / Backend API 연동

- `App.jsx`, `BookDetail.jsx`의 API 주소를 `http://localhost:3000/books`에서 `http://localhost:8080/books`로 변경
- React(`5173`)와 Spring Boot(`8080`) 사이 CORS 통과 확인
- Backend `Long` ID와 Frontend 문자열 ID의 비교 문제를 `String(...)` 변환으로 해결
- 목록 갱신, 삭제 후 목록 반영, 선택 도서 조회의 ID 비교 수정
- DELETE `204 No Content` 응답에서 `response.json()`을 호출하지 않고 `response.ok`로 처리
- 상세 화면의 `createdAt`, `updatedAt` 날짜 및 필드 표시 호환성 확인
- Postman `BookApp` 컬렉션에 GET, POST 정상/제목 누락, PATCH, DELETE 요청 구성
- 후속 이슈에서 Frontend에서 목록·상세 조회, 등록·수정·좋아요·삭제의 CRUD 통합 테스트 완료 기록
- 관련 이슈: [#60 API 연동 및 호환성 수정](https://github.com/qkzn1/miniproj-45/issues/60), [#61 API 연동 및 CRUD 통합 테스트 완료](https://github.com/qkzn1/miniproj-45/issues/61)

#### 본인 — 통합·검증 및 문서 관리

- Backend 통합·검증 담당으로 `application.yaml`의 서버·DB 설정과 `WebConfig.java`의 CORS 설정 확인
- Backend 실행 환경, H2 연결, JPA 설정 및 Frontend 개발 Origin 허용 여부 점검
- Postman으로 API 요청 URL, HTTP Method, Request Body, 응답 코드 및 JSON 구조를 확인하는 테스트 절차 정리
- GET·POST·PATCH·DELETE와 잘못된 입력 및 존재하지 않는 ID에 대한 예외 테스트 항목 구성
- Frontend와 Backend의 API 주소·포트 일치, CORS, CRUD 화면 반영 여부를 확인하는 통합 테스트 항목 정리
- Controller → Service → Repository → DB 및 환경설정 중 오류 발생 계층을 추적할 수 있도록 테스트 결과·오류 기록 양식 작성
- Backend README 작성 및 팀 작업 내역·검증 기준 업데이트, Git 브랜치 커밋 및 통합 반영
- 실제 테스트 결과가 확인되지 않은 항목은 완료로 표시하지 않고 진행 상태로 관리


## 5. 서버 및 데이터베이스 설정 기준

  항목           목표 설정                   확인 파일
  -------------- --------------------------- -------------------
  Backend Port   `8080`                      `application.yaml`
  Database       H2                          `application.yaml`
  H2 Console     활성화                      `application.yaml`
  JPA DDL Auto   `create`                    `application.yaml`
  CORS           `http://localhost:5173` 허용   `WebConfig.java`

### 실행 방법

Windows 환경에서 Backend 프로젝트 디렉터리(`bookapp`)로 이동한 뒤
실행합니다.

``` bash
gradlew.bat bootRun
```

서버 기본 주소: `http://localhost:8080`

H2 Console 주소(활성화 및 경로 설정 확인 후 사용):
`http://localhost:8080/h2-console`

> H2 JDBC URL, 사용자명, 비밀번호 및 허용 Origin은 실제 설정 파일과 팀의
> 확정값을 확인한 뒤 기록합니다. `ddl-auto: create`는 실행 시 스키마를
> 새로 생성하므로 기존 데이터가 유지되지 않을 수 있습니다.

## 6. API 목록 및 검증 기준

  API      Method   Endpoint        기능                  기대 상태 코드
  -------- -------- --------------- --------------------- ------------------
  API-01   GET      `/books`        전체 도서 목록 조회   `200 OK`
  API-02   GET      `/books/{id}`   도서 상세 조회        `200 OK`
  API-03   POST     `/books`        신규 도서 등록        `201 Created`
  API-04   PATCH    `/books/{id}`   도서 부분 수정        `200 OK`
  API-05   DELETE   `/books/{id}`   도서 삭제             `204 No Content`

### 공통 오류 검증 기준

  상황                              기대 상태 코드
  --------------------------------- -----------------------------
  필수 입력값 누락 또는 검증 실패   `400 Bad Request`
  존재하지 않는 도서 조회           `404 Not Found`
  존재하지 않는 도서 수정           `404 Not Found`
  존재하지 않는 도서 삭제           `404 Not Found`
  예상하지 못한 서버 내부 오류      `500 Internal Server Error`

※ 위 내용은 API 검증 기준이며, 실제 예외 처리 구현 및 응답 형식은
Backend 구현과 팀 합의에 따라 확정합니다.

## 7. Postman 테스트 체크리스트

-   [ ] Local Backend Environment에 `base_url` 등록
    (`http://localhost:8080`)
-   [ ] API-01 전체 목록 조회: 정상 응답 및 빈 배열 확인
-   [ ] API-02 상세 조회: 존재하는 ID와 존재하지 않는 ID 확인
-   [ ] API-03 신규 등록: Request Body, `201` 상태 코드, 생성된 객체
    확인
-   [ ] API-04 부분 수정: 전달한 필드만 변경되는지 확인
-   [ ] API-05 삭제: `204` 응답 및 삭제 후 재조회 확인
-   [ ] 잘못된 입력값에 대한 `400` 응답 확인
-   [ ] 존재하지 않는 ID에 대한 `404` 응답 확인
-   [ ] 서버 로그와 응답을 대조하여 오류 발생 위치 확인

## 8. 풀스택 통합 테스트 체크리스트

-   [ ] Frontend API 주소가 `http://localhost:8080/books`를 사용하도록
    연결
-   [ ] 목록 및 상세 조회 데이터가 React 화면에 표시되는지 확인
-   [ ] 신규 도서 등록 후 목록에 반영되는지 확인
-   [ ] 도서 수정 및 좋아요 변경 결과가 화면에 반영되는지 확인
-   [ ] 도서 삭제 후 목록에서 제거되는지 확인
-   [ ] 브라우저 개발자 도구에서 CORS 오류 여부 확인
-   [ ] 기존 검색·정렬·필터 등 확장 기능이 유지되는지 확인
-   [ ] 오류 발생 시 재현 방법, 기대 결과, 실제 결과 및 로그 기록

## 9. 테스트 결과 기록

테스트 실행 후 실제 결과를 기록합니다. 실행 전에는 완료로 표시하지
않습니다.

  테스트 항목                기대 결과                              실제 결과   상태 / 비고
  -------------------------- -------------------------------------- ----------- -------------
  Backend 실행 및 환경설정   서버 `8080` 실행, H2 연결              미기록      대기
  CORS 검증                  허용된 Frontend Origin에서 요청 성공   미기록      대기
  API-01 목록 조회           `200 OK` 및 배열 반환                  미기록      대기
  API-02 상세 조회           `200 OK` 및 단일 객체 반환             미기록      대기
  API-03 신규 등록           `201 Created` 및 생성 객체 반환        미기록      대기
  API-04 부분 수정           `200 OK` 및 수정 객체 반환             미기록      대기
  API-05 삭제                `204 No Content`                    미기록      대기
  예외 테스트                입력 오류 `400`, 미존재 ID `404`       미기록      대기
  풀스택 통합 테스트         React와 Backend 간 CRUD 연동           미기록      대기

## 10. GitHub 작업 이슈 및 진행 현황

| 담당자 | 이슈 | 핵심 내용 |
|---|---|---|
| 진수환 | [#61](https://github.com/qkzn1/miniproj-45/issues/61) | Frontend(`5173`)와 Backend(`8080`) 연동 및 CRUD 통합 테스트 완료 기록 |
| 진수환 | [#60](https://github.com/qkzn1/miniproj-45/issues/60) | API 주소·ID 타입·DELETE 응답 호환성 수정, Postman 요청 구성 |
| 최신건 | [#59](https://github.com/qkzn1/miniproj-45/issues/59) | DAY 2 BookController CRUD 구현 |
| 최신건 | [#45](https://github.com/qkzn1/miniproj-45/issues/45) | DAY 1 BookController 엔드포인트 골격 및 API 매핑 |
| 윤인성 | [#58](https://github.com/qkzn1/miniproj-45/issues/58) | Repository CRUD 테스트 및 기본값·날짜 검증 |
| 박다인 | [#57](https://github.com/qkzn1/miniproj-45/issues/57) | BookService CRUD 비즈니스 로직 구현 |

### 통합 관점에서 확인할 사항

- Frontend API Base URL은 `http://localhost:8080/books`로 Backend 포트와 일치해야 합니다.
- Frontend 개발 Origin은 `http://localhost:5173`이며, 실제 CORS 허용 설정과 브라우저 요청으로 확인합니다.
- Backend ID는 `Long`, Frontend에서 문자열로 다루는 ID는 비교 시 문자열 변환을 적용합니다.
- DELETE 응답은 `204 No Content`이므로 응답 본문 JSON 파싱을 시도하지 않습니다.
- POST의 필수값 누락 `400`, 미존재 ID `404`는 API 기대 기준과 실제 예외 응답을 별도로 검증합니다.
- 각 이슈의 완료 기록과 본인의 테스트 수행 여부를 혼동하지 않으며, 본인이 직접 확인한 결과만 테스트 결과표에 완료로 반영합니다.


## 11. 오류 기록 양식

  -----------------------------------------------------------------------
  항목                                기록 내용
  ----------------------------------- -----------------------------------
  발생 일시                           오류가 발생한 날짜 및 시간

  테스트 항목                         관련 API 또는 화면 기능

  요청 정보                           URL, Method, Request Body

  기대 결과                           명세서상 기대 상태 코드 및 응답

  실제 결과                           실제 상태 코드 및 응답 본문

  오류 로그                           IntelliJ 콘솔 또는 브라우저 Console

  추정 발생 계층                      Frontend / Controller / Service /
                                      Repository / DB / 설정

  조치 내용                           수정 사항 및 재검증 결과
  -----------------------------------------------------------------------

------------------------------------------------------------------------

**문서 관리 원칙** - 구현 완료 여부와 테스트 완료 여부를 구분합니다. -
API 명세와 실제 구현이 다르면 차이를 기록하고 팀과 조율합니다. -
환경설정 변경 시 본 문서의 실행 방법과 설정 기준을 함께 갱신합니다. -
