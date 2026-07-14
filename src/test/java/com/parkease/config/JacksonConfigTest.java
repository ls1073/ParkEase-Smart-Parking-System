package com.parkease.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class JacksonConfigTest {

    @Test
    void objectMapperShouldSerializeLocalDateTime() throws Exception {
        ObjectMapper objectMapper = new JacksonConfig().objectMapper();

        String json = objectMapper.writeValueAsString(Map.of("timestamp", LocalDateTime.of(2024, 1, 2, 3, 4, 5)));

        assertThat(json).contains("2024-01-02T03:04:05");
    }
}
