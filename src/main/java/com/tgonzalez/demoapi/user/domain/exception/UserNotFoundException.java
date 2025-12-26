package com.tgonzalez.demoapi.user.domain.exception;

public class UserNotFoundException extends RuntimeException{
    public UserNotFoundException(final Long id){
        super("User " + id + " Not found");
    }
}
