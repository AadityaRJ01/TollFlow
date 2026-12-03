package com.tollflow.tariff.repository;

import com.tollflow.tariff.entity.Tariff;
import com.tollflow.tariff.entity.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TariffRepository extends JpaRepository<Tariff, Long> {

    boolean existsByVehicleType(VehicleType vehicleType);

    Optional<Tariff> findByVehicleType(VehicleType vehicleType);
}
