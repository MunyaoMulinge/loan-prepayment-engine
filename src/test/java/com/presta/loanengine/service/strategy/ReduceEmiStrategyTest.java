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
class ReduceEmiStrategyTest {

    @Autowired
    private LoanService loanService;

    @Test
    void shouldReduceEmiAndKeepTenor() {
        Loan loan = createBaseLoan();

        PrepaymentRequestDTO request = new PrepaymentRequestDTO();
        request.setInstallmentNumber(24);
        request.setPrepaymentAmount(new BigDecimal("200000"));
        request.setStrategy(PrepaymentStrategyType.REDUCE_EMI);

        List<LoanSchedule> updated = loanService.processPrepayment(loan.getId(), request);

        List<LoanSchedule> future = updated.stream()
                .filter(s -> s.getInstallmentNumber() >= 24)
                .toList();

        assertEquals(37, future.size());

        LoanSchedule firstFuture = future.get(0);
        BigDecimal newEmi = firstFuture.getEmiAmount();
        assertTrue(newEmi.compareTo(new BigDecimal("15700")) >= 0,
                "New EMI should be approximately 15,700 or higher, was " + newEmi);
        assertTrue(newEmi.compareTo(new BigDecimal("15800")) <= 0,
                "New EMI should be approximately 15,800 or lower, was " + newEmi);

        future.forEach(s -> assertEquals(ScheduleStatus.ADJUSTED, s.getStatus()));

        BigDecimal openingBalance24 = firstFuture.getOpeningBalance();
        assertTrue(openingBalance24.compareTo(new BigDecimal("470000")) >= 0,
                "Opening balance should be around 480,000, was " + openingBalance24);
        assertTrue(openingBalance24.compareTo(new BigDecimal("490000")) <= 0,
                "Opening balance should be around 480,000, was " + openingBalance24);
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
