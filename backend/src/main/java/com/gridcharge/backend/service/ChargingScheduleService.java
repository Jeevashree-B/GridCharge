
package com.gridcharge.backend.service;

import com.gridcharge.backend.repository.VehicleRepository;
import com.gridcharge.backend.repository.ChargingStationRepository;
import com.gridcharge.backend.repository.GridCapacityRepository;
import com.gridcharge.backend.repository.ChargingSessionRepository;

import org.springframework.stereotype.Service;

import com.gridcharge.backend.entity.Vehicle;
import com.gridcharge.backend.entity.ChargingStation;
import com.gridcharge.backend.entity.GridCapacity;

import com.gridcharge.backend.dto.ChargingScheduleItem;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ChargingScheduleService {

    private final VehicleRepository vehicleRepository;
    private final ChargingStationRepository stationRepository;
    private final GridCapacityRepository gridCapacityRepository;
    private final ChargingSessionRepository sessionRepository;

    public ChargingScheduleService(
            VehicleRepository vehicleRepository,
            ChargingStationRepository stationRepository,
            GridCapacityRepository gridCapacityRepository,
            ChargingSessionRepository sessionRepository) {

        this.vehicleRepository = vehicleRepository;
        this.stationRepository = stationRepository;
        this.gridCapacityRepository = gridCapacityRepository;
        this.sessionRepository = sessionRepository;
    }

    public List<ChargingScheduleItem> generateSchedule() {

        List<ChargingScheduleItem> schedule = new ArrayList<>();

        // Step 1: Get all vehicles
        List<Vehicle> vehicles = vehicleRepository.findAll();

        // Step 2: Sort vehicles by departure time
        vehicles.sort(
            Comparator.comparing(
                Vehicle::getDepartureTime,
                Comparator.nullsLast(Comparator.naturalOrder())
            )
        );

        // Step 3: Get available and unoccupied charging stations
        List<ChargingStation> stations = stationRepository.findAll()
                .stream()
                .filter(station ->
                        "AVAILABLE".equalsIgnoreCase(station.getStatus()))
                .filter(station ->
                        !sessionRepository.existsByChargingStation_IdAndStatusIgnoreCase(
                                station.getId(), "IN_PROGRESS"))
                .toList();

        // Step 4: Get grid capacity
        List<GridCapacity> gridCapacities =
                gridCapacityRepository.findAll();

        if (gridCapacities.isEmpty() || stations.isEmpty()) {
            return schedule;
        }

        double remainingGridPower =
                gridCapacities.get(0).getMaximumCapacity();

        // Step 5: Assign vehicles to stations
        int stationIndex = 0;

        for (Vehicle vehicle : vehicles) {

            if (vehicle.getCurrentCharge() >= vehicle.getTargetCharge()) {
                continue;
            }

            if (remainingGridPower <= 0) {
                break;
            }

            if (stationIndex >= stations.size()) {
                break;
            }

            ChargingStation station = stations.get(stationIndex);

            double allocatedPower = Math.min(
                    station.getPowerCapacity(),
                    remainingGridPower
            );

            if (allocatedPower <= 0) {
                continue;
            }

            ChargingScheduleItem item = new ChargingScheduleItem();

            item.setVehicleId(vehicle.getId());
            item.setVehicleNumber(vehicle.getVehicleNumber());

            item.setStationId(station.getId());
            item.setStationName(station.getStationName());

            item.setAllocatedPower(allocatedPower);

            item.setCurrentCharge(vehicle.getCurrentCharge());
            item.setTargetCharge(vehicle.getTargetCharge());

            double energyRequired =
        vehicle.getBatteryCapacity()
        * (vehicle.getTargetCharge() - vehicle.getCurrentCharge())
        / 100.0;

item.setEnergyRequiredKWh(energyRequired);

double chargingTimeHours = energyRequired / allocatedPower;

double chargingTimeMinutes = chargingTimeHours * 60;

double roundedChargingTime =
        Math.round(chargingTimeMinutes * 100.0) / 100.0;

item.setEstimatedChargingTimeMinutes(roundedChargingTime);

// Calculate estimated completion time
LocalDateTime completionTime =
        LocalDateTime.now().plusSeconds(
                Math.round(roundedChargingTime * 60)
        );

item.setEstimatedCompletionTime(completionTime);

// Check whether charging finishes before departure
boolean canFinishOnTime =
        vehicle.getDepartureTime() == null
        || !completionTime.isAfter(vehicle.getDepartureTime());

// Handle vehicles that cannot finish before departure
if (!canFinishOnTime) {

    item.setStationId(null);
    item.setStationName(null);
    item.setAllocatedPower(0);

    item.setCanFinishBeforeDeparture(false);
    item.setDepartureTime(vehicle.getDepartureTime());

    item.setStatus("DEADLINE_MISSED");
    item.setReason(
        "Estimated completion is after departure time"
    );
    schedule.add(item);

    continue;
}

item.setCanFinishBeforeDeparture(true);

            item.setDepartureTime(vehicle.getDepartureTime());

            item.setStatus("SCHEDULED");

            schedule.add(item);

            remainingGridPower -= allocatedPower;

            stationIndex++;
        }

        return schedule;
    }
}
