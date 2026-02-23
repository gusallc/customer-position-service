package com.gustavo.chiclla.customerposition.model.entity;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Builder
@Table("TBL_DEBTOR_POSITION_PERSON")
public record DebtorPositionPerson(
        @Id @Column("ID")                Long   id,
        @Column("DEBTOR_POSITION_ID")    String debtorPositionId,
        @Column("PERSON_ID")             String personId
) {}
