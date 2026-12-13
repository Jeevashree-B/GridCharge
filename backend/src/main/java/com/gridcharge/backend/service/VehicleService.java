package com.gridcharge.backend.service;

import com.gridcharge.backend.entity.Vehicle;
import com.gridcharge.backend.repository.VehicleRepository;
import com.gridcharge.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public Vehicle addVehicle(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }


    public Vehicle updateVehicle(Long id, Vehicle updatedVehicle) {

    Vehicle existingVehicle = vehicleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
        "Vehicle not found with ID: " + id));

    existingVehicle.setVehicleNumber(updatedVehicle.getVehicleNumber());
    existingVehicle.setBatteryCapacity(updatedVehicle.getBatteryCapacity());
    existingVehicle.setCurrentCharge(updatedVehicle.getCurrentCharge());
    existingVehicle.setTargetCharge(updatedVehicle.getTargetCharge());
    existingVehicle.setStatus(updatedVehicle.getStatus());
    existingVehicle.setDepartureTime(updatedVehicle.getDepartureTime());
    
    return vehicleRepository.save(existingVehicle);
    }


    public void deleteVehicle(Long id) {

    Vehicle existingVehicle = vehicleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
        "Vehicle not found with ID: " + id));
    vehicleRepository.delete(existingVehicle);
    }


}