
package com.tollflow.tariff.controller;

import com.tollflow.tariff.dto.CongestionResponse;
import com.tollflow.tariff.dto.CongestionUpdateRequest;
import com.tollflow.tariff.dto.TariffResponse;
import com.tollflow.tariff.dto.TollCalculationRequest;
import com.tollflow.tariff.dto.TollCalculationResponse;
import com.tollflow.tariff.service.TariffService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tariffs")
public class TariffController {

    private final TariffService tariffService;

    public TariffController(TariffService tariffService) {
        this.tariffService = tariffService;
    }

    @GetMapping
    public ResponseEntity<List<TariffResponse>> getAllTariffs() {
        return ResponseEntity.ok(tariffService.getAllTariffs());
    }

    @GetMapping("/congestion")
    public ResponseEntity<CongestionResponse> getCurrentCongestion() {
        return ResponseEntity.ok(tariffService.getCurrentCongestion());
    }

    @PutMapping("/congestion")
    public ResponseEntity<CongestionResponse> updateCongestion(
            @Valid @RequestBody CongestionUpdateRequest request) {

        return ResponseEntity.ok(
                tariffService.updateCongestion(request.congestionLevel())
        );
    }

    @PostMapping("/calculate")
    public ResponseEntity<TollCalculationResponse> calculateToll(
            @Valid @RequestBody TollCalculationRequest request) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(tariffService.calculateToll(request));
    }
}
