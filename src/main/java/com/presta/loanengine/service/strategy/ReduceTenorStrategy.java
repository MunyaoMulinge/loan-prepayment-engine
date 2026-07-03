package com.presta.loanengine.service.strategy;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.domain.LoanSchedule;
import com.presta.loanengine.domain.ScheduleStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class ReduceTenorStrategy implements PrepaymentStrategy {

    @Override
    public PrepaymentStrategyType getType() {
        return PrepaymentStrategyType.REDUCE_TENOR;
    }

    @Override
    public List<LoanSchedule> updateSchedule(Loan loan, List<LoanSchedule> schedules,
                                             Integer installmentNumber, BigDecimal prepaymentAmount) {
        LoanSchedule current = schedules.get(installmentNumber - 1);
        BigDecimal newPrincipal = current.getOpeningBalance().subtract(prepaymentAmount);
        BigDecimal monthlyRate = EmiCalculator.monthlyRate(loan.getAnnualInterestRate());
        BigDecimal fixedEmi = loan.getMonthlyEmi();

        int newTenor = EmiCalculator.calculateTenor(newPrincipal, fixedEmi, monthlyRate);
        int maxRemaining = schedules.size() - (installmentNumber - 1);
        newTenor = Math.min(newTenor, maxRemaining);

        List<LoanSchedule> updated = new ArrayList<>();
        BigDecimal balance = newPrincipal;

        for (int i = installmentNumber - 1; i < schedules.size(); i++) {
            LoanSchedule original = schedules.get(i);
            LoanSchedule schedule = new LoanSchedule();
            schedule.setLoan(loan);
            schedule.setInstallmentNumber(original.getInstallmentNumber());
            schedule.setDueDate(original.getDueDate());

            int position = i - (installmentNumber - 1);
            if (position < newTenor) {
                schedule.setOpeningBalance(balance.setScale(EmiCalculator.MONETARY_SCALE, EmiCalculator.ROUNDING_MODE));
                schedule.setEmiAmount(fixedEmi);

                BigDecimal interest = balance.multiply(monthlyRate)
                        .setScale(EmiCalculator.MONETARY_SCALE, EmiCalculator.ROUNDING_MODE);
                BigDecimal principal = fixedEmi.subtract(interest);

                if (position == newTenor - 1) {
                    principal = balance;
                    schedule.setEmiAmount(principal.add(interest));
                }

                schedule.setInterestComponent(interest);
                schedule.setPrincipalComponent(principal);
                balance = balance.subtract(principal);
                schedule.setClosingBalance(balance.max(BigDecimal.ZERO)
                        .setScale(EmiCalculator.MONETARY_SCALE, EmiCalculator.ROUNDING_MODE));
                schedule.setStatus(ScheduleStatus.ADJUSTED);
            } else {
                schedule.setOpeningBalance(BigDecimal.ZERO.setScale(EmiCalculator.MONETARY_SCALE));
                schedule.setEmiAmount(BigDecimal.ZERO.setScale(EmiCalculator.MONETARY_SCALE));
                schedule.setPrincipalComponent(BigDecimal.ZERO.setScale(EmiCalculator.MONETARY_SCALE));
                schedule.setInterestComponent(BigDecimal.ZERO.setScale(EmiCalculator.MONETARY_SCALE));
                schedule.setClosingBalance(BigDecimal.ZERO.setScale(EmiCalculator.MONETARY_SCALE));
                schedule.setStatus(ScheduleStatus.SKIPPED);
            }

            updated.add(schedule);
        }

        return updated;
    }
}
