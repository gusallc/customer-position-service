package com.gustavo.chiclla.customerposition.repository;

import com.gustavo.chiclla.customerposition.model.entity.CustomerPosition;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface CustomerPositionRepository extends ReactiveCrudRepository<CustomerPosition, Long> {
    Mono<CustomerPosition> findByPersonId(String personId);
}
