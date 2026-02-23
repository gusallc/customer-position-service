package com.gustavo.chiclla.customerposition.repository;

import com.gustavo.chiclla.customerposition.model.entity.DebtorPositionPerson;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface DebtorPositionPersonRepository extends ReactiveCrudRepository<DebtorPositionPerson, Long> {
    Flux<DebtorPositionPerson> findByDebtorPositionId(String debtorPositionId);
}
