package com.swift.certificateserver.exception;

import com.swift.certificateserver.model.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;


@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(
            Exception ex,
            HttpServletRequest request) {

        logger.error("Unhandled exception for request: {}", request.getRequestURI(), ex);

        ApiResponse<Void> response = new ApiResponse<>();
        response.setStatus("error");
        response.setMessage("Internal server error");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler({AccessDeniedException.class, AccessDeniedException.class})
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(
            Exception ex,
            HttpServletRequest request) {

        logger.warn("Access denied for request: {}", request.getRequestURI());

        ApiResponse<Void> response = new ApiResponse<>();
        response.setStatus("error");
        response.setMessage("Access denied");

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentialsException(
            BadCredentialsException ex,
            HttpServletRequest request) {

        logger.warn("Authentication failed for request: {}", request.getRequestURI());

        ApiResponse<Void> response = new ApiResponse<>();
        response.setStatus("error");
        response.setMessage("Authentication failed");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(
            MethodArgumentNotValidException ex) {

        StringBuilder errorMessage = new StringBuilder("Validation failed: ");
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errorMessage.append(error.getField())
                        .append(" ")
                        .append(error.getDefaultMessage())
                        .append("; ")
        );

        ApiResponse<Void> response = new ApiResponse<>();
        response.setStatus("error");
        response.setMessage(errorMessage.toString());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFoundException(
            NoHandlerFoundException ex) {

        ApiResponse<Void> response = new ApiResponse<>();
        response.setStatus("error");
        response.setMessage("Endpoint not found: " + ex.getRequestURL());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(CertificateValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleCertificateValidationException(
            CertificateValidationException ex) {

        logger.error("Certificate validation failed", ex);

        ApiResponse<Void> response = new ApiResponse<>();
        response.setStatus("error");
        response.setMessage("Certificate validation failed: " + ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    public static class CertificateValidationException extends RuntimeException {
        public CertificateValidationException(String message) {
            super(message);
        }
    }
}