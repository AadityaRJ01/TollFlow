package com.tollflow.tariff.service;

import com.tollflow.tariff.dto.CongestionResponse;
import com.tollflow.tariff.dto.TariffResponse;
import com.tollflow.tariff.dto.TollCalculationRequest;
import com.tollflow.tariff.dto.TollCalculationResponse;
import com.tollflow.tariff.entity.CongestionConfig;
import com.tollflow.tariff.entity.CongestionLevel;
import com.tollflow.tariff.entity.Tariff;
import com.tollflow.tariff.entity.VehicleType;
import com.tollflow.tariff.exception.CongestionNotConfiguredException;
import com.tollflow.tariff.exception.TariffNotFoundException;
import com.tollflow.tariff.repository.CongestionConfigRepository;
import com.tollflow.tariff.repository.TariffRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class TariffService {

    private static final Map<VehicleType, Double> DEFAULT_TARIFFS = new EnumMap<>(VehicleType.class);

    static {
        DEFAULT_TARIFFS.put(VehicleType.CAR, 100.0);
        DEFAULT_TARIFFS.put(VehicleType.SUV, 150.0);
        DEFAULT_TARIFFS.put(VehicleType.TRUCK, 250.0);
        DEFAULT_TARIFFS.put(VehicleType.EV, 80.0);
    }

    private final TariffRepository tariffRepository;
    private final CongestionConfigRepository congestionConfigRepository;

    public TariffService(
            TariffRepository tariffRepository,
            CongestionConfigRepository congestionConfigRepository
    ) {
        this.tariffRepository = tariffRepository;
        this.congestionConfigRepository = congestionConfigRepository;
    }

    @Transactional
    public void initializeDefaults() {
        for (Map.Entry<VehicleType, Double> entry : DEFAULT_TARIFFS.entrySet()) {
            if (!tariffRepository.existsByVehicleType(entry.getKey())) {
                tariffRepository.save(new Tariff(entry.getKey(), entry.getValue()));
            }
        }

        if (!congestionConfigRepository.existsById(CongestionConfig.SINGLETON_ID)) {
            congestionConfigRepository.save(
                    new CongestionConfig(CongestionConfig.SINGLETON_ID, CongestionLevel.LOW)
            );
        }
    }

    @Transactional(readOnly = true)
    public List<TariffResponse> getAllTariffs() {
        return tariffRepository.findAll().stream()
                .map(TariffResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CongestionResponse getCurrentCongestion() {
        return CongestionResponse.from(findCongestionConfigOrThrow());
    }

    @Transactional
    public CongestionResponse updateCongestion(CongestionLevel congestionLevel) {
        CongestionConfig config = congestionConfigRepository
                .findById(CongestionConfig.SINGLETON_ID)
                .orElseGet(() -> new CongestionConfig(CongestionConfig.SINGLETON_ID, congestionLevel));

        config.setCongestionLevel(congestionLevel);
        return CongestionResponse.from(congestionConfigRepository.save(config));
    }

    @Transactional(readOnly = true)
    public TollCalculationResponse calculateToll(TollCalculationRequest request) {
        Tariff tariff = tariffRepository.findByVehicleType(request.vehicleType())
                .orElseThrow(() -> new TariffNotFoundException(request.vehicleType()));

        CongestionLevel effectiveLevel = request.congestionLevel() != null
                ? request.congestionLevel()
                : findCongestionConfigOrThrow().getCongestionLevel();

        double multiplier = effectiveLevel.getMultiplier();
        double finalToll = BigDecimal.valueOf(tariff.getBasePrice())
                .multiply(BigDecimal.valueOf(multiplier))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        return new TollCalculationResponse(
                tariff.getVehicleType(),
                tariff.getBasePrice(),
                effectiveLevel,
                multiplier,
                finalToll
        );
    }

    private CongestionConfig findCongestionConfigOrThrow() {
        return congestionConfigRepository.findById(CongestionConfig.SINGLETON_ID)
                .orElseThrow(CongestionNotConfiguredException::new);
    }
}
