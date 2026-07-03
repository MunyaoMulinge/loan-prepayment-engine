package com.presta.loanengine.controller;

import com.presta.loanengine.domain.Loan;
import com.presta.loanengine.dto.*;
import com.presta.loanengine.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<LoanResponseDTO> createLoan(@Valid @RequestBody LoanRequestDTO request) {
        Loan loan = loanService.createLoan(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(LoanMapper.toLoanResponse(loan));
    }

    @GetMapping("/{loanId}")
    public ResponseEntity<LoanResponseDTO> getLoan(@PathVariable Long loanId) {
        return ResponseEntity.ok(LoanMapper.toLoanResponse(loanService.getLoan(loanId)));
    }

    @GetMapping("/{loanId}/schedule")
    public ResponseEntity<List<LoanScheduleResponseDTO>> getSchedule(@PathVariable Long loanId) {
        return ResponseEntity.ok(LoanMapper.toScheduleResponseList(loanService.getSchedule(loanId)));
    }

    @PostMapping("/{loanId}/prepay")
    public ResponseEntity<List<LoanScheduleResponseDTO>> prepay(
            @PathVariable Long loanId,
            @Valid @RequestBody PrepaymentRequestDTO request) {
        return ResponseEntity.ok(LoanMapper.toScheduleResponseList(loanService.processPrepayment(loanId, request)));
    }

    @GetMapping("/{loanId}/transactions")
    public ResponseEntity<List<LoanTransactionResponseDTO>> getTransactions(@PathVariable Long loanId) {
        return ResponseEntity.ok(LoanMapper.toTransactionResponseList(loanService.getTransactions(loanId)));
    }
}
