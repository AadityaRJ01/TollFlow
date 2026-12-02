package com.tollflow.vehicle.dto;

import com.tollflow.vehicle.entity.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VehicleRegistrationRequest(
        @NotBlank(message = "Vehicle number is required")
        String vehicleNumber,

        @NotBlank(message = "Owner name is required")
        String ownerName,

        @NotNull(message = "Vehicle type is required (CAR, SUV, TRUCK, EV)")
        VehicleType vehicleType
) {
}
