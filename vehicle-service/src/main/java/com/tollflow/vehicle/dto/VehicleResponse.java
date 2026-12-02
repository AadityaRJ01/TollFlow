package com.tollflow.vehicle.dto;

import com.tollflow.vehicle.entity.Vehicle;
import com.tollflow.vehicle.entity.VehicleType;

import java.time.LocalDateTime;

public record VehicleResponse(
        Long id,
        String vehicleNumber,
        String ownerName,
        VehicleType vehicleType,
        Double walletBalance,
        LocalDateTime createdAt
) {
    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getVehicleNumber(),
                vehicle.getOwnerName(),
                vehicle.getVehicleType(),
                vehicle.getWalletBalance(),
                vehicle.getCreatedAt()
        );
    }
}
