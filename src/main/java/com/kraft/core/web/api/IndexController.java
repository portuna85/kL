package com.kraft.core.web.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 루트 헬스체크 / 정보 페이지.
 */
@RestController
public class IndexController {

    @GetMapping("/")
    public Map<String, Object> index() {
        return Map.of(
                "service", "kraft",
                "status", "ok",
                "subsystems", Map.of(
                        "core",  "/api/auth",
                        "lotto", "/api/lotto",
                        "news",  "/api/news"
                ),
                "docs", "/docs/index.html"
        );
    }
}
