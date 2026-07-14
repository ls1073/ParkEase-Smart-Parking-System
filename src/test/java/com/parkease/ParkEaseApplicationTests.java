package com.parkease;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifies that the Spring application context loads successfully.
 */
@SpringBootTest
@ActiveProfiles("test")
class ParkEaseApplicationTests {

    @Test
    void contextLoads() {
        // If the application context fails to load, this test will fail.
    }
}
