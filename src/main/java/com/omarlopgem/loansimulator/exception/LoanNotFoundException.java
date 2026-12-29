package com.omarlopgem.loansimulator.exception;

public class LoanNotFoundException extends RuntimeException {

    public LoanNotFoundException(Long id) {
        super("Loan application " + id + " was not found");
    }
}
