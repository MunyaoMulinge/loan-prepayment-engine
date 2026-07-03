package com.presta.loanengine.service.strategy;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.dto.LoanRequestDTO;
import com.presta.loanengine.dto.PrepaymentRequestDTO;
import com.presta.loanengine.exception.InvalidInstallmentNumberException;
import com.presta.loanengine.exception.NegativeAmountException;
import com.presta.loanengine.exception.PrepaymentAmountExceedsBalanceException;
import com.presta.loanengine.service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class InputValidationTest {

    @Autowired
    private LoanService loanService;

    @Test
    void shouldRejectNegativePrepaymentAmount() {
        Loan loan = createBaseLoan();

        PrepaymentRequestDTO request = new PrepaymentRequestDTO();
        request.setInstallmentNumber(24);
        request.setPrepaymentAmount(new BigDecimal("-1000"));
        request.setStrategy(PrepaymentStrategyType.REDUCE_EMI);

        assertThrows(NegativeAmountException.class,
                () -> loanService.processPrepayment(loan.getId(), request));
    }

    @Test
    void shouldRejectPrepaymentExceedingBalance() {
        Loan loan = createBaseLoan();

        PrepaymentRequestDTO request = new PrepaymentRequestDTO();
        request.setInstallmentNumber(24);
        request.setPrepaymentAmount(new BigDecimal("900000"));
        request.setStrategy(PrepaymentStrategyType.REDUCE_EMI);

        assertThrows(PrepaymentAmountExceedsBalanceException.class,
                () -> loanService.processPrepayment(loan.getId(), request));
    }

    @Test
    void shouldRejectInvalidInstallmentNumber() {
        Loan loan = createBaseLoan();

        PrepaymentRequestDTO request = new PrepaymentRequestDTO();
        request.setInstallmentNumber(99);
        request.setPrepaymentAmount(new BigDecimal("100000"));
        request.setStrategy(PrepaymentStrategyType.REDUCE_EMI);

        assertThrows(InvalidInstallmentNumberException.class,
                () -> loanService.processPrepayment(loan.getId(), request));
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
