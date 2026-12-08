package com.aivle.bookapp.domain;

import jakarta.persistence.*;
// [교안 54p] Book Entity의 입력값 검증을 위한 라이브러리
import jakarta.validation.constraints.*;

// [추가 제안] 좋아요 개수의 음수 입력 방지
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "book")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // [교안 54p] 제목의 누락 및 공백 입력 방지
    @NotBlank(message = "제목을 입력해주세요.")

    // [기존 Frontend 기준] 제목 최대 50자 제한
    @Size(max = 50, message = "제목은 50자 이하여야 합니다.")

    @Column(nullable = false, columnDefinition = "TEXT")
    private String title;

    // [교안 54p] 작가 정보의 누락 및 공백 입력 방지
    @NotBlank(message = "작가를 입력해주세요.")

    // [조별 합의] ERD 및 기존 Frontend의 30자 제한
    @Size(max = 30, message = "작가명은 30자 이하여야 합니다.")

    @Column(nullable = false, length = 30)
    private String author;

    // [조별 합의] 도서 장르는 필수 입력값
    @NotBlank(message = "장르를 선택해주세요.")

    // [조별 합의] ERD의 VARCHAR(30) 제약 반영
    @Size(max = 30, message = "장르는 30자 이하여야 합니다.")

    @Column(nullable = false, length = 30)
    private String type;

    // [조별 합의] 도서 내용은 필수 입력값
    @NotBlank(message = "도서 내용을 입력해주세요.")

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // [추가 제안] 좋아요 개수가 음수가 되는 것을 방지
    @PositiveOrZero(message = "좋아요 개수는 0 이상이어야 합니다.")

    @Column(nullable = false)
    private Integer likes;

    @Column(nullable = false)
    private Boolean liked;

    @Column(name = "cover_image_url", columnDefinition = "TEXT")
    private String coverImageUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (likes == null) {
            likes = 0;
        }

        if (liked == null) {
            liked = false;
        }

        if (coverImageUrl == null) {
            coverImageUrl = "";
        }

        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
    }
}