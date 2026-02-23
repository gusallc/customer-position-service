package com.gustavo.chiclla.customerposition.repository;

import com.gustavo.chiclla.customerposition.model.entity.DebtorPositionProduct;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface DebtorPositionProductRepository extends ReactiveCrudRepository<DebtorPositionProduct, Long> {
    Flux<DebtorPositionProduct> findByDebtorPositionId(String debtorPositionId);
}
