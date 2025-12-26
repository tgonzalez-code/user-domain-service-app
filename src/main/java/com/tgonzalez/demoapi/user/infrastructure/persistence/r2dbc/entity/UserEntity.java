package com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.entity;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Builder
@Table("users")
public class UserEntity {
    @Id
    private Long id;
    @Column("name")
    private String name;
    @Column("email")
    private String email;
    @Column("created_date")
    private LocalDateTime createdDate;

    protected UserEntity() {
    }

    public UserEntity(final Long id, final String name, final String email, final LocalDateTime createdDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.createdDate = createdDate;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(final LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }
}
