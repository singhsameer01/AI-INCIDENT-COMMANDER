package com.incidentcommander.telemetry.presentation.exception;

import com.incidentcommander.common.dto.ErrorResponseDto;
import com.incidentcommander.telemetry.infrastructure.messaging.kafka.producer.TelemetryKafkaProducer.KafkaPublishException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Global exception handler for the Telemetry Ingestion Service.
 *
 * <p>All error responses use the RFC 7807 Problem Details for HTTP APIs format,
 * represented by {@link ErrorResponseDto} from the common module.
 *
 * <table border="1">
 *   <tr><th>Exception</th><th>HTTP Status</th></tr>
 *   <tr><td>{@link WebExchangeBindException}</td><td>400 Bad Request</td></tr>
 *   <tr><td>{@link KafkaPublishException}</td><td>503 Service Unavailable</td></tr>
 *   <tr><td>Any other {@link Exception}</td><td>500 Internal Server Error</td></tr>
 * </table>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String TYPE_VALIDATION    = "https://incidentcommander.com/errors/validation-error";
    private static final String TYPE_UNAVAILABLE   = "https://incidentcommander.com/errors/service-unavailable";
    private static final String TYPE_INTERNAL      = "https://incidentcommander.com/errors/internal-error";

    // -----------------------------------------------------------------------
    // Validation errors (400)
    // -----------------------------------------------------------------------

    /**
     * Handles bean-validation failures produced by {@code @Valid} on request bodies
     * in WebFlux controllers. Field-level constraint messages are collected and
     * concatenated into the {@code detail} field.
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationException(
            WebExchangeBindException ex,
            ServerWebExchange exchange) {

        String detail = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> {
                    if (error instanceof FieldError fe) {
                        return fe.getField() + ": " + fe.getDefaultMessage();
                    }
                    return error.getDefaultMessage();
                })
                .collect(Collectors.joining("; "));

        log.warn("Validation failure on {}: {}", exchange.getRequest().getPath(), detail);

        ErrorResponseDto body = new ErrorResponseDto(
                TYPE_VALIDATION,
                "Validation Failed",
                HttpStatus.BAD_REQUEST.value(),
                detail,
                exchange.getRequest().getPath().value(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // -----------------------------------------------------------------------
    // Kafka publish errors (503)
    // -----------------------------------------------------------------------

    /**
     * Handles failures when the Kafka broker is unreachable or rejects the message.
     * Returns 503 so that upstream gateways and clients know to retry later.
     */
    @ExceptionHandler(KafkaPublishException.class)
    public ResponseEntity<ErrorResponseDto> handleKafkaPublishException(
            KafkaPublishException ex,
            ServerWebExchange exchange) {

        log.error("Kafka publish failure on {}: {}", exchange.getRequest().getPath(), ex.getMessage(), ex);

        ErrorResponseDto body = new ErrorResponseDto(
                TYPE_UNAVAILABLE,
                "Message Broker Unavailable",
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "Telemetry could not be forwarded to the message broker. Please retry.",
                exchange.getRequest().getPath().value(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    // -----------------------------------------------------------------------
    // Catch-all (500)
    // -----------------------------------------------------------------------

    /**
     * Catch-all handler for any unexpected exception. The root cause is logged
     * but not exposed to the caller to avoid leaking internal details.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(
            Exception ex,
            ServerWebExchange exchange) {

        log.error("Unexpected error on {}: {}", exchange.getRequest().getPath(), ex.getMessage(), ex);

        ErrorResponseDto body = new ErrorResponseDto(
                TYPE_INTERNAL,
                "Internal Server Error",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred. Please contact support if the problem persists.",
                exchange.getRequest().getPath().value(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
