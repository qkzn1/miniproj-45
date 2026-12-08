
package com.aivle.bookapp.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. 존재하지 않는 도서 요청: 404
    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleBookNotFound(
            BookNotFoundException ex,
            HttpServletRequest request) {

        return createResponse(
                HttpStatus.NOT_FOUND,
                "BOOK_NOT_FOUND",
                ex.getMessage(),
                new LinkedHashMap<>(),
                request
        );
    }

    // 2. POST 요청의 @Valid 검증 실패: 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                )
        );

        return createResponse(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_FAILED",
                "입력값 검증에 실패했습니다.",
                fieldErrors,
                request
        );
    }

    // 3. PATCH 요청의 Service 검증 실패: 400
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = ex.getConstraintViolations()
                .stream()
                .collect(Collectors.toMap(
                        violation -> {
                            String path = violation.getPropertyPath().toString();
                            return path.substring(path.lastIndexOf('.') + 1);
                        },
                        ConstraintViolation::getMessage,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));

        return createResponse(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_FAILED",
                "입력값 검증에 실패했습니다.",
                fieldErrors,
                request
        );
    }

    // 4. 예상하지 못한 서버 내부 오류: 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception ex,
            HttpServletRequest request) {

        ex.printStackTrace();

        return createResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_SERVER_ERROR",
                "서버 내부 오류가 발생했습니다.",
                new LinkedHashMap<>(),
                request
        );
    }

    // 공통 응답 생성 메서드
    private ResponseEntity<ErrorResponse> createResponse(
            HttpStatus status,
            String code,
            String message,
            Map<String, String> fieldErrors,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                code,
                message,
                fieldErrors,
                request.getRequestURI()
        );

        return ResponseEntity.status(status).body(response);
    }

    // 공통 오류 JSON 구조
    public record ErrorResponse(
            int status,
            String error,
            String code,
            String message,
            Map<String, String> fieldErrors,
            String path
    ) {}
}
