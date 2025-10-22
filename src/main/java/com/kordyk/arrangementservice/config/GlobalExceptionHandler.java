package com.kordyk.arrangementservice.config;

import com.kordyk.arrangementservice.common.exception.ExternalResourceException;
import com.kordyk.arrangementservice.common.exception.NotFoundException;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {
    public record ErrorResponse(String message,
                                Set<String> details) {
    }

    public record ErrorCustomResponse(String message,
                                      Set<String> details,
                                      UUID resourceId) {
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(
            final BadRequestException ex) {

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                Set.of(ex.getMessage())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(
            final MethodArgumentNotValidException ex) {

        Set<String> errorMessages = new HashSet<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(fieldError ->
                        errorMessages.add(fieldError.getDefaultMessage())
                );

        ErrorResponse errorMsg = new ErrorResponse(
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                errorMessages);

        return new ResponseEntity<>(errorMsg, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorCustomResponse> handleNotFound(
            final NotFoundException ex) {
        ErrorCustomResponse errorResponse = new ErrorCustomResponse(
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                Set.of(ex.getMessage()),
                ex.getResourceId()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(
            final IllegalStateException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNPROCESSABLE_ENTITY.getReasonPhrase(),
                Set.of(ex.getMessage())
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(errorResponse);
    }

    @ExceptionHandler(ExternalResourceException.class)
    public ResponseEntity<ErrorCustomResponse> handleExternalResourceException(
            final ExternalResourceException ex) {
        ErrorCustomResponse errorResponse = new ErrorCustomResponse(
                HttpStatus.FAILED_DEPENDENCY.getReasonPhrase(),
                Set.of(ex.getMessage()),
                ex.getResourceId()
        );
        return ResponseEntity.status(HttpStatus.FAILED_DEPENDENCY)
                .body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInternalServerError(
            final Exception ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                Set.of(ex.getMessage())
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse);
    }

}
