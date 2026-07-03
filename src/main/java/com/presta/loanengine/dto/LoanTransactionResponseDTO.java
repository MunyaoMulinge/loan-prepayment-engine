package com.presta.loanengine.dto;

import com.presta.loanengine.domain.TransactionType;
import com.presta.loanengine.service.strategy.PrepaymentStrategyType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LoanTransactionResponseDTO {

    private Long id;
    private LocalDate transactionDate;
    private TransactionType transactionType;
    private BigDecimal amount;
    private PrepaymentStrategyType prepaymentStrategy;
    private Integer installmentNumber;
    private String notes;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PrepaymentStrategyType getPrepaymentStrategy() {
        return prepaymentStrategy;
    }

    public void setPrepaymentStrategy(PrepaymentStrategyType prepaymentStrategy) {
        this.prepaymentStrategy = prepaymentStrategy;
    }

    public Integer getInstallmentNumber() {
        return installmentNumber;
    }

    public void setInstallmentNumber(Integer installmentNumber) {
        this.installmentNumber = installmentNumber;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
