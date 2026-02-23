package com.gustavo.chiclla.customerposition.repository;

import com.gustavo.chiclla.customerposition.model.entity.DebtorPosition;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface DebtorPositionRepository extends ReactiveCrudRepository<DebtorPosition, Long> {
    Mono<DebtorPosition> findByDebtorPositionId(String debtorPositionId);
}
