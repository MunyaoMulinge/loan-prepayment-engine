package com.presta.loanengine.service.strategy;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.domain.LoanSchedule;
import com.presta.loanengine.domain.ScheduleStatus;
import com.presta.loanengine.dto.LoanRequestDTO;
import com.presta.loanengine.dto.PrepaymentRequestDTO;
import com.presta.loanengine.service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ReduceTenorStrategyTest {

    @Autowired
    private LoanService loanService;

    @Test
    void shouldReduceTenorAndKeepEmi() {
        Loan loan = createBaseLoan();
        BigDecimal originalEmi = loan.getMonthlyEmi();

        PrepaymentRequestDTO request = new PrepaymentRequestDTO();
        request.setInstallmentNumber(24);
        request.setPrepaymentAmount(new BigDecimal("200000"));
        request.setStrategy(PrepaymentStrategyType.REDUCE_TENOR);

        List<LoanSchedule> updated = loanService.processPrepayment(loan.getId(), request);

        List<LoanSchedule> future = updated.stream()
                .filter(s -> s.getInstallmentNumber() >= 24)
                .toList();

        long activeInstallments = future.stream()
                .filter(s -> s.getStatus() == ScheduleStatus.ADJUSTED)
                .count();
        long skippedInstallments = future.stream()
                .filter(s -> s.getStatus() == ScheduleStatus.SKIPPED)
                .count();

        assertTrue(activeInstallments >= 20 && activeInstallments <= 30,
                "Expected approximately 22-25 active installments, was " + activeInstallments);
        assertTrue(skippedInstallments > 0, "Expected some skipped installments");

        future.stream()
                .filter(s -> s.getStatus() == ScheduleStatus.ADJUSTED)
                .limit(activeInstallments - 1)
                .forEach(s -> assertEquals(0, originalEmi.compareTo(s.getEmiAmount())));

        future.stream()
                .filter(s -> s.getStatus() == ScheduleStatus.SKIPPED)
                .forEach(s -> assertEquals(BigDecimal.ZERO.setScale(2), s.getEmiAmount()));
    }

    private Loan createBaseLoan() {
        LoanRequestDTO request = new LoanRequestDTO();
        request.setPrincipalAmount(new BigDecimal("1000000"));
        request.setAnnualInterestRate(new BigDecimal("12"));
        request.setTenorMonths(60);
        request.setStartDate(LocalDate.of(2024, 1, 1));
        return loanService.createLoan(request);
    }
}
