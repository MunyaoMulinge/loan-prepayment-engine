package com.presta.loanengine.dto;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.domain.LoanSchedule;
import com.presta.loanengine.domain.LoanTransaction;

import java.util.List;
import java.util.stream.Collectors;

public final class LoanMapper {

    private LoanMapper() {
    }

    public static LoanResponseDTO toLoanResponse(Loan loan) {
        LoanResponseDTO dto = new LoanResponseDTO();
        dto.setId(loan.getId());
        dto.setPrincipalAmount(loan.getPrincipalAmount());
        dto.setAnnualInterestRate(loan.getAnnualInterestRate());
        dto.setTenorMonths(loan.getTenorMonths());
        dto.setMonthlyEmi(loan.getMonthlyEmi());
        dto.setStartDate(loan.getStartDate());
        dto.setStatus(loan.getStatus());
        dto.setCreatedAt(loan.getCreatedAt());

        if (loan.getSchedules() != null) {
            dto.setSchedules(loan.getSchedules().stream()
                    .map(LoanMapper::toScheduleResponse)
                    .collect(Collectors.toList()));
        }

        if (loan.getTransactions() != null) {
            dto.setTransactions(loan.getTransactions().stream()
                    .map(LoanMapper::toTransactionResponse)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    public static LoanScheduleResponseDTO toScheduleResponse(LoanSchedule schedule) {
        LoanScheduleResponseDTO dto = new LoanScheduleResponseDTO();
        dto.setId(schedule.getId());
        dto.setInstallmentNumber(schedule.getInstallmentNumber());
        dto.setDueDate(schedule.getDueDate());
        dto.setOpeningBalance(schedule.getOpeningBalance());
        dto.setEmiAmount(schedule.getEmiAmount());
        dto.setPrincipalComponent(schedule.getPrincipalComponent());
        dto.setInterestComponent(schedule.getInterestComponent());
        dto.setClosingBalance(schedule.getClosingBalance());
        dto.setStatus(schedule.getStatus());
        dto.setPartiallyPaidAmount(schedule.getPartiallyPaidAmount());
        return dto;
    }

    public static LoanTransactionResponseDTO toTransactionResponse(LoanTransaction transaction) {
        LoanTransactionResponseDTO dto = new LoanTransactionResponseDTO();
        dto.setId(transaction.getId());
        dto.setTransactionDate(transaction.getTransactionDate());
        dto.setTransactionType(transaction.getTransactionType());
        dto.setAmount(transaction.getAmount());
        dto.setPrepaymentStrategy(transaction.getPrepaymentStrategy());
        dto.setInstallmentNumber(transaction.getInstallmentNumber());
        dto.setNotes(transaction.getNotes());
        dto.setCreatedAt(transaction.getCreatedAt());
        return dto;
    }

    public static List<LoanScheduleResponseDTO> toScheduleResponseList(List<LoanSchedule> schedules) {
        return schedules.stream()
                .map(LoanMapper::toScheduleResponse)
                .collect(Collectors.toList());
    }

    public static List<LoanTransactionResponseDTO> toTransactionResponseList(List<LoanTransaction> transactions) {
        return transactions.stream()
                .map(LoanMapper::toTransactionResponse)
                .collect(Collectors.toList());
    }
}
