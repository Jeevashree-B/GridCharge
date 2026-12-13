package com.gridcharge.backend.service;

import com.gridcharge.backend.entity.ChargingStation;
import com.gridcharge.backend.repository.ChargingStationRepository;
import com.gridcharge.backend.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChargingStationService {

    private final ChargingStationRepository chargingStationRepository;

    public ChargingStationService(
            ChargingStationRepository chargingStationRepository) {

        this.chargingStationRepository = chargingStationRepository;
    }

    public ChargingStation addStation(ChargingStation station) {
        return chargingStationRepository.save(station);
    }

    public List<ChargingStation> getAllStations() {
        return chargingStationRepository.findAll();
    }

    public ChargingStation updateStation(Long id, ChargingStation updatedStation) {

        ChargingStation existingStation = chargingStationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging station not found with ID: " + id));

        existingStation.setStationName(updatedStation.getStationName());
        existingStation.setPowerCapacity(updatedStation.getPowerCapacity());
        existingStation.setConnectorType(updatedStation.getConnectorType());
        existingStation.setStatus(updatedStation.getStatus());

        return chargingStationRepository.save(existingStation);
    }

    public void deleteStation(Long id) {

        ChargingStation existingStation = chargingStationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Charging station not found with ID: " + id));

        chargingStationRepository.delete(existingStation);
    }
}