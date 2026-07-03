package com.presta.loanengine.repository;

import com.presta.loanengine.domain.LoanSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanScheduleRepository extends JpaRepository<LoanSchedule, Long> {

    List<LoanSchedule> findByLoanIdOrderByInstallmentNumberAsc(Long loanId);

    List<LoanSchedule> findByLoanIdAndInstallmentNumberGreaterThanEqualOrderByInstallmentNumberAsc(
            Long loanId, Integer installmentNumber);
}
