package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.exception.BookNotFoundException;
import com.aivle.bookapp.repository.BookRepository;

import jakarta.validation.ConstraintViolationException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

// [교안 55p] Service 계층의 트랜잭션 적용 검증
// [추가 검증] 실제 Service와 Repository를 연결하여
// 정상 수정 및 검증 실패 이후 데이터 무결성 확인

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:book_transaction_test",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
class BookTransactionTest {

    @Autowired
    private BookService bookService;


    @Autowired
    private BookRepository bookRepository;

    // [추가 검증] 테스트용 트랜잭션 경계 설정
    @Autowired
    private PlatformTransactionManager transactionManager;

    // [검증 목적] 실제 DB에 반영된 데이터 직접 확인
    @Autowired
    private JdbcTemplate jdbcTemplate;


    // ========================================
    // 테스트용 정상 도서 생성
    // ========================================

    private Book createValidBook() {

        Book book = new Book();

        book.setTitle("트랜잭션 테스트");
        book.setAuthor("윤인성");
        book.setType("소설");
        book.setContent("데이터 무결성 검증용 도서입니다.");

        return bookService.createBook(book);
    }

    // [검증 목적] 각 테스트가 서로 영향을 주지 않도록
    // 테스트 전용 DB의 데이터를 정리

    @AfterEach
    void cleanUp() {
        bookRepository.deleteAll();
    }

    // ========================================
    // TEST 01. 정상 도서 수정
    // ========================================

    @Test
    void validUpdateTest() {

        Book savedBook = createValidBook();
        Long id = savedBook.getId();

        Book before = bookService.getBookById(id);

        Book changes = new Book();

        changes.setTitle("수정된 테스트 도서");
        changes.setLikes(1);
        changes.setLiked(true);

        bookService.updateBook(id, changes);

        // [검증 목적] 수정 작업 완료 이후 실제 DB 재조회

        Book after = bookService.getBookById(id);

        assertAll(
                () -> assertEquals(
                        "수정된 테스트 도서", after.getTitle()),

                () -> assertEquals(1, after.getLikes()),

                () -> assertEquals(true, after.getLiked()),

                // 미전달 필드 유지
                () -> assertEquals(
                        before.getAuthor(), after.getAuthor()),

                () -> assertEquals(
                        before.getContent(), after.getContent()),

                // 최초 등록일 유지
                () -> assertEquals(
                        before.getCreatedAt(), after.getCreatedAt())
        );

        System.out.println("정상 도서 수정 검증 완료");
    }

    // ========================================
    // TEST 02. 비정상 수정 및 데이터 무결성
    // ========================================

    @Test
    void invalidUpdateRollbackTest() {

        Book savedBook = createValidBook();
        Long id = savedBook.getId();

        // 변경 이전 데이터 확보
        Book before = bookService.getBookById(id);

        Book changes = new Book();

        // 정상적인 수정값
        changes.setTitle("변경된 도서 제목");

        // 비정상적인 수정값
        changes.setLikes(-1);

        // [Issue #70] Service의 Validator 검증 실패 시
        // ConstraintViolationException 발생 확인

        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class,
                () -> bookService.updateBook(id, changes)
        );

        // [검증 목적] 실제로 likes 필드에서
        // 입력값 검증에 실패했는지 확인

        assertTrue(
                exception.getConstraintViolations()
                        .stream()
                        .anyMatch(violation ->
                                violation.getPropertyPath()
                                        .toString()
                                        .equals("likes"))
        );

        // [검증 목적] 예외 발생 이후 DB 재조회

        Book after = bookService.getBookById(id);

        // 정상 변경값과 비정상 변경값이
        // 모두 저장되지 않았는지 확인

