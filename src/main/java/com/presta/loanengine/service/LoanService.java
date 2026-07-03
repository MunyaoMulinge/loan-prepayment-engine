package com.presta.loanengine.service;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.domain.LoanSchedule;
import com.presta.loanengine.domain.LoanTransaction;
import com.presta.loanengine.dto.LoanRequestDTO;
import com.presta.loanengine.dto.PrepaymentRequestDTO;

import java.util.List;

public interface LoanService {

    Loan createLoan(LoanRequestDTO request);

    Loan getLoan(Long loanId);

    List<LoanSchedule> getSchedule(Long loanId);

    List<LoanSchedule> processPrepayment(Long loanId, PrepaymentRequestDTO request);

    List<LoanTransaction> getTransactions(Long loanId);
}
