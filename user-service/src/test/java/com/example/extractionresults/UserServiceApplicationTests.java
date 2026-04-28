package com.example.extractionresults;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.jwt.secret=test-secret-for-context-loading-123456")
class UserServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
