package com.aivle.bookapp.repository;

import com.aivle.bookapp.domain.Book;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;

import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.persistence.EntityManager;
import java.io.ByteArrayInputStream;

// [교안 57p] AI 표지 이미지의 대용량 Data URL 저장
// [추가 검증] Repository 계층의 이미지 저장 기능 독립 검증

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
class BookCoverRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    // [추가 검증] 실제 DB에 저장된 데이터 확인
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // [추가 검증] 영속성 컨텍스트 초기화 및 실제 DB 재조회
    @Autowired
    private EntityManager entityManager;




    // ========================================
    // 테스트용 이미지 Data URL 생성
    // ========================================

    private String createLargeImageDataUrl(long seed)
            throws IOException {

        BufferedImage image = new BufferedImage(
                1024,
                1536,
                BufferedImage.TYPE_INT_RGB
        );

        Random random = new Random(seed);

        // 압축률을 낮춰 MB 단위의 이미지 생성
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {

                image.setRGB(
                        x,
                        y,
                        random.nextInt(0x1000000)
                );
            }
        }

        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        assertTrue(ImageIO.write(image, "png", output));

        String base64 = Base64.getEncoder()
                .encodeToString(output.toByteArray());

        return "data:image/png;base64," + base64;
    }


    // ========================================
    // 테스트용 정상 Book Entity 생성
    // ========================================

    private Book createValidBook() {

        Book book = new Book();

        book.setTitle("Mission 7 표지 검증 도서");
        book.setAuthor("테스트 작가");
        book.setType("소설");
        book.setContent("대용량 이미지 저장 검증용 도서입니다.");

        return book;
    }


    // ========================================
    // DR-02. 대용량 이미지 데이터 저장 검증
    // ========================================

    @Test
    void saveLargeCoverImageTest() throws IOException {

        // 1. 테스트용 이미지 Data URL 생성
        String dataUrl = createLargeImageDataUrl(42L);

        // MB 단위 데이터가 생성되었는지 확인
        assertTrue(dataUrl.length() >= 1_000_000);

        // 2. Book Entity 생성 및 이미지 데이터 전달
        Book book = createValidBook();

        book.setCoverImageUrl(dataUrl);

        // 3. 실제 DB에 저장 및 SQL 실행
        Book savedBook = bookRepository.saveAndFlush(book);

        assertNotNull(savedBook.getId());

        // 4. 실제 DB에 저장된 문자열 길이 조회
        Long storedLength = jdbcTemplate.queryForObject(
                "SELECT LENGTH(cover_image_url) " +
                        "FROM book WHERE id = ?",
                Long.class,
                savedBook.getId()
        );

        assertNotNull(storedLength);

        // 5. 저장 전후 데이터 길이 검증
        assertEquals(
                (long) dataUrl.length(),
                storedLength.longValue()
        );

        // 6. 검증 결과 출력
        System.out.println("===== DR-02 검증 결과 =====");
        System.out.println("도서 ID: " + savedBook.getId());
        System.out.println("원본 데이터 길이: " + dataUrl.length());
        System.out.println("DB 저장 데이터 길이: " + storedLength);
        System.out.println("대용량 이미지 저장 검증 완료");
    }
    // ========================================
    // DR-03. 이미지 데이터 재조회 및 무결성 검증
    // ========================================

    @Test
    void retrieveCoverImageTest() throws IOException {

        // 1. 원본 이미지 Data URL 생성
        String originalDataUrl = createLargeImageDataUrl(42L);

        assertTrue(originalDataUrl.length() >= 1_000_000);

        // 2. Book Entity 생성 및 이미지 저장
        Book book = createValidBook();

        book.setCoverImageUrl(originalDataUrl);

        Book savedBook = bookRepository.saveAndFlush(book);

        Long id = savedBook.getId();

        assertNotNull(id);

        // 3. 영속성 컨텍스트 초기화
        // [추가 검증] 기존 Entity가 아닌 실제 DB 데이터 조회
        entityManager.clear();

        // 4. 저장된 도서 데이터 재조회
        Book retrievedBook = bookRepository.findById(id)
                .orElseThrow();

        String retrievedDataUrl =
                retrievedBook.getCoverImageUrl();

        assertNotNull(retrievedDataUrl);

        // 5. 저장 전후 문자열 길이 비교
        assertEquals(
                originalDataUrl.length(),
                retrievedDataUrl.length()
        );

        // 6. 원본과 재조회 데이터 전체 비교
        assertTrue(
                originalDataUrl.equals(retrievedDataUrl),
                "원본 이미지 데이터와 DB 조회값이 일치하지 않습니다."
        );

        // 7. Data URL 형식 확인
        String prefix = "data:image/png;base64,";

        assertTrue(retrievedDataUrl.startsWith(prefix));

        // 8. Base64 데이터 디코딩
        String base64 = retrievedDataUrl.substring(
                prefix.length()
        );

        byte[] imageBytes = Base64.getDecoder()
                .decode(base64);

        // 9. 실제 PNG 이미지 복원
        BufferedImage restoredImage = ImageIO.read(
                new ByteArrayInputStream(imageBytes)
        );

        assertNotNull(restoredImage);

        // 10. 복원된 이미지 해상도 확인
        assertEquals(1024, restoredImage.getWidth());
        assertEquals(1536, restoredImage.getHeight());

        // 11. 검증 결과 출력
        System.out.println("===== DR-03 검증 결과 =====");
        System.out.println("도서 ID: " + id);

        System.out.println(
                "원본 데이터 길이: " + originalDataUrl.length()
        );

        System.out.println(
                "재조회 데이터 길이: " + retrievedDataUrl.length()
        );

        System.out.println(
                "전체 데이터 일치 여부: "
                        + originalDataUrl.equals(retrievedDataUrl)
        );

        System.out.println(
                "복원 이미지 크기: " + imageBytes.length + " bytes"
        );

        System.out.println(
                "복원 이미지 해상도: "
                        + restoredImage.getWidth()
                        + " x "
                        + restoredImage.getHeight()
        );

        System.out.println("이미지 데이터 무결성 검증 완료");
    }
    // ========================================
    // DR-04. 이미지 교체 저장 검증
    // ========================================

    @Test
    void replaceCoverImageTest() throws IOException {

        // 1. 기존 이미지와 새로운 이미지 생성
        String originalDataUrl = createLargeImageDataUrl(42L);
        String newDataUrl = createLargeImageDataUrl(43L);

        // 두 이미지 모두 MB 단위 데이터인지 확인
        assertTrue(originalDataUrl.length() >= 1_000_000);
        assertTrue(newDataUrl.length() >= 1_000_000);

        // 서로 다른 이미지인지 확인
        assertFalse(
                originalDataUrl.equals(newDataUrl),
                "기존 이미지와 새로운 이미지가 동일합니다."
        );

        // 2. 기존 이미지가 포함된 도서 등록
        Book book = createValidBook();

        book.setCoverImageUrl(originalDataUrl);

        Book savedBook = bookRepository.saveAndFlush(book);

        Long id = savedBook.getId();

        assertNotNull(id);

        // 3. 기존 이미지의 실제 DB 저장 확인
        entityManager.clear();

        Book before = bookRepository.findById(id)
                .orElseThrow();

        assertTrue(
                originalDataUrl.equals(before.getCoverImageUrl())
        );

        // 이미지 교체 전 전체 도서 건수
        long countBefore = bookRepository.count();

        // 4. 기존 도서의 이미지 교체
        before.setCoverImageUrl(newDataUrl);

        bookRepository.saveAndFlush(before);

        // 5. 영속성 컨텍스트 초기화 및 DB 재조회
        entityManager.clear();

        Book after = bookRepository.findById(id)
                .orElseThrow();

        String retrievedDataUrl = after.getCoverImageUrl();

        assertNotNull(retrievedDataUrl);

        // 6. 새로운 이미지와 재조회 데이터 비교
        assertEquals(
                newDataUrl.length(),
                retrievedDataUrl.length()
        );

        assertTrue(
                newDataUrl.equals(retrievedDataUrl),
                "새로운 이미지가 정상적으로 저장되지 않았습니다."
        );

        // 7. 기존 이미지가 정상적으로 교체되었는지 확인
        assertFalse(
                originalDataUrl.equals(retrievedDataUrl),
                "기존 이미지가 그대로 남아 있습니다."
        );

        // 8. 기존 도서의 ID 유지 확인
        assertEquals(id, after.getId());

        // 9. 이미지 교체 이후 전체 도서 건수 확인
        long countAfter = bookRepository.count();

        assertEquals(countBefore, countAfter);

        // 10. 검증 결과 출력
        System.out.println("===== DR-04 검증 결과 =====");
        System.out.println("도서 ID: " + id);

        System.out.println(
                "기존 이미지 길이: " + originalDataUrl.length()
        );

        System.out.println(
                "새로운 이미지 길이: " + newDataUrl.length()
        );

        System.out.println(
                "재조회 이미지 길이: " + retrievedDataUrl.length()
        );

        System.out.println(
                "새로운 이미지 일치 여부: "
                        + newDataUrl.equals(retrievedDataUrl)
        );

        System.out.println(
                "기존 이미지 일치 여부: "
                        + originalDataUrl.equals(retrievedDataUrl)
        );

        System.out.println(
                "도서 ID 유지 여부: " + id.equals(after.getId())
        );

        System.out.println("교체 전 도서 건수: " + countBefore);
        System.out.println("교체 후 도서 건수: " + countAfter);

        System.out.println("이미지 교체 저장 검증 완료");
    }
}