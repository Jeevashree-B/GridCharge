package com.gridcharge.backend.repository;

import com.gridcharge.backend.entity.ChargingStation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargingStationRepository
        extends JpaRepository<ChargingStation, Long> {

}