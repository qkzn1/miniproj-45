package com.aivle.bookapp.domain;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// [추가 제안] Service, Controller, DB와 독립적으로
// Book Entity의 입력값 검증 규칙을 검사
class BookValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    // 테스트 시작 전 검증 환경 준비
    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // 테스트 종료 후 검증 환경 정리
    @AfterAll
    static void tearDown() {
        factory.close();
    }

    // [조별 합의] 정상적인 도서 객체 생성
    private Book createValidBook() {

        Book book = new Book();

        book.setTitle("테스트 도서");
        book.setAuthor("윤인성");
        book.setType("소설");
        book.setContent("Domain 입력 검증 테스트입니다.");

        return book;
    }

    // ========================================
    // 1. 정상 입력 검증
    // ========================================

    @Test
    void validBookTest() {

        Book book = createValidBook();

        // 모든 입력 검증 조건을 충족하는지 확인
        assertTrue(validator.validate(book).isEmpty());

        System.out.println("정상 도서 입력 검증 완료");
    }

    // ========================================
    // 2. 제목 검증
    // ========================================

    @Test
    void titleValidationTest() {

        Book book = createValidBook();

        // [교안 54p] 제목 null 입력 검증
        book.setTitle(null);
        assertFalse(validator.validateProperty(
                book, "title").isEmpty());

        // [교안 54p] 제목 빈 문자열 검증
        book.setTitle("");
        assertFalse(validator.validateProperty(
                book, "title").isEmpty());

        // [교안 54p] 제목 공백 입력 검증
        book.setTitle("   ");
        assertFalse(validator.validateProperty(
                book, "title").isEmpty());

        // [기존 Frontend 기준] 제목 50자 허용
        book.setTitle("가".repeat(50));
        assertTrue(validator.validateProperty(
                book, "title").isEmpty());

        // [기존 Frontend 기준] 제목 51자 거부
        book.setTitle("가".repeat(51));
        assertFalse(validator.validateProperty(
                book, "title").isEmpty());

        System.out.println("제목 입력 검증 완료");
    }

    // ========================================
    // 3. 작가 검증
    // ========================================

    @Test
    void authorValidationTest() {

        Book book = createValidBook();

        // [교안 54p] 작가 공백 입력 방지
        book.setAuthor("   ");
        assertFalse(validator.validateProperty(
                book, "author").isEmpty());

        // [조별 합의] 작가 이름 30자 허용
        book.setAuthor("가".repeat(30));
        assertTrue(validator.validateProperty(
                book, "author").isEmpty());

        // [조별 합의] 작가 이름 31자 거부
        book.setAuthor("가".repeat(31));
        assertFalse(validator.validateProperty(
                book, "author").isEmpty());

        System.out.println("작가 입력 검증 완료");
    }

    // ========================================
    // 4. 장르 검증
    // ========================================

    @Test
    void typeValidationTest() {

        Book book = createValidBook();

        // [조별 합의] 장르는 필수 입력값
        book.setType(null);
        assertFalse(validator.validateProperty(
                book, "type").isEmpty());

        // [조별 합의] ERD의 VARCHAR(30) 제한
        book.setType("가".repeat(31));
        assertFalse(validator.validateProperty(
                book, "type").isEmpty());

        System.out.println("장르 입력 검증 완료");
    }

    // ========================================
    // 5. 도서 내용 검증
    // ========================================

    @Test
    void contentValidationTest() {

        Book book = createValidBook();

        // [조별 합의] 도서 내용은 필수 입력값
        book.setContent("   ");

        assertFalse(validator.validateProperty(
                book, "content").isEmpty());

        System.out.println("도서 내용 입력 검증 완료");
    }

    // ========================================
    // 6. 좋아요 개수 검증
    // ========================================

    @Test
    void likesValidationTest() {

        Book book = createValidBook();

        // [조별 합의] 미입력 시 자동 기본값 적용
        book.setLikes(null);
        assertTrue(validator.validateProperty(
                book, "likes").isEmpty());

        // [조별 합의] 좋아요 0 허용
        book.setLikes(0);
        assertTrue(validator.validateProperty(
                book, "likes").isEmpty());

        // [추가 제안] 음수 좋아요 입력 방지
        book.setLikes(-1);
        assertFalse(validator.validateProperty(
                book, "likes").isEmpty());

        System.out.println("좋아요 입력 검증 완료");
    }
}