package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.repository.BookRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

// Mission 7: 실제 Service + Repository + H2 연동 검증
// 운영/실습 DB와 분리된 테스트 전용 DB를 사용한다.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:book_cover_service_test",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
class BookCoverServiceTest {

    private static final String ORIGINAL_COVER = "https://example.com/cover1.png";
    private static final String NEW_COVER = "https://example.com/cover2.png";

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    private Long bookId;

    @BeforeEach
    void setUp() {
        Book book = new Book();
        book.setTitle("Service 검증용 도서");
        book.setAuthor("박다인");
        book.setType("소설");
        book.setContent("표지 부분 수정 및 기존 데이터 유지 검증");
        book.setLikes(5);
        book.setLiked(true);
        book.setCoverImageUrl(ORIGINAL_COVER);
        bookId = bookService.createBook(book).getId();
        assertNotNull(bookId);
    }

    @AfterEach
    void cleanUp() {
        // 테스트 전용 DB만 정리
        bookRepository.deleteAll();
    }

    private Book updateCover() {
        Book changes = new Book();
        changes.setCoverImageUrl(NEW_COVER);
        bookService.updateBook(bookId, changes);
        // Service 트랜잭션 종료 후 DB에서 다시 읽는다.
        return bookService.getBookById(bookId);
    }

    @Test
    @DisplayName("SV-01 표지 부분 수정")
    void sv01CoverOnlyUpdate() {
        Book before = bookService.getBookById(bookId);
        Book after = updateCover();

        assertAll(
                () -> assertEquals(ORIGINAL_COVER, before.getCoverImageUrl()),
                () -> assertEquals(NEW_COVER, after.getCoverImageUrl())
        );
        System.out.println("[SV-01] PASS: " + before.getCoverImageUrl()
                + " -> " + after.getCoverImageUrl());
    }

    @Test
    @DisplayName("SV-02 기존 도서 데이터 유지")
    void sv02PreserveExistingFields() {
        Book before = bookService.getBookById(bookId);
        Book after = updateCover();

        assertAll(
                () -> assertEquals(NEW_COVER, after.getCoverImageUrl()),
                () -> assertEquals(before.getId(), after.getId()),
                () -> assertEquals(before.getTitle(), after.getTitle()),
                () -> assertEquals(before.getAuthor(), after.getAuthor()),
                () -> assertEquals(before.getType(), after.getType()),
                () -> assertEquals(before.getContent(), after.getContent()),
                () -> assertEquals(before.getLikes(), after.getLikes()),
                () -> assertEquals(before.getLiked(), after.getLiked())
        );
        System.out.println("[SV-02] PASS: id, title, author, type, content, likes, liked 유지");
    }

    @Test
    @DisplayName("SV-03 createdAt 유지 및 updatedAt 갱신")
    void sv03TimestampUpdate() {
        Book before = bookService.getBookById(bookId);
        Book after = updateCover();

        assertAll(
                () -> assertEquals(NEW_COVER, after.getCoverImageUrl()),
                () -> assertNotNull(before.getCreatedAt()),
                () -> assertNotNull(before.getUpdatedAt()),
                () -> assertEquals(before.getCreatedAt(), after.getCreatedAt()),
                () -> assertNotNull(after.getUpdatedAt()),
                () -> assertTrue(after.getUpdatedAt().isAfter(before.getUpdatedAt()))
        );
        System.out.println("[SV-03] PASS: createdAt " + before.getCreatedAt()
                + " -> " + after.getCreatedAt());
        System.out.println("[SV-03] PASS: updatedAt " + before.getUpdatedAt()
                + " -> " + after.getUpdatedAt());
    }

    @Test
    @DisplayName("SV-04 표지 미전달 시 기존 표지 유지")
    void sv04PreserveCoverWhenOmitted() {
        Book before = bookService.getBookById(bookId);
        Book changes = new Book();
        changes.setTitle("수정된 검증용 도서");
        assertNull(changes.getCoverImageUrl());
        bookService.updateBook(bookId, changes);
        Book after = bookService.getBookById(bookId);

        assertAll(
                () -> assertEquals("수정된 검증용 도서", after.getTitle()),
                () -> assertEquals(ORIGINAL_COVER, before.getCoverImageUrl()),
                () -> assertEquals(before.getCoverImageUrl(), after.getCoverImageUrl())
        );
        System.out.println("[SV-04] PASS: 제목 수정 후 기존 표지 유지: "
                + after.getCoverImageUrl());
    }
}
