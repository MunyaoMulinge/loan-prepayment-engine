package com.presta.loanengine.service.strategy;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.domain.LoanSchedule;
import com.presta.loanengine.domain.ScheduleStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class ReduceEmiStrategy implements PrepaymentStrategy {

    @Override
    public PrepaymentStrategyType getType() {
        return PrepaymentStrategyType.REDUCE_EMI;
    }

    @Override
    public List<LoanSchedule> updateSchedule(Loan loan, List<LoanSchedule> schedules,
                                             Integer installmentNumber, BigDecimal prepaymentAmount) {
        LoanSchedule current = schedules.get(installmentNumber - 1);
        BigDecimal newPrincipal = current.getOpeningBalance().subtract(prepaymentAmount);
        int remainingMonths = schedules.size() - (installmentNumber - 1);

        BigDecimal monthlyRate = EmiCalculator.monthlyRate(loan.getAnnualInterestRate());
        BigDecimal newEmi = EmiCalculator.calculateEmi(newPrincipal, monthlyRate, remainingMonths);

        List<LoanSchedule> updated = new ArrayList<>();
        BigDecimal balance = newPrincipal;

        for (int i = installmentNumber - 1; i < schedules.size(); i++) {
            LoanSchedule original = schedules.get(i);
            LoanSchedule schedule = new LoanSchedule();
            schedule.setLoan(loan);
            schedule.setInstallmentNumber(original.getInstallmentNumber());
            schedule.setDueDate(original.getDueDate());
            schedule.setOpeningBalance(balance.setScale(EmiCalculator.MONETARY_SCALE, EmiCalculator.ROUNDING_MODE));
            schedule.setEmiAmount(newEmi);

            BigDecimal interest = balance.multiply(monthlyRate)
                    .setScale(EmiCalculator.MONETARY_SCALE, EmiCalculator.ROUNDING_MODE);
            BigDecimal principal = newEmi.subtract(interest);

            if (i == schedules.size() - 1) {
                principal = balance;
                schedule.setEmiAmount(principal.add(interest));
            }

            schedule.setInterestComponent(interest);
            schedule.setPrincipalComponent(principal);
            balance = balance.subtract(principal);
            schedule.setClosingBalance(balance.max(BigDecimal.ZERO)
                    .setScale(EmiCalculator.MONETARY_SCALE, EmiCalculator.ROUNDING_MODE));
            schedule.setStatus(ScheduleStatus.ADJUSTED);

            updated.add(schedule);
        }

        return updated;
    }
}
