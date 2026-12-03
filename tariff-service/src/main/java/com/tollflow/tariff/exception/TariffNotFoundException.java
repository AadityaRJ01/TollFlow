package com.tollflow.tariff.exception;

import com.tollflow.tariff.entity.VehicleType;

public class TariffNotFoundException extends RuntimeException {

    public TariffNotFoundException(VehicleType vehicleType) {
        super("Tariff not configured for vehicle type: " + vehicleType);
    }
}
