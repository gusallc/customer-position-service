package com.gustavo.chiclla.customerposition.service;

import com.gustavo.chiclla.customerposition.api.model.DebtorPositionCreatedResponse;
import com.gustavo.chiclla.customerposition.api.model.DebtorPositionRequest;
import com.gustavo.chiclla.customerposition.api.model.PersonPositionResponse;
import com.gustavo.chiclla.customerposition.exception.DebtorPositionNotFoundException;
import com.gustavo.chiclla.customerposition.mapper.CustomerPositionMapper;
import com.gustavo.chiclla.customerposition.model.entity.DebtorPosition;
import com.gustavo.chiclla.customerposition.model.entity.DebtorPositionPerson;
import com.gustavo.chiclla.customerposition.model.entity.DebtorPositionProduct;
import com.gustavo.chiclla.customerposition.repository.CustomerPositionRepository;
import com.gustavo.chiclla.customerposition.repository.DebtorPositionPersonRepository;
import com.gustavo.chiclla.customerposition.repository.DebtorPositionProductRepository;
import com.gustavo.chiclla.customerposition.repository.DebtorPositionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Orchestrates debtor position registration and retrieval.
 * <p>
 * Java 21 features:
 * · var for local type inference in pipelines
 * · switch expression for mapping
 * · Functional reactive pipeline (no intermediate mutable state)
 * · Pattern matching instanceof (in exception guard)
 * · Records used via entity records (DebtorPosition, DebtorPositionPerson, DebtorPositionProduct)
 * · String.formatted() instead of String.format()
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DebtorPositionService {

    private final DebtorPositionRepository debtorPositionRepository;
    private final DebtorPositionProductRepository productRepository;
    private final DebtorPositionPersonRepository personRepository;
    private final CustomerPositionRepository customerPositionRepository;
    private final CustomerPositionMapper mapper;
    private final TiuxGeneratorService tiuxGenerator;
    private final DatabaseClient databaseClient;

    // ── POST: register ────────────────────────────────────────

    /**
     * Functional pipeline:
     * nextDebtorPositionId() → save header → save products + persons (parallel) → return response.
     */
    @Transactional
    public Mono<DebtorPositionCreatedResponse> register(DebtorPositionRequest request, String correlationId) {
        log.info("[{}] Registering debtor position – products={} persons={}",
                correlationId,
                extractProductCodes(request),
                extractPersonIds(request));

        return nextDebtorPositionId()
                .flatMap(dpId ->
                        persistHeader(dpId)
                                .then(Mono.zip(
                                        persistProducts(dpId, request),
                                        persistPersons(dpId, request)))
                                .thenReturn(toCreatedResponse(dpId, request)));
    }

    // ── GET: retrieve ─────────────────────────────────────────

    /**
     * Functional pipeline:
     * validate exists → load persons → for each: load credit position → map → inject TIUX.
     * <p>
     * Uses flatMap for non-blocking DB calls per person.
     */
    public Flux<PersonPositionResponse> getByDebtorPositionId(String debtorPositionId, String correlationId) {
        log.info("[{}] Fetching debtor position {}", correlationId, debtorPositionId);

        return debtorPositionRepository.findByDebtorPositionId(debtorPositionId)
                .switchIfEmpty(Mono.error(new DebtorPositionNotFoundException(debtorPositionId)))
                .flatMapMany(value ->
                        personRepository.findByDebtorPositionId(debtorPositionId))
                .flatMap(person -> resolvePersonPosition(person, correlationId));
    }

    // ── Private pipeline steps ────────────────────────────────

    private Mono<PersonPositionResponse> resolvePersonPosition(
            DebtorPositionPerson person, String correlationId) {

        return customerPositionRepository.findByPersonId(person.personId())
                .switchIfEmpty(Mono.error(
                        new DebtorPositionNotFoundException(
                                "No credit position for personId: %s".formatted(person.personId()))))
                .map(entity -> {
                    var response = mapper.toResponse(entity);
                    // TIUX injected post-mapping – not stored in DB
                    response.setTiuxDetail(tiuxGenerator.generate(entity.getPersonId(), entity.getDaysPastDue()));
                    log.debug("[{}] Resolved {} TIUX entries for personId={}",
                            correlationId, response.getTiuxDetail().size(), person.personId());
                    return response;
                });
    }

    private Mono<String> nextDebtorPositionId() {
        return databaseClient
                .sql("SELECT NEXT VALUE FOR SEQ_DEBTOR_POSITION")
                .map((row, metadata) -> row.get(0, Long.class))
                .one()
                .map(seq -> "DP-%05d".formatted(seq));
    }

    private Mono<Void> persistHeader(String dpId) {
        var entity = new DebtorPosition(null, dpId, LocalDateTime.now());
        return debtorPositionRepository.save(entity).then();
    }

    private Mono<Void> persistProducts(String dpId, DebtorPositionRequest request) {
        var products = extractProductCodes(request).stream()
                .map(code -> new DebtorPositionProduct(null, dpId, code))
                .toList();
        return productRepository.saveAll(products).then();
    }

    private Mono<Void> persistPersons(String dpId, DebtorPositionRequest request) {
        var persons = extractPersonIds(request).stream()
                .map(id -> new DebtorPositionPerson(null, dpId, id))
                .toList();
        return personRepository.saveAll(persons).then();
    }

    // ── Java 21: extracted helpers using functional streams ───

    private List<String> extractProductCodes(DebtorPositionRequest request) {
        return request.getProduct().stream()
                .map(item -> item.getValue().getValue())
                .toList();
    }

    private List<String> extractPersonIds(DebtorPositionRequest request) {
        return request.getAdditionalInformation().stream()
                .map(info -> info.getPersonId())
                .toList();
    }

    private DebtorPositionCreatedResponse toCreatedResponse(String dpId, DebtorPositionRequest request) {
        return DebtorPositionCreatedResponse.builder()
                .debtorPositionId(dpId)
                .product(extractProductCodes(request))
                .build();
    }
}
