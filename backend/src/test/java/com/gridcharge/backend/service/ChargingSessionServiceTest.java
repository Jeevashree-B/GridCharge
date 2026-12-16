package com.gridcharge.backend.service;

import com.gridcharge.backend.dto.ChargingSessionProgressResponse;
import com.gridcharge.backend.entity.ChargingSession;
import com.gridcharge.backend.entity.ChargingStation;
import com.gridcharge.backend.entity.GridCapacity;
import com.gridcharge.backend.entity.Vehicle;
import com.gridcharge.backend.repository.ChargingSessionRepository;
import com.gridcharge.backend.repository.ChargingStationRepository;
import com.gridcharge.backend.repository.GridCapacityRepository;
import com.gridcharge.backend.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChargingSessionServiceTest {

    @Mock
    private ChargingSessionRepository sessionRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ChargingStationRepository stationRepository;

    @Mock
    private GridCapacityRepository gridCapacityRepository;

    private ChargingSessionService chargingSessionService;

    @BeforeEach
    void setUp() {
        chargingSessionService = new ChargingSessionService(
                sessionRepository,
                vehicleRepository,
                stationRepository,
                gridCapacityRepository);
        setField(chargingSessionService, "timeMultiplier", 1.0);
    }

    @Test
    void startSession_whenValidScheduledSession_startsAndMarksStationAndVehicle() {
        Vehicle vehicle = createVehicle(1L, "EV-101", 60.0, 20.0, 80.0, "AVAILABLE");
        ChargingStation station = createStation(10L, "Bay-A1", 50.0, "CCS2", "AVAILABLE");
        GridCapacity gridCapacity = createGridCapacity(1L, "Main Depot", 100.0);
        ChargingSession session = createSession(100L, vehicle, station, 20.0, 20.0, 80.0, 30.0, 0.0, "SCHEDULED");

        when(sessionRepository.findWithLockById(100L)).thenReturn(Optional.of(session));
        when(sessionRepository.existsByChargingStation_IdAndStatusIgnoreCaseAndIdNot(10L, "IN_PROGRESS", 100L))
                .thenReturn(false);
        when(sessionRepository.existsByVehicle_IdAndStatusIgnoreCaseAndIdNot(1L, "IN_PROGRESS", 100L))
                .thenReturn(false);
        when(gridCapacityRepository.findAllOrderByIdWithLock()).thenReturn(List.of(gridCapacity));
        when(sessionRepository.findByStatusIgnoreCase("IN_PROGRESS")).thenReturn(List.of());
        when(stationRepository.save(any(ChargingStation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        when(sessionRepository.save(any(ChargingSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ChargingSession started = chargingSessionService.startSession(100L);

        assertEquals("IN_PROGRESS", started.getStatus());
        assertEquals(20.0, started.getStartingCharge());
        assertEquals(20.0, started.getCurrentCharge());
        assertEquals(0.0, started.getEnergyDelivered());
        assertNotNull(started.getStartedAt());
        assertNotNull(started.getLastUpdatedAt());
        assertNull(started.getCompletedAt());

        assertEquals("OCCUPIED", station.getStatus());
        assertEquals("CHARGING", vehicle.getStatus());

        verify(stationRepository).save(station);
        verify(vehicleRepository).save(vehicle);
        verify(sessionRepository).save(session);
    }

    @Test
    void startSession_whenStationUnavailable_throwsIllegalArgumentException() {
        Vehicle vehicle = createVehicle(1L, "EV-102", 60.0, 25.0, 80.0, "AVAILABLE");
        ChargingStation station = createStation(10L, "Bay-A2", 50.0, "CCS2", "OCCUPIED");
        ChargingSession session = createSession(101L, vehicle, station, 25.0, 25.0, 80.0, 30.0, 0.0, "SCHEDULED");

        when(sessionRepository.findWithLockById(101L)).thenReturn(Optional.of(session));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> chargingSessionService.startSession(101L));

        assertEquals("Charging station is not available", ex.getMessage());
        assertEquals("SCHEDULED", session.getStatus());
        verify(sessionRepository, never()).save(any());
        verify(vehicleRepository, never()).save(any());
        verify(stationRepository, never()).save(any());
    }

    @Test
    void startSession_whenGridCapacityExceeded_throwsIllegalArgumentException() {
        Vehicle vehicle = createVehicle(1L, "EV-103", 60.0, 20.0, 80.0, "AVAILABLE");
        ChargingStation station = createStation(10L, "Bay-A3", 50.0, "CCS2", "AVAILABLE");
        GridCapacity gridCapacity = createGridCapacity(1L, "Main Depot", 100.0);

        ChargingSession sessionToStart = createSession(102L, vehicle, station, 20.0, 20.0, 80.0, 30.0, 0.0,
                "SCHEDULED");

        Vehicle activeVehicle = createVehicle(2L, "EV-200", 80.0, 40.0, 90.0, "CHARGING");
        ChargingStation activeStation = createStation(20L, "Bay-B1", 100.0, "CCS2", "OCCUPIED");
        ChargingSession activeSession = createSession(200L, activeVehicle, activeStation, 40.0, 45.0, 90.0, 80.0, 4.0,
                "IN_PROGRESS");

        when(sessionRepository.findWithLockById(102L)).thenReturn(Optional.of(sessionToStart));
        when(sessionRepository.existsByChargingStation_IdAndStatusIgnoreCaseAndIdNot(10L, "IN_PROGRESS", 102L))
                .thenReturn(false);
        when(sessionRepository.existsByVehicle_IdAndStatusIgnoreCaseAndIdNot(1L, "IN_PROGRESS", 102L))
                .thenReturn(false);
        when(gridCapacityRepository.findAllOrderByIdWithLock()).thenReturn(List.of(gridCapacity));
        when(sessionRepository.findByStatusIgnoreCase("IN_PROGRESS")).thenReturn(List.of(activeSession));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> chargingSessionService.startSession(102L));

        assertEquals("Active charging power would exceed depot grid capacity", ex.getMessage());
        assertEquals("SCHEDULED", sessionToStart.getStatus());
        verify(sessionRepository, never()).save(any());
        verify(vehicleRepository, never()).save(any());
        verify(stationRepository, never()).save(any());
    }

    @Test
    void getSessionProgress_whenActive_updatesVehicleCurrentChargeAndEnergyDelivered() {
        Vehicle vehicle = createVehicle(1L, "EV-104", 60.0, 20.0, 80.0, "CHARGING");
        ChargingStation station = createStation(10L, "Bay-A4", 50.0, "CCS2", "OCCUPIED");
        LocalDateTime thirtyMinutesAgo = LocalDateTime.now().minusMinutes(30);

        ChargingSession session = createSession(103L, vehicle, station, 20.0, 20.0, 80.0, 30.0, 0.0, "IN_PROGRESS");
        session.setStartedAt(thirtyMinutesAgo);
        session.setLastUpdatedAt(thirtyMinutesAgo);

        when(sessionRepository.findWithLockById(103L)).thenReturn(Optional.of(session));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        when(sessionRepository.save(any(ChargingSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ChargingSessionProgressResponse progress = chargingSessionService.getSessionProgress(103L);

        assertEquals("IN_PROGRESS", progress.getStatus());
        assertTrue(progress.getCurrentCharge() >= 44.99 && progress.getCurrentCharge() <= 45.2,
                "Expected ~45.0% after 30 min at 30 kW on 60 kWh battery, got: " + progress.getCurrentCharge());
        assertTrue(progress.getEnergyDeliveredKWh() >= 14.99 && progress.getEnergyDeliveredKWh() <= 15.1);
        assertTrue(progress.getElapsedSeconds() >= 1800);

        assertTrue(vehicle.getCurrentCharge() >= 44.99 && vehicle.getCurrentCharge() < 80.0);
        assertEquals("CHARGING", vehicle.getStatus());
        assertEquals("OCCUPIED", station.getStatus());

        verify(vehicleRepository).save(vehicle);
        verify(sessionRepository).save(session);
        verify(stationRepository, never()).save(any());
    }

    @Test
    void getSessionProgress_whenTargetChargeReached_completesSessionAndFreesResources() {
        Vehicle vehicle = createVehicle(1L, "EV-105", 60.0, 50.0, 80.0, "CHARGING");
        ChargingStation station = createStation(10L, "Bay-A5", 50.0, "CCS2", "OCCUPIED");
        LocalDateTime twoHoursAgo = LocalDateTime.now().minusHours(2);

        ChargingSession session = createSession(104L, vehicle, station, 50.0, 50.0, 80.0, 30.0, 0.0, "IN_PROGRESS");
        session.setStartedAt(twoHoursAgo);
        session.setLastUpdatedAt(twoHoursAgo);

        when(sessionRepository.findWithLockById(104L)).thenReturn(Optional.of(session));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        when(stationRepository.save(any(ChargingStation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(sessionRepository.save(any(ChargingSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ChargingSessionProgressResponse progress = chargingSessionService.getSessionProgress(104L);

        assertEquals("COMPLETED", progress.getStatus());
        assertEquals(80.0, progress.getCurrentCharge());
        assertEquals(18.0, progress.getEnergyDeliveredKWh());
        assertEquals(0.0, progress.getRemainingEnergyKWh());
        assertEquals(0L, progress.getEstimatedRemainingSeconds());
        assertNotNull(progress.getCompletedAt());

        assertEquals("COMPLETED", session.getStatus());
        assertEquals(80.0, session.getCurrentCharge());
        assertEquals(80.0, vehicle.getCurrentCharge());
        assertEquals("AVAILABLE", vehicle.getStatus());
        assertEquals("AVAILABLE", station.getStatus());

        verify(vehicleRepository).save(vehicle);
        verify(stationRepository).save(station);
        verify(sessionRepository).save(session);
    }

    @Test
    void stopSession_whenInProgress_savesFinalProgressCancelsAndFreesResources() {
        Vehicle vehicle = createVehicle(1L, "EV-106", 60.0, 20.0, 80.0, "CHARGING");
        ChargingStation station = createStation(10L, "Bay-A6", 50.0, "CCS2", "OCCUPIED");
        LocalDateTime tenMinutesAgo = LocalDateTime.now().minusMinutes(10);

        ChargingSession session = createSession(105L, vehicle, station, 20.0, 20.0, 80.0, 30.0, 0.0, "IN_PROGRESS");
        session.setStartedAt(tenMinutesAgo);
        session.setLastUpdatedAt(tenMinutesAgo);

        when(sessionRepository.findWithLockById(105L)).thenReturn(Optional.of(session));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        when(stationRepository.save(any(ChargingStation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(sessionRepository.save(any(ChargingSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ChargingSession stopped = chargingSessionService.stopSession(105L);

        assertEquals("CANCELLED", stopped.getStatus());
        assertNotNull(stopped.getCompletedAt());
        assertTrue(stopped.getEnergyDelivered() >= 4.99);
        assertTrue(stopped.getCurrentCharge() > 20.0 && stopped.getCurrentCharge() < 80.0);

        assertTrue(vehicle.getCurrentCharge() > 20.0 && vehicle.getCurrentCharge() < 80.0);
        assertEquals("AVAILABLE", vehicle.getStatus());
        assertEquals("AVAILABLE", station.getStatus());

        verify(vehicleRepository, atLeastOnce()).save(vehicle);
        verify(stationRepository).save(station);
        verify(sessionRepository, atLeastOnce()).save(session);
    }

    @Test
    void getSessionProgress_neverExceedsSessionTargetChargeEvenAfterLongElapsedTime() {
        Vehicle vehicle = createVehicle(1L, "EV-107", 50.0, 70.0, 90.0, "CHARGING");
        ChargingStation station = createStation(10L, "Bay-A7", 50.0, "CCS2", "OCCUPIED");
        LocalDateTime fiveHoursAgo = LocalDateTime.now().minusHours(5);

        // Session target (75%) is intentionally below vehicle target (90%)
        ChargingSession session = createSession(106L, vehicle, station, 70.0, 70.0, 75.0, 50.0, 0.0, "IN_PROGRESS");
        session.setStartedAt(fiveHoursAgo);
        session.setLastUpdatedAt(fiveHoursAgo);

        when(sessionRepository.findWithLockById(106L)).thenReturn(Optional.of(session));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        when(stationRepository.save(any(ChargingStation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(sessionRepository.save(any(ChargingSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ChargingSessionProgressResponse progress = chargingSessionService.getSessionProgress(106L);

        assertEquals("COMPLETED", progress.getStatus());
        assertEquals(75.0, progress.getCurrentCharge());
        assertEquals(2.5, progress.getEnergyDeliveredKWh());
        assertEquals(75.0, session.getCurrentCharge());
        assertEquals(75.0, vehicle.getCurrentCharge());
        assertTrue(vehicle.getCurrentCharge() <= session.getTargetCharge());
        assertEquals("AVAILABLE", vehicle.getStatus());
        assertEquals("AVAILABLE", station.getStatus());
    }

    @Test
    void cancelScheduledSession_whenScheduled_cancelsSession() {
        Vehicle vehicle = createVehicle(
                1L, "EV-108", 60.0, 30.0, 80.0, "AVAILABLE");
        ChargingStation station = createStation(
                10L, "Bay-A8", 50.0, "CCS2", "AVAILABLE");

        ChargingSession session = createSession(
                107L, vehicle, station,
                30.0, 30.0, 80.0, 30.0, 0.0, "SCHEDULED");

        when(sessionRepository.findById(107L))
                .thenReturn(Optional.of(session));
        when(sessionRepository.save(any(ChargingSession.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ChargingSession cancelled = chargingSessionService.cancelScheduledSession(107L);

        assertEquals("CANCELLED", cancelled.getStatus());
        assertNotNull(cancelled.getCompletedAt());
        assertNotNull(cancelled.getLastUpdatedAt());

        // Vehicle and station should remain available.
        assertEquals("AVAILABLE", vehicle.getStatus());
        assertEquals("AVAILABLE", station.getStatus());

        verify(sessionRepository).save(session);
        verify(vehicleRepository, never()).save(any());
        verify(stationRepository, never()).save(any());
    }

    @Test
    void cancelScheduledSession_whenInProgress_throwsIllegalArgumentException() {
        Vehicle vehicle = createVehicle(
                1L, "EV-109", 60.0, 30.0, 80.0, "CHARGING");
        ChargingStation station = createStation(
                10L, "Bay-A9", 50.0, "CCS2", "OCCUPIED");

        ChargingSession session = createSession(
                108L, vehicle, station,
                30.0, 30.0, 80.0, 30.0, 0.0, "IN_PROGRESS");

        when(sessionRepository.findById(108L))
                .thenReturn(Optional.of(session));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> chargingSessionService.cancelScheduledSession(108L));

        assertEquals(
                "Only a SCHEDULED charging session can be cancelled",
                ex.getMessage());

        assertEquals("IN_PROGRESS", session.getStatus());
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void cancelScheduledSession_whenSessionNotFound_throwsException() {
        when(sessionRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> chargingSessionService.cancelScheduledSession(999L));

        verify(sessionRepository, never()).save(any());
    }

    private Vehicle createVehicle(
            Long id,
            String vehicleNumber,
            double batteryCapacity,
            double currentCharge,
            double targetCharge,
            String status) {

        Vehicle vehicle = new Vehicle(vehicleNumber, batteryCapacity, currentCharge, targetCharge, status);
        setField(vehicle, "id", id);
        return vehicle;
    }

    private ChargingStation createStation(
            Long id,
            String stationName,
            double powerCapacity,
            String connectorType,
            String status) {

        ChargingStation station = new ChargingStation(stationName, powerCapacity, connectorType, status);
        setField(station, "id", id);
        return station;
    }

    private GridCapacity createGridCapacity(Long id, String depotName, double maximumCapacity) {
        GridCapacity gridCapacity = new GridCapacity(depotName, maximumCapacity);
        setField(gridCapacity, "id", id);
        return gridCapacity;
    }

    private ChargingSession createSession(
            Long id,
            Vehicle vehicle,
            ChargingStation station,
            Double startingCharge,
            Double currentCharge,
            Double targetCharge,
            double chargingPower,
            double energyDelivered,
            String status) {

        ChargingSession session = new ChargingSession();
        setField(session, "id", id);
        session.setVehicle(vehicle);
        session.setChargingStation(station);
        session.setStartingCharge(startingCharge);
        session.setCurrentCharge(currentCharge);
        session.setTargetCharge(targetCharge);
        session.setChargingPower(chargingPower);
        session.setEnergyDelivered(energyDelivered);
        session.setStatus(status);
        return session;
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to set field '" + fieldName + "'", e);
        }
    }
}
