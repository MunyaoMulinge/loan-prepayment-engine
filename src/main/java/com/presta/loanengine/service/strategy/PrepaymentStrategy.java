package com.presta.loanengine.service.strategy;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.domain.LoanSchedule;

import java.math.BigDecimal;
import java.util.List;

public interface PrepaymentStrategy {

    PrepaymentStrategyType getType();

    List<LoanSchedule> updateSchedule(Loan loan, List<LoanSchedule> schedules,
                                      Integer installmentNumber, BigDecimal prepaymentAmount);
}
