package com.tgonzalez.demoapi.user.infrastructure.messaging.kafka.event.dto;

public record UserCreatedEventMessage (Long id, String name, String email){
    public UserCreatedEventMessage {}
}


