package com.gridcharge.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

public class ChargingSessionRequest {

    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;

    @NotNull(message = "Charging station ID is required")
    private Long stationId;

    @NotNull(message = "Starting charge is required")
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private Double startingCharge;

    @NotNull(message = "Target charge is required")
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private Double targetCharge;

    @NotNull(message = "Charging power is required")
    @DecimalMin("0.1")
    private Double chargingPower;

    @NotNull(message = "Energy delivered is required")
    @DecimalMin("0.0")
    private Double energyDelivered;

    @NotBlank(message = "Status is required")
    private String status;

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public Double getStartingCharge() {
        return startingCharge;
    }

    public void setStartingCharge(Double startingCharge) {
        this.startingCharge = startingCharge;
    }

    public Double getTargetCharge() {
        return targetCharge;
    }

    public void setTargetCharge(Double targetCharge) {
        this.targetCharge = targetCharge;
    }

    public Double getChargingPower() {
        return chargingPower;
    }

    public void setChargingPower(Double chargingPower) {
        this.chargingPower = chargingPower;
    }

    public Double getEnergyDelivered() {
        return energyDelivered;
    }

    public void setEnergyDelivered(Double energyDelivered) {
        this.energyDelivered = energyDelivered;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}