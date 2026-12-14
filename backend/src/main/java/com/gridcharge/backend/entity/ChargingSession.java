
package com.gridcharge.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "charging_sessions")
public class ChargingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne
    @JoinColumn(name = "station_id", nullable = false)
    private ChargingStation chargingStation;

    @NotNull(message = "Starting charge is required")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    private Double startingCharge;

    @NotNull(message = "Target charge is required")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    private Double targetCharge;

    @DecimalMin(value = "0.1",
            message = "Charging power must be greater than zero")
    private double chargingPower;

    @DecimalMin(value = "0.0",
            message = "Energy delivered cannot be negative")
    private double energyDelivered;

    private Double currentCharge;

    private String status;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private LocalDateTime lastUpdatedAt;

    public ChargingSession() {
    }

    public Long getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public ChargingStation getChargingStation() {
        return chargingStation;
    }

    public void setChargingStation(ChargingStation chargingStation) {
        this.chargingStation = chargingStation;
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

    public double getChargingPower() {
        return chargingPower;
    }

    public void setChargingPower(double chargingPower) {
        this.chargingPower = chargingPower;
    }

    public double getEnergyDelivered() {
        return energyDelivered;
    }

    public void setEnergyDelivered(double energyDelivered) {
        this.energyDelivered = energyDelivered;
    }

    public Double getCurrentCharge() {
        return currentCharge;
    }

    public void setCurrentCharge(Double currentCharge) {
        this.currentCharge = currentCharge;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(LocalDateTime lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }
}
