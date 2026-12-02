package com.tollflow.vehicle.dto;

import com.tollflow.vehicle.entity.Vehicle;

public record WalletBalanceResponse(
        Long vehicleId,
        String vehicleNumber,
        Double walletBalance
) {
    public static WalletBalanceResponse from(Vehicle vehicle) {
        return new WalletBalanceResponse(
                vehicle.getId(),
                vehicle.getVehicleNumber(),
                vehicle.getWalletBalance()
        );
    }
}
