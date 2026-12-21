package com.deskmate;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class DeskMateApplicationTests {

    @Test
    void contextLoads() {
        // Passes when the whole app starts against real Postgres and Redis,
        // with no real API key anywhere.
    }
}
