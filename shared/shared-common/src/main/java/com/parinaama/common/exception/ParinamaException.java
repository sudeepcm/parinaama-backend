package com.parinaama.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base exception class for all Parinaama application exceptions
 */
@Getter
public class ParinamaException extends RuntimeException {
    
    private final String errorCode;
    private final HttpStatus httpStatus;
    private final String userMessage;

    public ParinamaException(String errorCode, String message, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.userMessage = message;
    }

    public ParinamaException(String errorCode, String message, String userMessage, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.userMessage = userMessage;
    }

    public ParinamaException(String errorCode, String message, HttpStatus httpStatus, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.userMessage = message;
    }

    public ParinamaException(String errorCode, String message, String userMessage, HttpStatus httpStatus, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.userMessage = userMessage;
    }
}