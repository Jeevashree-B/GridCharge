
package com.gridcharge.backend.service;

import com.gridcharge.backend.dto.ChargingSessionProgressResponse;
import com.gridcharge.backend.dto.ChargingSessionRequest;
import com.gridcharge.backend.entity.ChargingSession;
import com.gridcharge.backend.entity.ChargingStation;
import com.gridcharge.backend.entity.GridCapacity;
import com.gridcharge.backend.entity.Vehicle;
import com.gridcharge.backend.exception.ResourceNotFoundException;
import com.gridcharge.backend.repository.ChargingSessionRepository;
import com.gridcharge.backend.repository.ChargingStationRepository;
import com.gridcharge.backend.repository.GridCapacityRepository;
import com.gridcharge.backend.repository.VehicleRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ChargingSessionService {

    private static final String STATUS_SCHEDULED = "SCHEDULED";
    private static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    private static final String STATUS_AVAILABLE = "AVAILABLE";
    private static final String STATUS_OCCUPIED = "OCCUPIED";
    private static final String STATUS_CHARGING = "CHARGING";

    private final ChargingSessionRepository sessionRepository;
    private final VehicleRepository vehicleRepository;
    private final ChargingStationRepository stationRepository;
    private final GridCapacityRepository gridCapacityRepository;

    @Value("${gridcharge.simulation.time-multiplier:1.0}")
    private double timeMultiplier = 1.0;

    public ChargingSessionService(
            ChargingSessionRepository sessionRepository,
            VehicleRepository vehicleRepository,
            ChargingStationRepository stationRepository,
            GridCapacityRepository gridCapacityRepository) {

        this.sessionRepository = sessionRepository;
        this.vehicleRepository = vehicleRepository;
        this.stationRepository = stationRepository;
        this.gridCapacityRepository = gridCapacityRepository;
    }

    // Create a new charging session
    @Transactional
    public ChargingSession addSession(ChargingSessionRequest request) {

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found"));

        ChargingStation station = stationRepository.findById(request.getStationId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging station not found"));

        if (request.getTargetCharge() <= vehicle.getCurrentCharge()) {
            throw new IllegalArgumentException(
                    "Target charge must be greater than current charge");
        }

        if (request.getTargetCharge() > vehicle.getTargetCharge()) {
            throw new IllegalArgumentException(
                    "Session target cannot exceed the vehicle target charge");
        }

        if (request.getChargingPower() > station.getPowerCapacity()) {
            throw new IllegalArgumentException(
                    "Charging power exceeds station capacity");
        }

        if (!"AVAILABLE".equalsIgnoreCase(station.getStatus())) {
            throw new IllegalArgumentException(
                    "Charging station is not available");
        }

        if (sessionRepository.existsByChargingStation_IdAndStatusIgnoreCase(
                station.getId(), "IN_PROGRESS")) {
            throw new IllegalArgumentException(
                    "Charging station is already occupied");
        }

        ChargingSession session = new ChargingSession();

        session.setVehicle(vehicle);
        session.setChargingStation(station);

        session.setStartingCharge(vehicle.getCurrentCharge());
        session.setCurrentCharge(vehicle.getCurrentCharge());
        session.setTargetCharge(request.getTargetCharge());

        session.setChargingPower(request.getChargingPower());
        session.setEnergyDelivered(0.0);
        session.setStatus("SCHEDULED");

        return sessionRepository.save(session);
    }

    // Retrieve all charging sessions
    public List<ChargingSession> getAllSessions() {
        return sessionRepository.findAll();
    }

    // Retrieve sessions by status
    public List<ChargingSession> getSessionsByStatus(String status) {
        return sessionRepository.findByStatusIgnoreCase(status);
    }

    // Update an existing charging session
    @Transactional
    public ChargingSession updateSession(
            Long id, ChargingSession updatedSession) {

        ChargingSession existingSession = sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging session not found with ID: " + id));

        if ("IN_PROGRESS".equalsIgnoreCase(existingSession.getStatus())) {
            throw new IllegalArgumentException(
                    "An active charging session cannot be manually updated");
        }

        if (updatedSession.getTargetCharge() != null) {
            existingSession.setTargetCharge(updatedSession.getTargetCharge());
        }

        if (updatedSession.getChargingPower() > 0) {
            existingSession.setChargingPower(updatedSession.getChargingPower());
        }

        return sessionRepository.save(existingSession);
    }

    // Cancel a SCHEDULED charging session
    @Transactional
    public ChargingSession cancelScheduledSession(Long id) {

        ChargingSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging session not found with ID: " + id));

        if (!STATUS_SCHEDULED.equalsIgnoreCase(session.getStatus())) {
            throw new IllegalArgumentException(
                    "Only a SCHEDULED charging session can be cancelled");
        }

        LocalDateTime now = LocalDateTime.now();

        session.setStatus(STATUS_CANCELLED);
        session.setCompletedAt(now);
        session.setLastUpdatedAt(now);

        return sessionRepository.save(session);
    }

    // Delete a charging session
    @Transactional
    public void deleteSession(Long id) {

        ChargingSession existingSession = sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging session not found with ID: " + id));

        if (STATUS_IN_PROGRESS.equalsIgnoreCase(existingSession.getStatus())) {
            throw new IllegalArgumentException(
                    "An active charging session cannot be deleted");
        }

        sessionRepository.delete(existingSession);
    }

    // Start a SCHEDULED charging session
    @Transactional
    public ChargingSession startSession(Long id) {
        ChargingSession session = sessionRepository.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging session not found with ID: " + id));

        if (!STATUS_SCHEDULED.equalsIgnoreCase(session.getStatus())) {
            throw new IllegalArgumentException(
                    "Only a SCHEDULED charging session can be started");
        }

        Vehicle vehicle = session.getVehicle();
        ChargingStation station = session.getChargingStation();

        validateStartPreconditions(session, vehicle, station);

        LocalDateTime now = LocalDateTime.now();
        double initialCharge = vehicle.getCurrentCharge();

        session.setStartingCharge(initialCharge);
        session.setCurrentCharge(initialCharge);
        session.setEnergyDelivered(0.0);
        session.setStatus(STATUS_IN_PROGRESS);
        session.setStartedAt(now);
        session.setLastUpdatedAt(now);
        session.setCompletedAt(null);

        station.setStatus(STATUS_OCCUPIED);
        vehicle.setStatus(STATUS_CHARGING);

        stationRepository.save(station);
        vehicleRepository.save(vehicle);
        return sessionRepository.save(session);
    }

    // Retrieve live or final progress of a charging session
    @Transactional
    public ChargingSessionProgressResponse getSessionProgress(Long id) {
        ChargingSession session = sessionRepository.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging session not found with ID: " + id));

        LocalDateTime now = LocalDateTime.now();
        if (STATUS_IN_PROGRESS.equalsIgnoreCase(session.getStatus())) {
            advanceSessionProgress(session, now);
        }

        return buildProgressResponse(session, now);
    }

    // Stop an active charging session and save final progress
    @Transactional
    public ChargingSession stopSession(Long id) {
        ChargingSession session = sessionRepository.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging session not found with ID: " + id));

        if (!STATUS_IN_PROGRESS.equalsIgnoreCase(session.getStatus())) {
            throw new IllegalArgumentException(
                    "Only an IN_PROGRESS charging session can be stopped");
        }

        LocalDateTime now = LocalDateTime.now();
        advanceSessionProgress(session, now);

        // If target charge was not already reached during final progress sync, cancel
        // the session
        if (STATUS_IN_PROGRESS.equalsIgnoreCase(session.getStatus())) {
            Vehicle vehicle = session.getVehicle();
            ChargingStation station = session.getChargingStation();

            session.setStatus(STATUS_CANCELLED);
            session.setCompletedAt(now);
            session.setLastUpdatedAt(now);

            vehicle.setStatus(STATUS_AVAILABLE);
            station.setStatus(STATUS_AVAILABLE);

            vehicleRepository.save(vehicle);
            stationRepository.save(station);
            return sessionRepository.save(session);
        }

        return session;
    }

    // Retrieve all currently active charging sessions after syncing live progress
    @Transactional
    public List<ChargingSession> getActiveSessions() {
        List<ChargingSession> candidates = sessionRepository.findByStatusIgnoreCase(STATUS_IN_PROGRESS)
                .stream()
                .sorted(Comparator.comparing(ChargingSession::getId))
                .toList();

        LocalDateTime now = LocalDateTime.now();
        List<ChargingSession> activeSessions = new ArrayList<>();

        for (ChargingSession candidate : candidates) {
            ChargingSession locked = sessionRepository.findWithLockById(candidate.getId())
                    .orElse(null);
            if (locked == null || !STATUS_IN_PROGRESS.equalsIgnoreCase(locked.getStatus())) {
                continue;
            }
            advanceSessionProgress(locked, now);
            if (STATUS_IN_PROGRESS.equalsIgnoreCase(locked.getStatus())) {
                activeSessions.add(locked);
            }
        }

        return activeSessions;
    }

    private void validateStartPreconditions(
            ChargingSession session, Vehicle vehicle, ChargingStation station) {

        if (vehicle == null) {
            throw new ResourceNotFoundException("Vehicle not found for session");
        }
        if (station == null) {
            throw new ResourceNotFoundException("Charging station not found for session");
        }

        if (!STATUS_AVAILABLE.equalsIgnoreCase(station.getStatus())) {
            throw new IllegalArgumentException("Charging station is not available");
        }

        if (sessionRepository.existsByChargingStation_IdAndStatusIgnoreCaseAndIdNot(
                station.getId(), STATUS_IN_PROGRESS, session.getId())) {
            throw new IllegalArgumentException("Charging station is already occupied");
        }

        if (session.getChargingPower() <= 0) {
            throw new IllegalArgumentException("Charging power must be greater than zero");
        }

        if (session.getChargingPower() > station.getPowerCapacity()) {
            throw new IllegalArgumentException("Charging power exceeds station capacity");
        }

        if (sessionRepository.existsByVehicle_IdAndStatusIgnoreCaseAndIdNot(
                vehicle.getId(), STATUS_IN_PROGRESS, session.getId())) {
            throw new IllegalArgumentException("Vehicle already has an active charging session");
        }

        String vehicleStatus = vehicle.getStatus();
        if (STATUS_CHARGING.equalsIgnoreCase(vehicleStatus)
                || "MAINTENANCE".equalsIgnoreCase(vehicleStatus)
                || "UNAVAILABLE".equalsIgnoreCase(vehicleStatus)
                || "OUT_OF_SERVICE".equalsIgnoreCase(vehicleStatus)) {
            throw new IllegalArgumentException("Vehicle is not available for charging");
        }

        if (session.getTargetCharge() == null) {
            throw new IllegalArgumentException("Target charge is required");
        }

        if (vehicle.getCurrentCharge() >= session.getTargetCharge()) {
            throw new IllegalArgumentException(
                    "Vehicle has already reached or exceeded the session target charge");
        }

        if (session.getTargetCharge() > vehicle.getTargetCharge()) {
            throw new IllegalArgumentException(
                    "Session target cannot exceed the vehicle target charge");
        }

        enforceGridCapacityLimit(session);
    }

    private void enforceGridCapacityLimit(ChargingSession sessionToStart) {
        List<GridCapacity> gridCapacities = gridCapacityRepository.findAllOrderByIdWithLock();
        if (gridCapacities.isEmpty()) {
            return;
        }

        double maxGridCapacity = gridCapacities.get(0).getMaximumCapacity();
        double activePowerLoad = sessionRepository.findByStatusIgnoreCase(STATUS_IN_PROGRESS)
                .stream()
                .filter(active -> !active.getId().equals(sessionToStart.getId()))
                .mapToDouble(ChargingSession::getChargingPower)
                .sum();

        if (activePowerLoad + sessionToStart.getChargingPower() > maxGridCapacity) {
            throw new IllegalArgumentException(
                    "Active charging power would exceed depot grid capacity");
        }
    }

    private void advanceSessionProgress(ChargingSession session, LocalDateTime now) {
        Vehicle vehicle = session.getVehicle();
        ChargingStation station = session.getChargingStation();

        double startingCharge = resolveStartingCharge(session, vehicle);
        double targetCharge = resolveTargetCharge(session, vehicle);
        double currentCharge = session.getCurrentCharge() != null
                ? session.getCurrentCharge()
                : startingCharge;

        if (session.getStartingCharge() == null) {
            session.setStartingCharge(startingCharge);
        }
        if (session.getTargetCharge() == null) {
            session.setTargetCharge(targetCharge);
        }

        if (currentCharge >= targetCharge) {
            completeSession(session, vehicle, station, targetCharge, now);
            return;
        }

        LocalDateTime startedAt = session.getStartedAt() != null
                ? session.getStartedAt()
                : (session.getLastUpdatedAt() != null ? session.getLastUpdatedAt() : now);
        if (session.getStartedAt() == null) {
            session.setStartedAt(startedAt);
        }

        LocalDateTime lastUpdatedAt = session.getLastUpdatedAt() != null
                ? session.getLastUpdatedAt()
                : startedAt;

        double effectiveMultiplier = getEffectiveTimeMultiplier();
        long elapsedMillis = Math.max(0L, Duration.between(lastUpdatedAt, now).toMillis());
        double elapsedHours = (elapsedMillis / 1000.0) * effectiveMultiplier / 3600.0;

        double batteryCapacity = vehicle.getBatteryCapacity();
        double remainingPercent = Math.max(0.0, targetCharge - currentCharge);
        double remainingEnergyKWh = batteryCapacity > 0
                ? batteryCapacity * (remainingPercent / 100.0)
                : 0.0;

        double potentialEnergyKWh = Math.max(0.0, session.getChargingPower()) * elapsedHours;
        double existingEnergy = Math.max(0.0, session.getEnergyDelivered());

        if (batteryCapacity <= 0 || potentialEnergyKWh >= remainingEnergyKWh) {
            session.setEnergyDelivered(existingEnergy + remainingEnergyKWh);
            completeSession(session, vehicle, station, targetCharge, now);
            return;
        }

        double deltaPercent = (potentialEnergyKWh / batteryCapacity) * 100.0;
        double updatedCharge = Math.min(targetCharge, currentCharge + deltaPercent);

        session.setEnergyDelivered(existingEnergy + potentialEnergyKWh);
        session.setCurrentCharge(updatedCharge);
        session.setLastUpdatedAt(now);
        vehicle.setCurrentCharge(updatedCharge);

        vehicleRepository.save(vehicle);
        sessionRepository.save(session);
    }

    private void completeSession(
            ChargingSession session,
            Vehicle vehicle,
            ChargingStation station,
            double targetCharge,
            LocalDateTime now) {

        session.setCurrentCharge(targetCharge);
        session.setStatus(STATUS_COMPLETED);
        session.setCompletedAt(now);
        session.setLastUpdatedAt(now);

        vehicle.setCurrentCharge(targetCharge);
        vehicle.setStatus(STATUS_AVAILABLE);
        station.setStatus(STATUS_AVAILABLE);

        vehicleRepository.save(vehicle);
        stationRepository.save(station);
        sessionRepository.save(session);
    }

    private ChargingSessionProgressResponse buildProgressResponse(
            ChargingSession session, LocalDateTime now) {

        Vehicle vehicle = session.getVehicle();
        ChargingStation station = session.getChargingStation();

        double startingCharge = resolveStartingCharge(session, vehicle);
        double targetCharge = resolveTargetCharge(session, vehicle);
        double currentCharge = session.getCurrentCharge() != null
                ? session.getCurrentCharge()
                : startingCharge;
        currentCharge = Math.min(targetCharge, currentCharge);

        double remainingPercent = Math.max(0.0, targetCharge - currentCharge);
        double remainingEnergyKWh = vehicle.getBatteryCapacity() > 0
                ? vehicle.getBatteryCapacity() * (remainingPercent / 100.0)
                : 0.0;

        long elapsedSeconds = calculateElapsedSeconds(session, now);
        long estimatedRemainingSeconds = 0L;
        if (STATUS_IN_PROGRESS.equalsIgnoreCase(session.getStatus())
                && remainingEnergyKWh > 0
                && session.getChargingPower() > 0) {
            double realHours = (remainingEnergyKWh / session.getChargingPower()) / getEffectiveTimeMultiplier();
            estimatedRemainingSeconds = Math.max(0L, Math.round(realHours * 3600.0));
        }

        ChargingSessionProgressResponse response = new ChargingSessionProgressResponse();
        response.setSessionId(session.getId());
        response.setVehicleId(vehicle.getId());
        response.setVehicleNumber(vehicle.getVehicleNumber());
        response.setStationId(station.getId());
        response.setStationName(station.getStationName());
        response.setStatus(session.getStatus());
        response.setStartingCharge(roundTwoDecimals(startingCharge));
        response.setCurrentCharge(Math.min(roundTwoDecimals(targetCharge), roundTwoDecimals(currentCharge)));
        response.setTargetCharge(roundTwoDecimals(targetCharge));
        response.setChargingPower(session.getChargingPower());
        response.setEnergyDeliveredKWh(roundTwoDecimals(Math.max(0.0, session.getEnergyDelivered())));
        response.setRemainingEnergyKWh(roundTwoDecimals(remainingEnergyKWh));
        response.setElapsedSeconds(elapsedSeconds);
        response.setEstimatedRemainingSeconds(estimatedRemainingSeconds);
        response.setStartedAt(session.getStartedAt());
        response.setLastUpdatedAt(session.getLastUpdatedAt());
        response.setCompletedAt(session.getCompletedAt());
        return response;
    }

    private long calculateElapsedSeconds(ChargingSession session, LocalDateTime now) {
        if (session.getStartedAt() == null || STATUS_SCHEDULED.equalsIgnoreCase(session.getStatus())) {
            return 0L;
        }
        LocalDateTime endTime = session.getCompletedAt() != null
                ? session.getCompletedAt()
                : now;
        return Math.max(0L, Duration.between(session.getStartedAt(), endTime).getSeconds());
    }

    private double resolveStartingCharge(ChargingSession session, Vehicle vehicle) {
        return session.getStartingCharge() != null
                ? session.getStartingCharge()
                : vehicle.getCurrentCharge();
    }

    private double resolveTargetCharge(ChargingSession session, Vehicle vehicle) {
        double target = session.getTargetCharge() != null
                ? session.getTargetCharge()
                : vehicle.getTargetCharge();
        return Math.min(100.0, Math.max(0.0, target));
    }

    private double getEffectiveTimeMultiplier() {
        return timeMultiplier > 0 ? timeMultiplier : 1.0;
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
