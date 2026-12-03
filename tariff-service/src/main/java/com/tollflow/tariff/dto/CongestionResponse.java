package com.tollflow.tariff.dto;

import com.tollflow.tariff.entity.CongestionConfig;
import com.tollflow.tariff.entity.CongestionLevel;

import java.time.LocalDateTime;

public record CongestionResponse(
        CongestionLevel congestionLevel,
        double multiplier,
        LocalDateTime updatedAt
) {
    public static CongestionResponse from(CongestionConfig config) {
        CongestionLevel level = config.getCongestionLevel();
        return new CongestionResponse(level, level.getMultiplier(), config.getUpdatedAt());
    }
}
