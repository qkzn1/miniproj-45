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
`application.yml`의 확정된 설정을 기준으로 추가합니다.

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
            └── application.yml
```

※ 현재 공유된 구조를 기준으로 작성했으며, 실제 저장소의 파일명과 위치가
변경되면 갱신합니다.

## 4. 담당 영역 및 진행 상황


  --------------------------------------------------------------------------------------------
  구분              담당 파일 / 영역                   주요 작업             진행 상황
  ----------------- ---------------------------------- --------------------- -----------------
  윤인성            `build.gradle`,                    빌드 및 의존성, 도서  구현 및 검토
                    `domain/Book.java`,                Entity, Repository    
                    `repository/BookRepository.java`   구성                  

  박다인            `service/BookService.java`         도서                  작업 진행 중
                                                       조회·등록·수정·삭제   
                                                       비즈니스 로직         

  최신건            `controller/BookController.java`   REST API 엔드포인트   작업 진행 중
                                                       및 HTTP 응답 연결     

  김서현            `resources/application.yml`,       서버·DB 환경설정      검증 및 테스트
                    `config/WebConfig.java`            검증, CORS 설정 검증, 진행
                                                       Postman API 테스트,   
                                                       풀스택 통합 테스트 및 
                                                       오류 추적             

  진수환            Frontend 영역                      기존 React 화면 및    별도 담당 영역
                                                       Backend API 연동      
  --------------------------------------------------------------------------------------------


## 5. 서버 및 데이터베이스 설정 기준

  항목           목표 설정                   확인 파일
  -------------- --------------------------- -------------------
  Backend Port   `8080`                      `application.yml`
  Database       H2                          `application.yml`
  H2 Console     활성화                      `application.yml`
  JPA DDL Auto   `create`                    `application.yml`
  CORS           Frontend 개발 Origin 허용   `WebConfig.java`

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
  API-05 삭제                `204 No Content`                       미기록      대기
  예외 테스트                입력 오류 `400`, 미존재 ID `404`       미기록      대기
  풀스택 통합 테스트         React와 Backend 간 CRUD 연동           미기록      대기

## 10. 오류 기록 양식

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
