package com.pragma.powerup.infrastructure.exceptionhandler;

import com.pragma.powerup.domain.exception.DuplicateIdentificationException;
import com.pragma.powerup.domain.exception.PersonNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;

@RestControllerAdvice
public class ControllerAdvisor extends ResponseEntityExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ControllerAdvisor.class);

    @ExceptionHandler(PersonNotFoundException.class)
    public ResponseEntity<Map<String, String>> handlePersonNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(messageBody(ExceptionResponse.PERSON_NOT_FOUND));
    }

    @ExceptionHandler(DuplicateIdentificationException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateIdentification() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(messageBody(ExceptionResponse.DUPLICATE_IDENTIFICATION));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpectedException(Exception exception, WebRequest request) {
        return handleExceptionInternal(
                exception, null, HttpHeaders.EMPTY, HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.isSameCodeAs(HttpStatus.BAD_REQUEST)) {
            return super.handleExceptionInternal(
                    exception, messageBody(ExceptionResponse.INVALID_REQUEST), headers, status, request);
        }
        if (status.isSameCodeAs(HttpStatus.INTERNAL_SERVER_ERROR)) {
            LOGGER.error("Unexpected request failure ({})", exception.getClass().getName());
            return super.handleExceptionInternal(
                    exception, messageBody(ExceptionResponse.UNEXPECTED_ERROR), headers, status, request);
        }
        return super.handleExceptionInternal(exception, body, headers, status, request);
    }

    private static Map<String, String> messageBody(ExceptionResponse response) {
        return Map.of("message", response.getMessage());
    }
}
