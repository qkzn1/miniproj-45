

package com.aivle.bookapp.service;

import com.aivle.bookapp.domain.Book;
import com.aivle.bookapp.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    // 1. 전체 도서 조회 (GET /books)
    public List<Book> findAll() {
        // TODO: 저장된 전체 도서 목록 반환하기
        throw new UnsupportedOperationException("전체 도서 조회 미구현");
    }

    // 2. 도서 상세 조회 (GET /books/{id})
    public Book getBookById(Long id) {
        // TODO: ID로 도서를 조회하고, 없으면 BookNotFoundException 발생시키기
        throw new UnsupportedOperationException("도서 상세 조회 미구현");
    }

    // 3. 신규 도서 등록 (POST /books)
    public Book createBook(Book book) {
        // TODO: 입력받은 도서 정보를 저장하고 저장된 도서 반환하기
        throw new UnsupportedOperationException("도서 등록 미구현");
    }

    // 4. 도서 부분 수정 (PATCH /books/{id})
    public Book updateBook(Long id, Book changes) {
        // TODO: 해당 도서에서 전달받은 필드만 수정하고 수정된 도서 반환하기
        throw new UnsupportedOperationException("도서 부분 수정 미구현");
    }

    // 5. 도서 삭제 (DELETE /books/{id})
    public void deleteBook(Long id) {
        // TODO: ID로 도서를 찾아 삭제하기
        throw new UnsupportedOperationException("도서 삭제 미구현");
    }
}