package com.pragma.powerup.infrastructure.exceptionhandler;

public enum ExceptionResponse {
    INVALID_REQUEST("Invalid request data"),
    PERSON_NOT_FOUND("Person not found"),
    DUPLICATE_IDENTIFICATION("Identification number already exists"),
    UNEXPECTED_ERROR("Unexpected server error");

    private final String message;

    ExceptionResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
