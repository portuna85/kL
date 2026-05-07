package com.kraft;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Kraft — 통합 모놀리식 플랫폼.
 *
 * <p>서브시스템:
 * <ul>
 *     <li>{@code com.kraft.core}  — 공용 기반 (인증·회원·암호화·에러)</li>
 *     <li>{@code com.kraft.lotto} — 로또 (번호추천·QR·당첨매칭)</li>
 *     <li>{@code com.kraft.news}  — IT 뉴스 콘텐츠</li>
 * </ul>
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
@EnableRetry
public class KraftApplication {

    public static void main(String[] args) {
        SpringApplication.run(KraftApplication.class, args);
    }
}
