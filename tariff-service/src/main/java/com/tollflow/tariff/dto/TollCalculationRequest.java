package com.tollflow.tariff.dto;

import com.tollflow.tariff.entity.CongestionLevel;
import com.tollflow.tariff.entity.VehicleType;
import jakarta.validation.constraints.NotNull;

public record TollCalculationRequest(
        @NotNull(message = "vehicleType is required (CAR, SUV, TRUCK, EV)")
        VehicleType vehicleType,
        CongestionLevel congestionLevel
) {
}
