package com.gustavo.chiclla.customerposition.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Mutable entity required by Spring Data R2DBC for save operations.
 * Records cannot be used here because R2DBC needs setters for hydration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("TBL_CUSTOMER_POSITION")
public class CustomerPosition {

    @Id @Column("ID")                        private Long          id;
    @Column("PERSON_ID")                     private String        personId;
    @Column("RELATION_TYPE")                 private String        relationType;

    // PDE
    @Column("TOTAL_DEBT")                    private BigDecimal    totalDebt;
    @Column("DELINQUENT_DEBT")               private BigDecimal    delinquentDebt;
    @Column("DAYS_PAST_DUE")                 private Integer       daysPastDue;
    @Column("CREDIT_CARD_UTILIZATION")       private BigDecimal    creditCardUtilization;
    @Column("AVAILABLE_CREDIT")              private BigDecimal    availableCredit;
    @Column("CURRENCY_EXPOSURE")             private String        currencyExposure;

    // SGR
    @Column("GUARANTEE_COVERAGE_RATIO")      private BigDecimal    guaranteeCoverageRatio;
    @Column("COLLATERAL_VALUE")              private BigDecimal    collateralValue;

    // MORA
    @Column("WRITE_OFF_INDICATOR")           private Boolean       writeOffIndicator;
    @Column("RESTRUCTURING_FLAG")            private Boolean       restructuringFlag;
    @Column("REFINANCING_FLAG")              private Boolean       refinancingFlag;
    @Column("RISK_CLASSIFICATION")           private String        riskClassification;

    @Column("CREATED_AT")                    private LocalDateTime createdAt;
    @Column("UPDATED_AT")                    private LocalDateTime updatedAt;
}
