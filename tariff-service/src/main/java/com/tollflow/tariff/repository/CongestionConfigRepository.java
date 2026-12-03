package com.tollflow.tariff.repository;

import com.tollflow.tariff.entity.CongestionConfig;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CongestionConfigRepository extends JpaRepository<CongestionConfig, Long> {
}
