
package com.gridcharge.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class ChargingSessionRequest {

    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;

    @NotNull(message = "Charging station ID is required")
    private Long stationId;

    @NotNull(message = "Target charge is required")
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private Double targetCharge;

    @NotNull(message = "Charging power is required")
    @DecimalMin("0.1")
    private Double chargingPower;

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
}
