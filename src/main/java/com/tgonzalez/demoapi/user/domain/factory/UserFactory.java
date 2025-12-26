package com.tgonzalez.demoapi.user.domain.factory;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import java.time.LocalDateTime;

public final class UserFactory {
    private UserFactory() {
    }

    public static User newUser(final String name, final String email) {
        return User.create(new UserName(name), new Email(email));
    }

    public static User rehydrate(final Long id, final String name, final String email,
                                 final LocalDateTime createdDate) {
        return User.reconstruct(new UserId(id), new UserName(name), new Email(email), createdDate);
    }
}
