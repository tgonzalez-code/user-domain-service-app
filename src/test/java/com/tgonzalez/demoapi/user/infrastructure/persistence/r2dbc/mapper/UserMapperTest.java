package com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.mapper;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.entity.UserEntity;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    @Test
    void shouldMapEntityToDomain() {
        LocalDateTime created = LocalDateTime.now();
        UserEntity entity = new UserEntity(5L, "Alice", "alice@example.com", created);

        User domain = UserMapper.mapToDomain(entity);

        assertThat(domain.id()).isEqualTo(new UserId(5L));
        assertThat(domain.name()).isEqualTo(new UserName("Alice"));
        assertThat(domain.email()).isEqualTo(new Email("alice@example.com"));
        assertThat(domain.createdDate()).isEqualTo(created);
    }

    @Test
    void shouldMapDomainToEntity() {
        LocalDateTime created = LocalDateTime.now();
        User domain = new User(new UserId(7L), new UserName("Bob"), new Email("bob@example.com"), created);

        UserEntity entity = UserMapper.mapToEntity(domain);

        assertThat(entity.getId()).isEqualTo(7L);
        assertThat(entity.getName()).isEqualTo("Bob");
        assertThat(entity.getEmail()).isEqualTo("bob@example.com");
        assertThat(entity.getCreatedDate()).isEqualTo(created);
    }

    @Test
    void shouldHandleNullIdWhenMappingToEntity() {
        LocalDateTime created = LocalDateTime.now();
        User domain = new User(null, new UserName("NoId"), new Email("noid@example.com"), created);

        UserEntity entity = UserMapper.mapToEntity(domain);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getName()).isEqualTo("NoId");
    }

    @Test
    void defaultConstructorExistsForCoverage() {
        assertThat(new UserMapper()).isNotNull();
    }
}
