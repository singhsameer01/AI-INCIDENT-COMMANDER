package com.incidentcommander.ai.presentation.exception;

import com.incidentcommander.common.dto.ErrorResponseDto;
import com.incidentcommander.common.exception.AIAnalysisException;
import com.incidentcommander.common.exception.SecurityViolationException;
import com.incidentcommander.common.exception.ToolExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;

/**
 * Global exception handler following RFC 7807 Problem Details format.
 * Maps domain exceptions to appropriate HTTP responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles AI analysis failures — typically caused by model errors or
     * context assembly issues. Returns HTTP 422 Unprocessable Entity.
     */
    @ExceptionHandler(AIAnalysisException.class)
    public ResponseEntity<ErrorResponseDto> handleAIAnalysisException(
            AIAnalysisException ex, ServerWebExchange exchange) {

        log.error("AI analysis failed: {}", ex.getMessage(), ex);

        ErrorResponseDto error = new ErrorResponseDto(
                "https://problems.incidentcommander.com/ai-analysis-error",
                "AI Analysis Failed",
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                ex.getMessage(),
                exchange.getRequest().getPath().value(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    /**
     * Handles security violations such as prompt injection attempts or
     * unauthorised tool access. Returns HTTP 403 Forbidden.
     */
    @ExceptionHandler(SecurityViolationException.class)
    public ResponseEntity<ErrorResponseDto> handleSecurityViolationException(
            SecurityViolationException ex, ServerWebExchange exchange) {

        log.warn("Security violation detected: {}", ex.getMessage());

        ErrorResponseDto error = new ErrorResponseDto(
                "https://problems.incidentcommander.com/security-violation",
                "Security Violation",
                HttpStatus.FORBIDDEN.value(),
                ex.getMessage(),
                exchange.getRequest().getPath().value(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    /**
     * Handles tool execution failures (e.g. timeout calling Loki, Prometheus, Jaeger).
     * Returns HTTP 502 Bad Gateway since these are upstream failures.
     */
    @ExceptionHandler(ToolExecutionException.class)
    public ResponseEntity<ErrorResponseDto> handleToolExecutionException(
            ToolExecutionException ex, ServerWebExchange exchange) {

        log.error("Tool execution failed: {}", ex.getMessage(), ex);

        ErrorResponseDto error = new ErrorResponseDto(
                "https://problems.incidentcommander.com/tool-execution-error",
                "Tool Execution Failed",
                HttpStatus.BAD_GATEWAY.value(),
                ex.getMessage(),
                exchange.getRequest().getPath().value(),
                Instant.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(error);
    }
}
