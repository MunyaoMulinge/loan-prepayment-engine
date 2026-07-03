package com.presta.loanengine.dto;

import com.presta.loanengine.service.strategy.PrepaymentStrategyType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PrepaymentRequestDTO {

    @NotNull(message = "Installment number is required")
    @Min(value = 1, message = "Installment number must be at least 1")
    private Integer installmentNumber;

    @NotNull(message = "Prepayment amount is required")
    @DecimalMin(value = "0.01", message = "Prepayment amount must be greater than zero")
    private BigDecimal prepaymentAmount;

    @NotNull(message = "Prepayment strategy is required")
    private PrepaymentStrategyType strategy;

    public Integer getInstallmentNumber() {
        return installmentNumber;
    }

    public void setInstallmentNumber(Integer installmentNumber) {
        this.installmentNumber = installmentNumber;
    }

    public BigDecimal getPrepaymentAmount() {
        return prepaymentAmount;
    }

    public void setPrepaymentAmount(BigDecimal prepaymentAmount) {
        this.prepaymentAmount = prepaymentAmount;
    }

    public PrepaymentStrategyType getStrategy() {
        return strategy;
    }

    public void setStrategy(PrepaymentStrategyType strategy) {
        this.strategy = strategy;
    }
}
