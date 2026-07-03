package com.presta.loanengine.service.strategy;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.domain.LoanSchedule;
import com.presta.loanengine.domain.ScheduleStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class AdvanceInstallmentsStrategy implements PrepaymentStrategy {

    @Override
    public PrepaymentStrategyType getType() {
        return PrepaymentStrategyType.ADVANCE_INSTALLMENTS;
    }

    @Override
    public List<LoanSchedule> updateSchedule(Loan loan, List<LoanSchedule> schedules,
                                             Integer installmentNumber, BigDecimal prepaymentAmount) {
        List<LoanSchedule> updated = new ArrayList<>();
        BigDecimal pool = prepaymentAmount;

        for (int i = installmentNumber - 1; i < schedules.size(); i++) {
            LoanSchedule original = schedules.get(i);
            LoanSchedule schedule = new LoanSchedule();
            schedule.setLoan(loan);
            schedule.setInstallmentNumber(original.getInstallmentNumber());
            schedule.setDueDate(original.getDueDate());
            schedule.setOpeningBalance(original.getOpeningBalance());
            schedule.setEmiAmount(original.getEmiAmount());
            schedule.setPrincipalComponent(original.getPrincipalComponent());
            schedule.setInterestComponent(original.getInterestComponent());
            schedule.setClosingBalance(original.getClosingBalance());

            if (pool.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal required = original.getEmiAmount().subtract(original.getPartiallyPaidAmount());

                if (pool.compareTo(required) >= 0) {
                    pool = pool.subtract(required);
                    schedule.setStatus(ScheduleStatus.PAID);
                    schedule.setPartiallyPaidAmount(original.getEmiAmount());
                } else {
                    schedule.setStatus(ScheduleStatus.PENDING);
                    schedule.setPartiallyPaidAmount(original.getPartiallyPaidAmount().add(pool));
                    pool = BigDecimal.ZERO;
                }
            } else {
                schedule.setStatus(original.getStatus());
                schedule.setPartiallyPaidAmount(original.getPartiallyPaidAmount());
            }

            updated.add(schedule);
        }

        return updated;
    }
}
