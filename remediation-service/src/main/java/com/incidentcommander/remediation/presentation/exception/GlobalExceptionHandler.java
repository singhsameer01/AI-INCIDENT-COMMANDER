package com.incidentcommander.remediation.presentation.exception;

import com.incidentcommander.common.dto.ErrorResponseDto;
import com.incidentcommander.common.exception.ApprovalException;
import com.incidentcommander.common.exception.RemediationException;
import com.incidentcommander.common.exception.SecurityViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String PROBLEM_BASE_URI = "https://api.incidentcommander.com/problems/";

    @ExceptionHandler(RemediationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleRemediationException(
            RemediationException ex, ServerWebExchange exchange) {
        log.warn("Remediation error: {}", ex.getMessage());
        return new ErrorResponseDto(
                PROBLEM_BASE_URI + "remediation-error",
                "Remediation Error",
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                exchange.getRequest().getPath().toString(),
                Instant.now());
    }

    @ExceptionHandler(ApprovalException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponseDto handleApprovalException(
            ApprovalException ex, ServerWebExchange exchange) {
        log.warn("Approval error: {}", ex.getMessage());
        return new ErrorResponseDto(
                PROBLEM_BASE_URI + "approval-error",
                "Approval Error",
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                exchange.getRequest().getPath().toString(),
                Instant.now());
    }

    @ExceptionHandler(SecurityViolationException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponseDto handleSecurityViolationException(
            SecurityViolationException ex, ServerWebExchange exchange) {
        log.warn("Security violation: {}", ex.getMessage());
        return new ErrorResponseDto(
                PROBLEM_BASE_URI + "security-violation",
                "Security Violation",
                HttpStatus.FORBIDDEN.value(),
                ex.getMessage(),
                exchange.getRequest().getPath().toString(),
                Instant.now());
    }

    @ExceptionHandler(WebExchangeBindException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ErrorResponseDto handleValidationException(
            WebExchangeBindException ex, ServerWebExchange exchange) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse(ex.getMessage());
        return new ErrorResponseDto(
                PROBLEM_BASE_URI + "validation-error",
                "Validation Error",
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                detail,
                exchange.getRequest().getPath().toString(),
                Instant.now());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponseDto handleGenericException(
            Exception ex, ServerWebExchange exchange) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return new ErrorResponseDto(
                PROBLEM_BASE_URI + "internal-error",
                "Internal Server Error",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred",
                exchange.getRequest().getPath().toString(),
                Instant.now());
    }
}
