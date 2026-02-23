package com.gustavo.chiclla.customerposition.model.entity;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * Java 21: uses Lombok @Builder + record-like immutability intention.
 * R2DBC requires a mutable entity so we use @Builder with Lombok.
 */
@Builder
@Table("TBL_DEBTOR_POSITION")
public record DebtorPosition(
        @Id @Column("ID")                Long          id,
        @Column("DEBTOR_POSITION_ID")    String        debtorPositionId,
        @Column("CREATED_AT")            LocalDateTime createdAt
) {}
