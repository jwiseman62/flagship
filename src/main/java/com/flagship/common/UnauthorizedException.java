package com.flagship.common;

/** Bad credentials, e.g. a wrong email or password at login. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}