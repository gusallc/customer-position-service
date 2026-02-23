package com.gustavo.chiclla.customerposition.controller;

import com.gustavo.chiclla.customerposition.api.DebtorPositionsApi;
import com.gustavo.chiclla.customerposition.api.model.DebtorPositionCreatedResponse;
import com.gustavo.chiclla.customerposition.api.model.DebtorPositionRequest;
import com.gustavo.chiclla.customerposition.api.model.PersonPositionResponse;
import com.gustavo.chiclla.customerposition.service.DebtorPositionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.UUID;

/**
 * Implements the OpenAPI-generated interface DebtorPositionsApi.
 * All routing, validation and Swagger annotations live in the generated interface.
 *
 * Java 21: uses var, switch expression for correlationId resolution.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class DebtorPositionController implements DebtorPositionsApi {

    private final DebtorPositionService service;

    public Mono<ResponseEntity<DebtorPositionCreatedResponse>> registerDebtorPosition(
            DebtorPositionRequest request,
            String correlationId,
            ServerWebExchange exchange) {

        var corrId = resolveCorrelationId(correlationId);

        return service.register(request, corrId)
                .map(response -> ResponseEntity
                        .created(URI.create("/api/v1/debtor-positions/" + response.getDebtorPositionId()))
                        .header("X-Correlation-Id", corrId)
                        .body(response));
    }

    public Mono<ResponseEntity<Flux<PersonPositionResponse>>> getDebtorPositionById(
            String debtorPositionId,
            String correlationId,
            ServerWebExchange exchange) {

        var corrId = resolveCorrelationId(correlationId);

        return Mono.just(
                ResponseEntity.ok()
                        .header("X-Correlation-Id", corrId)
                        .body(service.getByDebtorPositionId(debtorPositionId, corrId)));
    }

    private String resolveCorrelationId(String correlationId) {
        return switch (correlationId) {
            case null -> UUID.randomUUID().toString();
            default   -> correlationId;
        };
    }

    @Override
    public Mono<ResponseEntity<Flux<PersonPositionResponse>>> getDebtorPositionById(String debtorPositionId, UUID xCorrelationId, ServerWebExchange exchange) {
        return null;
    }

    @Override
    public Mono<ResponseEntity<DebtorPositionCreatedResponse>> registerDebtorPosition(Mono<DebtorPositionRequest> debtorPositionRequest, UUID xCorrelationId, ServerWebExchange exchange) {
        return null;
    }
}
