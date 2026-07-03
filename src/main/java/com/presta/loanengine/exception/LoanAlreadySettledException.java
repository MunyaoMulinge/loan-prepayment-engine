package com.presta.loanengine.exception;

public class LoanAlreadySettledException extends RuntimeException {

    public LoanAlreadySettledException(String message) {
        super(message);
    }
}
