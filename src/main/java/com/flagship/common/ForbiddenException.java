package com.flagship.common;

/** The caller is signed in and a member, but their role isn't high enough. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}