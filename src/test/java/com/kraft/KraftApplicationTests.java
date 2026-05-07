package com.kraft;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class KraftApplicationTests {

    @Test
    void contextLoads() {
        // 컨텍스트가 깨지지 않는지 확인
    }
}
