package com.presta.loanengine.dto;

import com.presta.loanengine.domain.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LoanResponseDTO {

    private Long id;
    private BigDecimal principalAmount;
    private BigDecimal annualInterestRate;
    private Integer tenorMonths;
    private BigDecimal monthlyEmi;
    private LocalDate startDate;
    private LoanStatus status;
    private LocalDateTime createdAt;
    private List<LoanScheduleResponseDTO> schedules = new ArrayList<>();
    private List<LoanTransactionResponseDTO> transactions = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPrincipalAmount() {
        return principalAmount;
    }

    public void setPrincipalAmount(BigDecimal principalAmount) {
        this.principalAmount = principalAmount;
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public void setAnnualInterestRate(BigDecimal annualInterestRate) {
        this.annualInterestRate = annualInterestRate;
    }

    public Integer getTenorMonths() {
        return tenorMonths;
    }

    public void setTenorMonths(Integer tenorMonths) {
        this.tenorMonths = tenorMonths;
    }

    public BigDecimal getMonthlyEmi() {
        return monthlyEmi;
    }

    public void setMonthlyEmi(BigDecimal monthlyEmi) {
        this.monthlyEmi = monthlyEmi;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<LoanScheduleResponseDTO> getSchedules() {
        return schedules;
    }

    public void setSchedules(List<LoanScheduleResponseDTO> schedules) {
        this.schedules = schedules;
    }

    public List<LoanTransactionResponseDTO> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<LoanTransactionResponseDTO> transactions) {
        this.transactions = transactions;
    }
}
