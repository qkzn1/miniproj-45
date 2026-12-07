package com.aivle.bookapp.repository;

import com.aivle.bookapp.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;

// [교안 53p] JpaRepository를 상속하여 기본 CRUD 기능 제공

// [조별 합의] Book Entity를 데이터 관리 대상으로 지정
// [조별 합의] ERD에 따라 기본키의 자료형은 Long 사용

public interface BookRepository extends JpaRepository<Book, Long> {

    // [교안 53p] JpaRepository에서 제공하는 기본 메서드 활용

    // Create : save(book)
    // Read   : findAll(), findById(id)
    // Update : save(book)
    // Delete : deleteById(id)

    // [조별 합의] 검색, 장르 필터링, 정렬 및 페이지네이션은
    // 기존 React Frontend에서 처리하므로
    // 별도의 사용자 정의 쿼리 메서드는 추가하지 않음

}