package com.tgonzalez.demoapi.user.domain;

import com.tgonzalez.demoapi.user.domain.factory.UserFactory;
import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserFactoryTest {

    @Test
    void shouldCreateNewUserWithNullIdAndNow() {
        User user = UserFactory.newUser("Alice", "alice@example.com");

        assertThat(user.id()).isNotNull();
        assertThat(user.id().value()).isNull();
        assertThat(user.name().value()).isEqualTo("Alice");
        assertThat(user.email().value()).isEqualTo("alice@example.com");
        assertThat(user.createdDate()).isNotNull();
    }

    @Test
    void shouldRehydrateUserWithGivenValues() {
        LocalDateTime created = LocalDateTime.now().minusDays(1);
        User user = UserFactory.rehydrate(10L, "Bob", "bob@example.com", created);

        assertThat(user.id()).isEqualTo(new UserId(10L));
        assertThat(user.name()).isEqualTo(new UserName("Bob"));
        assertThat(user.email()).isEqualTo(new Email("bob@example.com"));
        assertThat(user.createdDate()).isEqualTo(created);
    }
}
