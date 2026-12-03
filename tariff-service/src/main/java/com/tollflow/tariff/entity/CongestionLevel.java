package com.tollflow.tariff.entity;

public enum CongestionLevel {
    LOW(1.0),
    MEDIUM(1.2),
    HIGH(1.5);

    private final double multiplier;

    CongestionLevel(double multiplier) {
        this.multiplier = multiplier;
    }

    public double getMultiplier() {
        return multiplier;
    }
}
