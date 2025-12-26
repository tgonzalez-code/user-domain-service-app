package com.tgonzalez.demoapi.user.domain.valueobjects;
public record UserId(Long value){
    public UserId {
        if (value != null && value <= 0) {
            throw new IllegalArgumentException("User id must be positive");
        }
    }

    public boolean isPresent() {
        return value != null;
    }
}
