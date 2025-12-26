package com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserEntityTest {

    @Test
    @DisplayName("builder should populate all fields")
    void builderPopulatesFields() {
        LocalDateTime now = LocalDateTime.now();
        UserEntity entity = UserEntity.builder()
                                      .id(5L)
                                      .name("Alice")
                                      .email("alice@example.com")
                                      .createdDate(now)
                                      .build();

        assertThat(entity.getId()).isEqualTo(5L);
        assertThat(entity.getName()).isEqualTo("Alice");
        assertThat(entity.getEmail()).isEqualTo("alice@example.com");
        assertThat(entity.getCreatedDate()).isEqualTo(now);
    }

    @Test
    @DisplayName("setters should mutate values")
    void settersWork() {
        LocalDateTime now = LocalDateTime.now();
        UserEntity entity = new UserEntity();
        entity.setName("Bob");
        entity.setEmail("bob@example.com");
        entity.setCreatedDate(now);

        assertThat(entity.getName()).isEqualTo("Bob");
        assertThat(entity.getEmail()).isEqualTo("bob@example.com");
        assertThat(entity.getCreatedDate()).isEqualTo(now);
    }
}
