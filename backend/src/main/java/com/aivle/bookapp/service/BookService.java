
package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.exception.BookNotFoundException;
import com.aivle.bookapp.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    // API-01 도서 목록 조회 (GET /books)
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    // API-02 도서 상세 조회 (GET /books/{id})
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    // API-03 신규 도서 등록 (POST /books)
    public Book createBook(Book book) {
        // 신규 등록 시 ID는 자동 생성
        book.setId(null);

        // Book의 @PrePersist에서 기본값과 날짜 설정
        return bookRepository.save(book);
    }

    // API-04 도서 부분 수정 (PATCH /books/{id})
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

        // 변경된 내용 저장
        return bookRepository.save(book);
    }

    // API-05 도서 삭제 (DELETE /books/{id})
    public void deleteBook(Long id) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        bookRepository.delete(book);
    }
}
