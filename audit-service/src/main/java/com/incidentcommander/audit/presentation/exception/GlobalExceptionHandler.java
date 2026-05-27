package com.incidentcommander.audit.presentation.exception;

import com.incidentcommander.common.dto.ErrorResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;

/**
 * Global exception handler producing RFC 7807 Problem Details responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String PROBLEM_BASE_URI = "https://api.incidentcommander.com/problems";

    // -----------------------------------------------------------------------
    // Validation errors (400)
    // -----------------------------------------------------------------------

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationException(
            WebExchangeBindException ex, ServerWebExchange exchange) {

        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse(ex.getMessage());

        ErrorResponseDto body = new ErrorResponseDto(
                PROBLEM_BASE_URI + "/validation-error",
                "Validation Failed",
                HttpStatus.BAD_REQUEST.value(),
                detail,
                exchange.getRequest().getPath().value(),
                Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // -----------------------------------------------------------------------
    // Illegal argument (400)
    // -----------------------------------------------------------------------

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalArgument(
            IllegalArgumentException ex, ServerWebExchange exchange) {

        log.warn("Bad request on {}: {}", exchange.getRequest().getPath(), ex.getMessage());

        ErrorResponseDto body = new ErrorResponseDto(
                PROBLEM_BASE_URI + "/bad-request",
                "Bad Request",
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                exchange.getRequest().getPath().value(),
                Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // -----------------------------------------------------------------------
    // Catch-all (500)
    // -----------------------------------------------------------------------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(
            Exception ex, ServerWebExchange exchange) {

        log.error("Unhandled exception on {}", exchange.getRequest().getPath(), ex);

        ErrorResponseDto body = new ErrorResponseDto(
                PROBLEM_BASE_URI + "/internal-error",
                "Internal Server Error",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred. Please try again later.",
                exchange.getRequest().getPath().value(),
                Instant.now());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
