
package com.gridcharge.backend.repository;

import com.gridcharge.backend.entity.ChargingSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChargingSessionRepository
        extends JpaRepository<ChargingSession, Long> {

    boolean existsByChargingStation_IdAndStatusIgnoreCase(
            Long stationId, String status);

    boolean existsByChargingStation_IdAndStatusIgnoreCaseAndIdNot(
            Long stationId, String status, Long id);

    boolean existsByVehicle_IdAndStatusIgnoreCase(
            Long vehicleId, String status);

    boolean existsByVehicle_IdAndStatusIgnoreCaseAndIdNot(
            Long vehicleId, String status, Long id);

    List<ChargingSession> findByStatusIgnoreCase(String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ChargingSession s WHERE s.id = :id")
    Optional<ChargingSession> findWithLockById(@Param("id") Long id);
}
