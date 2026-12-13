package com.gridcharge.backend.repository;

import com.gridcharge.backend.entity.ChargingSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargingSessionRepository
        extends JpaRepository<ChargingSession, Long> {

    boolean existsByChargingStation_IdAndStatusIgnoreCase(
            Long stationId, String status);
}