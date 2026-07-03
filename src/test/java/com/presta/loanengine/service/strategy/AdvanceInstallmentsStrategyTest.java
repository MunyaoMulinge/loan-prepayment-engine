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
class AdvanceInstallmentsStrategyTest {

    @Autowired
    private LoanService loanService;

    @Test
    void shouldAdvanceInstallmentsWithoutRecalculation() {
        Loan loan = createBaseLoan();
        BigDecimal originalEmi = loan.getMonthlyEmi();

        PrepaymentRequestDTO request = new PrepaymentRequestDTO();
        request.setInstallmentNumber(24);
        request.setPrepaymentAmount(new BigDecimal("200000"));
        request.setStrategy(PrepaymentStrategyType.ADVANCE_INSTALLMENTS);

        List<LoanSchedule> updated = loanService.processPrepayment(loan.getId(), request);

        List<LoanSchedule> future = updated.stream()
                .filter(s -> s.getInstallmentNumber() >= 24)
                .toList();

        long paidInstallments = future.stream()
                .filter(s -> s.getStatus() == ScheduleStatus.PAID)
                .count();

        assertTrue(paidInstallments >= 8 && paidInstallments <= 10,
                "Expected approximately 9 installments to be covered, was " + paidInstallments);

        future.stream()
                .limit(future.size() - 1L)
                .forEach(s -> assertEquals(0, originalEmi.compareTo(s.getEmiAmount())));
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
