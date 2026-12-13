package com.gridcharge.backend.dto;

import java.time.LocalDateTime;

public class ChargingScheduleItem {

    private Long vehicleId;
    private String vehicleNumber;

    private Long stationId;
    private String stationName;

    private double allocatedPower;

    private double currentCharge;
    private double targetCharge;
    private double energyRequiredKWh;
    private LocalDateTime departureTime;

    private LocalDateTime estimatedCompletionTime;
    private boolean canFinishBeforeDeparture;

    private double estimatedChargingTimeMinutes;

    private String status;

    private String reason;

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public double getAllocatedPower() {
        return allocatedPower;
    }

    public void setAllocatedPower(double allocatedPower) {
        this.allocatedPower = allocatedPower;
    }

    public double getCurrentCharge() {
        return currentCharge;
    }

    public void setCurrentCharge(double currentCharge) {
        this.currentCharge = currentCharge;
    }

    public double getTargetCharge() {
        return targetCharge;
    }

    public void setTargetCharge(double targetCharge) {
        this.targetCharge = targetCharge;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getEnergyRequiredKWh() {
    return energyRequiredKWh;
}

public void setEnergyRequiredKWh(double energyRequiredKWh) {
    this.energyRequiredKWh = energyRequiredKWh;
}

public double getEstimatedChargingTimeMinutes() {
    return estimatedChargingTimeMinutes;
}

public void setEstimatedChargingTimeMinutes(
        double estimatedChargingTimeMinutes) {
    this.estimatedChargingTimeMinutes = estimatedChargingTimeMinutes;
}

public LocalDateTime getEstimatedCompletionTime() {
    return estimatedCompletionTime;
}

public void setEstimatedCompletionTime(
        LocalDateTime estimatedCompletionTime) {
    this.estimatedCompletionTime = estimatedCompletionTime;
}

public boolean isCanFinishBeforeDeparture() {
    return canFinishBeforeDeparture;
}

public void setCanFinishBeforeDeparture(
        boolean canFinishBeforeDeparture) {
    this.canFinishBeforeDeparture = canFinishBeforeDeparture;
}
public String getReason() {
    return reason;
}

public void setReason(String reason) {
    this.reason = reason;
}
}