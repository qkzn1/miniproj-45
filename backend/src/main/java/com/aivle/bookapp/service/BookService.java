package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.exception.BookNotFoundException;
import com.aivle.bookapp.repository.BookRepository;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final Validator validator;

    // API-01 도서 목록 조회 (GET /books)
    @Transactional(readOnly = true)
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    // API-02 도서 상세 조회 (GET /books/{id})
    @Transactional(readOnly = true)
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    // API-03 신규 도서 등록 (POST /books)
    @Transactional
    public Book createBook(Book book) {
        // 신규 등록 시 ID는 자동 생성
        book.setId(null);
        // Book의 @PrePersist에서 기본값과 날짜 설정
        return bookRepository.save(book);
    }

    // API-04 도서 부분 수정 (PATCH /books/{id})
    @Transactional
    public Book updateBook(Long id, Book changes) {

        // 기존 도서 조회
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        // 전달된 필드만 변경
        if (changes.getTitle() != null) {
            book.setTitle(changes.getTitle());
        }

        if (changes.getAuthor() != null) {
            book.setAuthor(changes.getAuthor());
        }

        if (changes.getType() != null) {
            book.setType(changes.getType());
        }

        if (changes.getContent() != null) {
            book.setContent(changes.getContent());
        }

        if (changes.getLikes() != null) {
            book.setLikes(changes.getLikes());
        }

        if (changes.getLiked() != null) {
            book.setLiked(changes.getLiked());
        }

        if (changes.getCoverImageUrl() != null) {
            book.setCoverImageUrl(changes.getCoverImageUrl());
        }

        // 기존 Book.java 검증 규칙 활용
        Set<ConstraintViolation<Book>> violations =
                validator.validate(book);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(
                    "입력값 검증에 실패했습니다.",
                    violations
            );
        }

        // 검증 통과 시 저장
        // @PreUpdate로 updatedAt 갱신
        return bookRepository.save(book);
    }

    // API-05 도서 삭제 (DELETE /books/{id})
    @Transactional
    public void deleteBook(Long id) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        bookRepository.delete(book);
    }
}
