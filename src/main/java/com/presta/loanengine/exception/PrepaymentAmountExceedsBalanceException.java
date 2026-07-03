package com.presta.loanengine.exception;

public class PrepaymentAmountExceedsBalanceException extends RuntimeException {

    public PrepaymentAmountExceedsBalanceException(String message) {
        super(message);
    }
}
