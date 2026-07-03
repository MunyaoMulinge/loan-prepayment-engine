package com.presta.loanengine.integration;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.domain.LoanSchedule;
import com.presta.loanengine.domain.LoanTransaction;
import com.presta.loanengine.domain.TransactionType;
import com.presta.loanengine.dto.LoanRequestDTO;
import com.presta.loanengine.dto.PrepaymentRequestDTO;
import com.presta.loanengine.service.LoanService;
import com.presta.loanengine.service.strategy.PrepaymentStrategyType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LoanEngineIntegrationTest {

    @Autowired
    private LoanService loanService;

    @Test
    void fullFlowCreateLoanGenerateSchedulePrepayAndVerify() {
        Loan loan = createBaseLoan();

        List<LoanSchedule> scheduleBefore = loanService.getSchedule(loan.getId());
        assertEquals(60, scheduleBefore.size());

        PrepaymentRequestDTO request = new PrepaymentRequestDTO();
        request.setInstallmentNumber(24);
        request.setPrepaymentAmount(new BigDecimal("200000"));
        request.setStrategy(PrepaymentStrategyType.REDUCE_EMI);

        List<LoanSchedule> scheduleAfter = loanService.processPrepayment(loan.getId(), request);
        assertNotNull(scheduleAfter);
        assertEquals(60, scheduleAfter.size());

        List<LoanTransaction> transactions = loanService.getTransactions(loan.getId());
        assertEquals(1, transactions.size());
        assertEquals(TransactionType.PREPAYMENT, transactions.get(0).getTransactionType());
        assertEquals(0, new BigDecimal("200000.00").compareTo(transactions.get(0).getAmount()));
        assertEquals(PrepaymentStrategyType.REDUCE_EMI, transactions.get(0).getPrepaymentStrategy());
    }

    @Test
    void shouldRollbackOnInvalidPrepayment() {
        Loan loan = createBaseLoan();

        PrepaymentRequestDTO invalidRequest = new PrepaymentRequestDTO();
        invalidRequest.setInstallmentNumber(24);
        invalidRequest.setPrepaymentAmount(new BigDecimal("900000"));
        invalidRequest.setStrategy(PrepaymentStrategyType.REDUCE_EMI);

        assertThrows(Exception.class,
                () -> loanService.processPrepayment(loan.getId(), invalidRequest));

        List<LoanTransaction> transactions = loanService.getTransactions(loan.getId());
        assertTrue(transactions.isEmpty(), "No transaction should be persisted after rollback");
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
