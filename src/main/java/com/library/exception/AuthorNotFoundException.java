package com.library.exception;

public class AuthorNotFoundException extends RuntimeException {
    String message;

    public AuthorNotFoundException(String message){
        super(message);
    }
}
