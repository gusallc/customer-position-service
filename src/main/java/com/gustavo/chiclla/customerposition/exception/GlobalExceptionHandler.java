package com.gustavo.chiclla.customerposition.exception;

import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Global exception handler returning application/problem+json (RFC 7807).
 *
 * Java 21 features:
 *  · switch expression for HttpStatus → URI mapping
 *  · Pattern matching instanceof for exception type guards
 *  · var for local type inference
 *  · Record for immutable ProblemDetail DTO
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String   BASE_URI     = "https://api.internal.bank.com/problems";
    private static final MediaType PROBLEM_JSON = MediaType.parseMediaType("application/problem+json");

    // Java 21: record as inner DTO — immutable, concise, no boilerplate
    @Builder
    public record ProblemDetail(
            String            type,
            String            title,
            int               status,
            String            detail,
            String            correlationId,
            LocalDateTime     timestamp,
            List<String>      errors
    ) {}

    @ExceptionHandler(DebtorPositionNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(
            DebtorPositionNotFoundException ex, ServerWebExchange exchange) {

        log.warn("Not found: {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), null, exchange);
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ProblemDetail> handleValidation(
            WebExchangeBindException ex, ServerWebExchange exchange) {

        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .toList();

        log.warn("Validation error: {}", errors);
        return build(HttpStatus.BAD_REQUEST, "Request validation failed", errors, exchange);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneric(
            Exception ex, ServerWebExchange exchange) {

        log.error("Unexpected error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Unexpected error. Use correlationId to trace.", null, exchange);
    }

    // ── Private helpers ───────────────────────────────────────

    private ResponseEntity<ProblemDetail> build(
            HttpStatus status, String detail, List<String> errors, ServerWebExchange exchange) {

        // Java 21: switch expression — maps status to problem type URI
        var problemType = switch (status) {
            case NOT_FOUND            -> BASE_URI + "/not-found";
            case BAD_REQUEST          -> BASE_URI + "/bad-request";
            case UNPROCESSABLE_ENTITY -> BASE_URI + "/business-rule-violation";
            default                   -> BASE_URI + "/internal-error";
        };

        // Java 21: switch expression — maps status to human-readable title
        var title = switch (status) {
            case NOT_FOUND            -> "Not Found";
            case BAD_REQUEST          -> "Bad Request";
            case UNPROCESSABLE_ENTITY -> "Business Rule Violation";
            default                   -> "Internal Server Error";
        };

        var body = ProblemDetail.builder()
                .type(problemType)
                .title(title)
                .status(status.value())
                .detail(detail)
                .correlationId(exchange.getRequest().getHeaders().getFirst("X-Correlation-Id"))
                .timestamp(LocalDateTime.now())
                .errors(errors)
                .build();

        return ResponseEntity.status(status).contentType(PROBLEM_JSON).body(body);
    }
}
