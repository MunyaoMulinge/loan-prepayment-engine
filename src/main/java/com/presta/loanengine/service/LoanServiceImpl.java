package com.presta.loanengine.service;

import com.presta.loanengine.domain.*;
import com.presta.loanengine.dto.LoanRequestDTO;
import com.presta.loanengine.dto.PrepaymentRequestDTO;
import com.presta.loanengine.exception.*;
import com.presta.loanengine.repository.LoanRepository;
import com.presta.loanengine.repository.LoanScheduleRepository;
import com.presta.loanengine.repository.LoanTransactionRepository;
import com.presta.loanengine.service.strategy.EmiCalculator;
import com.presta.loanengine.service.strategy.PrepaymentStrategy;
import com.presta.loanengine.service.strategy.PrepaymentStrategyFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final LoanScheduleRepository scheduleRepository;
    private final LoanTransactionRepository transactionRepository;
    private final PrepaymentStrategyFactory strategyFactory;

    public LoanServiceImpl(LoanRepository loanRepository,
                           LoanScheduleRepository scheduleRepository,
                           LoanTransactionRepository transactionRepository,
                           PrepaymentStrategyFactory strategyFactory) {
        this.loanRepository = loanRepository;
        this.scheduleRepository = scheduleRepository;
        this.transactionRepository = transactionRepository;
        this.strategyFactory = strategyFactory;
    }

    @Override
    @Transactional
    public Loan createLoan(LoanRequestDTO request) {
        Loan loan = new Loan();
        loan.setPrincipalAmount(request.getPrincipalAmount());
        loan.setAnnualInterestRate(request.getAnnualInterestRate());
        loan.setTenorMonths(request.getTenorMonths());
        loan.setStartDate(request.getStartDate());
        loan.setStatus(LoanStatus.ACTIVE);

        BigDecimal monthlyRate = EmiCalculator.monthlyRate(loan.getAnnualInterestRate());
        BigDecimal emi = EmiCalculator.calculateEmi(
                loan.getPrincipalAmount(), monthlyRate, loan.getTenorMonths());
        loan.setMonthlyEmi(emi);

        List<LoanSchedule> schedules = generateSchedule(loan, emi, monthlyRate);
        schedules.forEach(loan::addSchedule);

        return loanRepository.save(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public Loan getLoan(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with id: " + loanId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanSchedule> getSchedule(Long loanId) {
        ensureLoanExists(loanId);
        return scheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId);
    }

    @Override
    @Transactional
    public List<LoanSchedule> processPrepayment(Long loanId, PrepaymentRequestDTO request) {
        Loan loan = getLoan(loanId);

        if (loan.getStatus() == LoanStatus.SETTLED || loan.getStatus() == LoanStatus.CLOSED) {
            throw new LoanAlreadySettledException("Loan is already settled or closed");
        }

        validatePrepaymentRequest(loan, request);

        List<LoanSchedule> schedules = scheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId);
        PrepaymentStrategy strategy = strategyFactory.getStrategy(request.getStrategy());

        List<LoanSchedule> updatedSchedules = strategy.updateSchedule(
                loan, schedules, request.getInstallmentNumber(), request.getPrepaymentAmount());

        replaceFutureSchedules(loan, schedules, request.getInstallmentNumber(), updatedSchedules);

        LoanTransaction transaction = new LoanTransaction();
        transaction.setTransactionDate(LocalDate.now());
        transaction.setTransactionType(TransactionType.PREPAYMENT);
        transaction.setAmount(request.getPrepaymentAmount());
        transaction.setPrepaymentStrategy(request.getStrategy());
        transaction.setInstallmentNumber(request.getInstallmentNumber());
        transaction.setNotes("Prepayment of " + request.getPrepaymentAmount() +
                " using strategy " + request.getStrategy());
        loan.addTransaction(transaction);

        loanRepository.save(loan);
        return scheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanTransaction> getTransactions(Long loanId) {
        ensureLoanExists(loanId);
        return transactionRepository.findByLoanIdOrderByCreatedAtAsc(loanId);
    }

    private void validatePrepaymentRequest(Loan loan, PrepaymentRequestDTO request) {
        if (request.getPrepaymentAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegativeAmountException("Prepayment amount must be greater than zero");
        }

        if (request.getInstallmentNumber() < 1 || request.getInstallmentNumber() > loan.getTenorMonths()) {
            throw new InvalidInstallmentNumberException(
                    "Installment number must be between 1 and " + loan.getTenorMonths());
        }

        LoanSchedule currentSchedule = scheduleRepository
                .findByLoanIdAndInstallmentNumberGreaterThanEqualOrderByInstallmentNumberAsc(
                        loan.getId(), request.getInstallmentNumber())
                .stream().findFirst()
                .orElseThrow(() -> new InvalidInstallmentNumberException("Installment not found"));

        if (request.getPrepaymentAmount().compareTo(currentSchedule.getOpeningBalance()) > 0) {
            throw new PrepaymentAmountExceedsBalanceException(
                    "Prepayment amount exceeds outstanding balance of " + currentSchedule.getOpeningBalance());
        }
    }

    private void replaceFutureSchedules(Loan loan, List<LoanSchedule> existing,
                                        Integer installmentNumber, List<LoanSchedule> updated) {
        int startIndex = installmentNumber - 1;
        for (int i = startIndex; i < existing.size(); i++) {
            LoanSchedule oldSchedule = existing.get(i);
            LoanSchedule newSchedule = updated.get(i - startIndex);
            oldSchedule.setOpeningBalance(newSchedule.getOpeningBalance());
            oldSchedule.setEmiAmount(newSchedule.getEmiAmount());
            oldSchedule.setPrincipalComponent(newSchedule.getPrincipalComponent());
            oldSchedule.setInterestComponent(newSchedule.getInterestComponent());
            oldSchedule.setClosingBalance(newSchedule.getClosingBalance());
            oldSchedule.setStatus(newSchedule.getStatus());
            oldSchedule.setPartiallyPaidAmount(newSchedule.getPartiallyPaidAmount());
            oldSchedule.setLoan(loan);
        }
    }

    private List<LoanSchedule> generateSchedule(Loan loan, BigDecimal emi, BigDecimal monthlyRate) {
        List<LoanSchedule> schedules = new ArrayList<>();
        BigDecimal balance = loan.getPrincipalAmount();
        LocalDate dueDate = loan.getStartDate();

        for (int i = 1; i <= loan.getTenorMonths(); i++) {
            dueDate = dueDate.plusMonths(1);

            LoanSchedule schedule = new LoanSchedule();
            schedule.setLoan(loan);
            schedule.setInstallmentNumber(i);
            schedule.setDueDate(dueDate);
            schedule.setOpeningBalance(balance.setScale(EmiCalculator.MONETARY_SCALE, EmiCalculator.ROUNDING_MODE));
            schedule.setEmiAmount(emi);

            BigDecimal interest = balance.multiply(monthlyRate)
                    .setScale(EmiCalculator.MONETARY_SCALE, EmiCalculator.ROUNDING_MODE);
            BigDecimal principal = emi.subtract(interest);

            if (i == loan.getTenorMonths()) {
                principal = balance;
                schedule.setEmiAmount(principal.add(interest));
            }

            schedule.setInterestComponent(interest);
            schedule.setPrincipalComponent(principal);
            balance = balance.subtract(principal);
            schedule.setClosingBalance(balance.max(BigDecimal.ZERO)
                    .setScale(EmiCalculator.MONETARY_SCALE, EmiCalculator.ROUNDING_MODE));
            schedule.setStatus(ScheduleStatus.PENDING);

            schedules.add(schedule);
        }

        return schedules;
    }

    private void ensureLoanExists(Long loanId) {
        if (!loanRepository.existsById(loanId)) {
            throw new LoanNotFoundException("Loan not found with id: " + loanId);
        }
    }
}
