package com.tollflow.tariff.exception;

public class CongestionNotConfiguredException extends RuntimeException {

    public CongestionNotConfiguredException() {
        super("Congestion configuration is missing");
    }
}
