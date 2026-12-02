package com.tollflow.vehicle.service;

import com.tollflow.vehicle.dto.VehicleRegistrationRequest;
import com.tollflow.vehicle.dto.VehicleResponse;
import com.tollflow.vehicle.dto.WalletBalanceResponse;
import com.tollflow.vehicle.entity.Vehicle;
import com.tollflow.vehicle.exception.DuplicateVehicleException;
import com.tollflow.vehicle.exception.InsufficientBalanceException;
import com.tollflow.vehicle.exception.InvalidAmountException;
import com.tollflow.vehicle.exception.VehicleNotFoundException;
import com.tollflow.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public VehicleResponse registerVehicle(VehicleRegistrationRequest request) {
        String normalizedNumber = request.vehicleNumber().trim().toUpperCase(Locale.ROOT);
        if (vehicleRepository.existsByVehicleNumber(normalizedNumber)) {
            throw new DuplicateVehicleException(normalizedNumber);
        }

        Vehicle vehicle = new Vehicle(
                normalizedNumber,
                request.ownerName().trim(),
                request.vehicleType()
        );
        Vehicle saved = vehicleRepository.save(vehicle);
        return VehicleResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(VehicleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long id) {
        return VehicleResponse.from(findVehicleOrThrow(id));
    }

    @Transactional(readOnly = true)
    public WalletBalanceResponse getWalletBalance(Long id) {
        return WalletBalanceResponse.from(findVehicleOrThrow(id));
    }

    @Transactional
    public WalletBalanceResponse rechargeWallet(Long id, Double amount) {
        BigDecimal delta = validatePositiveAmount(amount);
        Vehicle vehicle = findVehicleOrThrow(id);

        BigDecimal updatedBalance = BigDecimal.valueOf(vehicle.getWalletBalance())
                .add(delta)
                .setScale(2, RoundingMode.HALF_UP);
        vehicle.setWalletBalance(updatedBalance.doubleValue());

        return WalletBalanceResponse.from(vehicleRepository.save(vehicle));
    }

    @Transactional
    public WalletBalanceResponse deductWallet(Long id, Double amount) {
        BigDecimal delta = validatePositiveAmount(amount);
        Vehicle vehicle = findVehicleOrThrow(id);

        BigDecimal currentBalance = BigDecimal.valueOf(vehicle.getWalletBalance());
        BigDecimal updatedBalance = currentBalance
                .subtract(delta)
                .setScale(2, RoundingMode.HALF_UP);

        if (updatedBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientBalanceException(vehicle.getWalletBalance(), amount);
        }

        vehicle.setWalletBalance(updatedBalance.doubleValue());
        return WalletBalanceResponse.from(vehicleRepository.save(vehicle));
    }

    private Vehicle findVehicleOrThrow(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException(id));
    }

    private BigDecimal validatePositiveAmount(Double amount) {
        if (amount == null || !Double.isFinite(amount) || amount <= 0.0) {
            throw new InvalidAmountException("Amount must be a positive number");
        }
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }
}
