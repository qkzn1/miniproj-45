package com.aivle.bookapp.repository;

import com.aivle.bookapp.domain.Book;
import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

// [추가 제안] Service 및 Controller와 독립적으로
// Repository의 DB 접근 기능을 검증하기 위한 테스트
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
class BookRepositoryTest {

    // [교안 53p] JpaRepository 기본 CRUD 메서드 사용
    @Autowired
    private BookRepository bookRepository;

    // [추가 제안] DB 반영 및 재조회 검증에 사용
    @Autowired
    private EntityManager entityManager;

    @Test
    void crudTest() {

        // ========================================
        // 1. CREATE - 신규 도서 등록
        // ========================================

        // [조별 합의] 신규 등록 필수 입력값 4종
        Book book = new Book();

        book.setTitle("테스트 도서");
        book.setAuthor("윤인성");
        book.setType("소설");
        book.setContent("Repository 검증용 도서입니다.");

        Book savedBook = bookRepository.saveAndFlush(book);

        // [조별 합의] ID 자동 생성 검증
        Long id = savedBook.getId();
        assertNotNull(id);

        entityManager.clear();

        // ========================================
        // 2. READ - 전체 및 상세 조회
        // ========================================

        // [교안 53p] 전체 도서 조회 검증
        assertFalse(bookRepository.findAll().isEmpty());

        // [교안 53p] ID 기반 상세 조회 검증
        Book foundBook = bookRepository.findById(id)
                .orElseThrow();

        assertEquals("테스트 도서", foundBook.getTitle());
        assertEquals("윤인성", foundBook.getAuthor());

        // [조별 합의] 기본값 자동 설정 검증
        assertEquals(0, foundBook.getLikes());
        assertEquals(false, foundBook.getLiked());
        assertEquals("", foundBook.getCoverImageUrl());

        // [조별 합의] 날짜 자동 생성 검증
        assertNotNull(foundBook.getCreatedAt());
        assertNotNull(foundBook.getUpdatedAt());

        // ========================================
        // 3. UPDATE - 기존 도서 수정
        // ========================================

        // [교안 47p] Repository 수정 기능 검증
        foundBook.setTitle("수정된 테스트 도서");
        foundBook.setLikes(1);
        foundBook.setLiked(true);

        bookRepository.saveAndFlush(foundBook);

        entityManager.clear();

        Book updatedBook = bookRepository.findById(id)
                .orElseThrow();

        // 수정한 데이터가 DB에 반영되었는지 확인
        assertEquals("수정된 테스트 도서",
                updatedBook.getTitle());

        assertEquals(1, updatedBook.getLikes());
        assertEquals(true, updatedBook.getLiked());

        // [조별 합의] 수정하지 않은 기존 데이터 유지
        assertEquals("윤인성", updatedBook.getAuthor());

        // ========================================
        // 4. DELETE - 도서 삭제
        // ========================================

        // [교안 47p] Repository 삭제 기능 검증
        bookRepository.deleteById(id);
        bookRepository.flush();

        entityManager.clear();

        // 삭제된 도서가 더 이상 존재하지 않는지 확인
        assertFalse(bookRepository.existsById(id));

        System.out.println("Repository CRUD 테스트 완료");
    }
}