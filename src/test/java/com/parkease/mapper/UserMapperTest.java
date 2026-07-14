package com.parkease.mapper;

import com.parkease.dto.response.UserResponse;
import com.parkease.entity.Role;
import com.parkease.entity.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    @Test
    void shouldMapUserToUserResponse() {
        User user = User.builder()
                .id(1L)
                .firstName("Alice")
                .lastName("Johnson")
                .email("alice@example.com")
                .phone("1234567890")
                .password("secret")
                .role(Role.USER)
                .enabled(true)
                .createdAt(LocalDateTime.of(2024, 1, 1, 10, 0))
                .updatedAt(LocalDateTime.of(2024, 1, 2, 10, 0))
                .build();

        UserResponse response = new UserMapper().toResponse(user);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFirstName()).isEqualTo("Alice");
        assertThat(response.getLastName()).isEqualTo("Johnson");
        assertThat(response.getEmail()).isEqualTo("alice@example.com");
        assertThat(response.getPhone()).isEqualTo("1234567890");
        assertThat(response.getRole()).isEqualTo(Role.USER);
        assertThat(response.isEnabled()).isTrue();
        assertThat(response.getCreatedAt()).isEqualTo(LocalDateTime.of(2024, 1, 1, 10, 0));
        assertThat(response.getUpdatedAt()).isEqualTo(LocalDateTime.of(2024, 1, 2, 10, 0));
    }
}
