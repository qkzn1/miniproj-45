// [조별 합의] 기존 Backend 패키지 구조 유지
package com.aivle.bookapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// [교안 37p] Spring Boot의 전역 설정 클래스로 등록
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // [교안 37p] Spring MVC의 CORS 설정 메서드 재정의
    @Override
    public void addCorsMappings(CorsRegistry registry) {

        // [교안 37p] 모든 API 경로에 CORS 설정 적용
        registry.addMapping("/**")

                // [교안 36~37p] React 개발 서버의 요청 허용
                .allowedOrigins("http://localhost:5173")

                // [조별 합의] API 정의서의 HTTP 메서드 반영
                // [교안 38p] 사전 확인 요청(OPTIONS) 허용
                .allowedMethods(
                        "GET",
                        "POST",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )

                // [교안 38p] JSON 통신 등 요청 헤더 허용
                .allowedHeaders("*")

                // [조별 합의 기반 설정] 현재 회원 인증 기능 없음
                .allowCredentials(false)

                // [교안 37~38p] 사전 확인 결과 3600초간 캐싱
                .maxAge(3600);
    }
}