        assertAll(
                () -> assertEquals(
                        before.getTitle(), after.getTitle()),

                () -> assertEquals(
                        before.getAuthor(), after.getAuthor()),

                () -> assertEquals(
                        before.getType(), after.getType()),

                () -> assertEquals(
                        before.getContent(), after.getContent()),

                () -> assertEquals(
                        before.getLikes(), after.getLikes()),

                () -> assertEquals(
                        before.getLiked(), after.getLiked()),

                () -> assertEquals(
                        before.getCoverImageUrl(),
                        after.getCoverImageUrl()),

                // 등록일 및 수정일 변경 방지 확인
                () -> assertEquals(
                        before.getCreatedAt(), after.getCreatedAt()),

                () -> assertEquals(
                        before.getUpdatedAt(), after.getUpdatedAt())
        );

        System.out.println("비정상 수정 예외 발생 확인");
        System.out.println("기존 도서 데이터 유지 확인");
        System.out.println("등록일 및 수정일 유지 확인");
    }

    // ========================================
    // TEST 03. 존재하지 않는 도서 요청
    // ========================================

    @Test
    void bookNotFoundTest() {

        Book savedBook = createValidBook();
        Long id = savedBook.getId();

        Long invalidId = Long.MAX_VALUE;

        long beforeCount = bookRepository.count();

        Book changes = new Book();
        changes.setTitle("존재하지 않는 도서 수정");

        // [교안 55p] 사용자 정의 예외 발생 확인

        assertThrows(
                BookNotFoundException.class,
                () -> bookService.updateBook(invalidId, changes)
        );

        assertThrows(
                BookNotFoundException.class,
                () -> bookService.deleteBook(invalidId)
        );

        // [검증 목적] 잘못된 요청이 기존 DB에
        // 영향을 주지 않았는지 확인

        assertEquals(beforeCount, bookRepository.count());

        Book after = bookService.getBookById(id);

        assertEquals("트랜잭션 테스트", after.getTitle());

        System.out.println("존재하지 않는 도서 예외 검증 완료");


    }
    // ========================================
    // TEST 04. 실제 SQL 실행 이후 롤백 검증
    // ========================================

    @Test
    void rollbackAfterFlushTest() {

        // [검증 목적] 정상 도서를 먼저 등록하고 커밋
        Book savedBook = createValidBook();
        Long id = savedBook.getId();

        Book before = bookService.getBookById(id);

        // [추가 검증] 테스트용 트랜잭션 생성
        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        // 강제 예외 객체 생성
        IllegalStateException forcedException =
                new IllegalStateException("롤백 검증용 강제 예외");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> transactionTemplate.executeWithoutResult(status -> {

                    Book changes = new Book();

                    changes.setTitle("롤백 검증용 변경 제목");
                    changes.setLikes(5);
                    changes.setLiked(true);

                    // 실제 Service 수정 로직 실행
                    bookService.updateBook(id, changes);

                    // [검증 목적] UPDATE SQL을 DB에 실행
                    // flush는 commit과 다름
                    bookRepository.flush();

                    // [검증 목적] 현재 트랜잭션 내에서
                    // 실제 DB에 수정값이 반영되었는지 확인
                    String databaseTitle = jdbcTemplate.queryForObject(
                            "SELECT title FROM book WHERE id = ?",
                            String.class,
                            id
                    );

                    assertEquals(
                            "롤백 검증용 변경 제목",
                            databaseTitle
                    );

                    System.out.println("UPDATE SQL 실행 및 DB 반영 확인");

                    // [추가 검증] 커밋 이전 강제 예외 발생
                    throw forcedException;
                })
        );

        // 의도한 강제 예외가 발생했는지 확인
        assertSame(forcedException, exception);

        // [검증 목적] 트랜잭션 종료 이후 DB 재조회
        Book after = bookService.getBookById(id);

        assertAll(
                () -> assertEquals(
                        before.getTitle(), after.getTitle()),

                () -> assertEquals(
                        before.getLikes(), after.getLikes()),

                () -> assertEquals(
                        before.getLiked(), after.getLiked()),

                () -> assertEquals(
                        before.getCreatedAt(), after.getCreatedAt()),

                () -> assertEquals(
                        before.getUpdatedAt(), after.getUpdatedAt())
        );

        System.out.println("강제 예외 발생 확인");
        System.out.println("트랜잭션 롤백 확인");
        System.out.println("기존 데이터 및 날짜 복구 확인");
    }
}