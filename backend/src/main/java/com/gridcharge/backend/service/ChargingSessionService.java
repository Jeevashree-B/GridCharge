package com.gridcharge.backend.service;

import com.gridcharge.backend.entity.ChargingSession;
import com.gridcharge.backend.entity.Vehicle;
import com.gridcharge.backend.entity.ChargingStation;

import com.gridcharge.backend.repository.ChargingSessionRepository;
import com.gridcharge.backend.repository.VehicleRepository;
import com.gridcharge.backend.repository.ChargingStationRepository;
import com.gridcharge.backend.dto.ChargingSessionRequest;
import com.gridcharge.backend.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChargingSessionService {

    private final ChargingSessionRepository sessionRepository;
    private final VehicleRepository vehicleRepository;
    private final ChargingStationRepository stationRepository;

    public ChargingSessionService(
            ChargingSessionRepository sessionRepository,
            VehicleRepository vehicleRepository,
            ChargingStationRepository stationRepository) {

        this.sessionRepository = sessionRepository;
        this.vehicleRepository = vehicleRepository;
        this.stationRepository = stationRepository;
    }

public ChargingSession addSession(ChargingSessionRequest request) {

    Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Vehicle not found"));

    ChargingStation station = stationRepository.findById(request.getStationId())
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Charging station not found"));

    ChargingSession session = new ChargingSession();

    session.setVehicle(vehicle);
    session.setChargingStation(station);
    session.setStartingCharge(request.getStartingCharge());
    session.setTargetCharge(request.getTargetCharge());
    session.setChargingPower(request.getChargingPower());
    session.setEnergyDelivered(request.getEnergyDelivered());
    session.setStatus(request.getStatus());

    return sessionRepository.save(session);
}

    public List<ChargingSession> getAllSessions() {
        return sessionRepository.findAll();
    }

    public ChargingSession updateSession(
            Long id, ChargingSession updatedSession) {

        ChargingSession existingSession = sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging session not found with ID: " + id));

        existingSession.setStartingCharge(
                updatedSession.getStartingCharge());

        existingSession.setTargetCharge(
                updatedSession.getTargetCharge());

        existingSession.setChargingPower(
                updatedSession.getChargingPower());

        existingSession.setEnergyDelivered(
                updatedSession.getEnergyDelivered());

        existingSession.setStatus(updatedSession.getStatus());

        return sessionRepository.save(existingSession);
    }

    public void deleteSession(Long id) {

        ChargingSession existingSession = sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging session not found with ID: " + id));

        sessionRepository.delete(existingSession);
    }
}