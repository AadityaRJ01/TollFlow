package com.tollflow.tariff.dto;

import com.tollflow.tariff.entity.Tariff;
import com.tollflow.tariff.entity.VehicleType;

public record TariffResponse(
        Long id,
        VehicleType vehicleType,
        Double basePrice
) {
    public static TariffResponse from(Tariff tariff) {
        return new TariffResponse(tariff.getId(), tariff.getVehicleType(), tariff.getBasePrice());
    }
}
