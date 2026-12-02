package com.tollflow.vehicle.exception;

public class DuplicateVehicleException extends RuntimeException {

    public DuplicateVehicleException(String vehicleNumber) {
        super("Vehicle already registered with number: " + vehicleNumber);
    }
}
