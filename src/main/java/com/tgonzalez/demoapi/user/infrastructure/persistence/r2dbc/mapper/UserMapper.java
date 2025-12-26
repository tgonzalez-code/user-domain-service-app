package com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.mapper;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.entity.UserEntity;

public class UserMapper {
    public static User mapToDomain(final UserEntity e) {
        return User.reconstruct(new UserId(e.getId()),
                new UserName(e.getName()), new Email(e.getEmail()),
                e.getCreatedDate());
    }
    public static UserEntity mapToEntity(final User u) {
        return UserEntity.builder()
                         .id(u.id() != null ? u.id().value() : null)
                         .name(u.name().value())
                         .email(u.email().value())
                         .createdDate(u.createdDate())
                         .build();
    }
}
