package com.tgonzalez.demoapi.user.domain.model.entities;

import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import java.time.LocalDateTime;
import java.util.Objects;

public record User(UserId id, UserName name, Email email, LocalDateTime createdDate) {
    public User {
        Objects.requireNonNull(name, "name is required");
        Objects.requireNonNull(email, "email is required");
        Objects.requireNonNull(createdDate, "createdDate is required");
    }

    public static User create(final UserName name, final Email email) {
        return new User(new UserId(null), name, email, LocalDateTime.now());
    }

    public static User reconstruct(final UserId id, final UserName name, final Email email,
                                   final LocalDateTime createdDate) {
        return new User(id, name, email, createdDate);
    }

    public User rename(final UserName newName) {
        Objects.requireNonNull(newName, "newName is required");
        return new User(this.id, newName, this.email, this.createdDate);
    }

    public User changeEmail(final Email newEmail) {
        Objects.requireNonNull(newEmail, "newEmail is required");
        return new User(this.id, this.name, newEmail, this.createdDate);
    }
}
