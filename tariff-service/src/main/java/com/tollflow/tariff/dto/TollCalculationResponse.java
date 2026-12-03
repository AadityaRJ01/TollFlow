package com.tollflow.tariff.dto;

import com.tollflow.tariff.entity.CongestionLevel;
import com.tollflow.tariff.entity.VehicleType;

public record TollCalculationResponse(
        VehicleType vehicleType,
        Double basePrice,
        CongestionLevel congestionLevel,
        Double multiplier,
        Double finalToll
) {
}
