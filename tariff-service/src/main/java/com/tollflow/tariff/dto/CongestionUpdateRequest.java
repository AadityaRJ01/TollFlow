package com.tollflow.tariff.dto;

import com.tollflow.tariff.entity.CongestionLevel;
import jakarta.validation.constraints.NotNull;

public record CongestionUpdateRequest(
        @NotNull(message = "congestionLevel is required (LOW, MEDIUM, HIGH)")
        CongestionLevel congestionLevel
) {
}
