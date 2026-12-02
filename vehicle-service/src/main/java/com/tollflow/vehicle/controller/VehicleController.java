package com.tollflow.vehicle.controller;

import com.tollflow.vehicle.dto.VehicleRegistrationRequest;
import com.tollflow.vehicle.dto.VehicleResponse;
import com.tollflow.vehicle.dto.WalletAmountRequest;
import com.tollflow.vehicle.dto.WalletBalanceResponse;
import com.tollflow.vehicle.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public ResponseEntity<VehicleResponse> registerVehicle(
            @Valid @RequestBody VehicleRegistrationRequest request
    ) {
        VehicleResponse created = vehicleService.registerVehicle(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
        return ResponseEntity.ok(vehicleService.getAllVehicles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicleById(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getVehicleById(id));
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<WalletBalanceResponse> getWalletBalance(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getWalletBalance(id));
    }

    @PostMapping("/{id}/recharge")
    public ResponseEntity<WalletBalanceResponse> rechargeWallet(
            @PathVariable Long id,
            @Valid @RequestBody WalletAmountRequest request
    ) {
        return ResponseEntity.ok(vehicleService.rechargeWallet(id, request.amount()));
    }

    @PostMapping("/{id}/deduct")
    public ResponseEntity<WalletBalanceResponse> deductWallet(
            @PathVariable Long id,
            @Valid @RequestBody WalletAmountRequest request
    ) {
        return ResponseEntity.ok(vehicleService.deductWallet(id, request.amount()));
    }
}
