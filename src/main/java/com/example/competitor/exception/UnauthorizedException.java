package com.example.competitor.exception;

public class UnauthorizedException extends ApiException {

    public UnauthorizedException(String message) {
        super(message, 401);
    }
}
