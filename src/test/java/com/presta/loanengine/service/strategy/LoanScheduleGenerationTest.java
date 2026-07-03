package com.presta.loanengine.service.strategy;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.domain.LoanSchedule;
import com.presta.loanengine.domain.LoanStatus;
import com.presta.loanengine.service.LoanService;
import com.presta.loanengine.dto.LoanRequestDTO;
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
class LoanScheduleGenerationTest {

    @Autowired
    private LoanService loanService;

    @Test
    void shouldGenerateScheduleWithCorrectEmiAndBalances() {
        LoanRequestDTO request = new LoanRequestDTO();
        request.setPrincipalAmount(new BigDecimal("1000000"));
        request.setAnnualInterestRate(new BigDecimal("12"));
        request.setTenorMonths(60);
        request.setStartDate(LocalDate.of(2024, 1, 1));

        Loan loan = loanService.createLoan(request);
        assertNotNull(loan.getId());
        assertEquals(LoanStatus.ACTIVE, loan.getStatus());

        List<LoanSchedule> schedule = loanService.getSchedule(loan.getId());
        assertEquals(60, schedule.size());

        BigDecimal totalPrincipal = BigDecimal.ZERO;
        for (int i = 0; i < schedule.size(); i++) {
            LoanSchedule installment = schedule.get(i);
            assertEquals(i + 1, installment.getInstallmentNumber());

            if (i > 0) {
                assertEquals(schedule.get(i - 1).getClosingBalance(), installment.getOpeningBalance());
            }

            totalPrincipal = totalPrincipal.add(installment.getPrincipalComponent());
        }

        assertEquals(new BigDecimal("1000000.00"), totalPrincipal);
        assertTrue(schedule.get(0).getEmiAmount().compareTo(new BigDecimal("22244")) >= 0);
        assertTrue(schedule.get(0).getEmiAmount().compareTo(new BigDecimal("22245")) <= 0);
        assertTrue(schedule.get(23).getOpeningBalance().compareTo(new BigDecimal("680000")) >= 0);
        assertTrue(schedule.get(23).getOpeningBalance().compareTo(new BigDecimal("690000")) <= 0);
    }
}
