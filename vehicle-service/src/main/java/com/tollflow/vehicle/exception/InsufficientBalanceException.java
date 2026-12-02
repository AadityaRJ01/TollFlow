package com.tollflow.vehicle.exception;

public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException(Double currentBalance, Double requestedAmount) {
        super("Insufficient wallet balance. Available: " + currentBalance + ", requested: " + requestedAmount);
    }
}
