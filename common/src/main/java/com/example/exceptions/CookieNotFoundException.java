package com.example.exceptions;

public class CookieNotFoundException extends RuntimeException{
    public CookieNotFoundException(String message) {
        super(message);
    }
}
