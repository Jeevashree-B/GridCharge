package com.gridcharge.backend.dto;

import java.time.LocalDateTime;

/**
 * Response payload representing the real-time or final progress of a charging session.
 */
public class ChargingSessionProgressResponse {

    private Long sessionId;
    private Long vehicleId;
    private String vehicleNumber;
    private Long stationId;
    private String stationName;
    private String status;
    private double startingCharge;
    private double currentCharge;
    private double targetCharge;
    private double chargingPower;
    private double energyDeliveredKWh;
    private double remainingEnergyKWh;
    private long elapsedSeconds;
    private long estimatedRemainingSeconds;
    private LocalDateTime startedAt;
    private LocalDateTime lastUpdatedAt;
    private LocalDateTime completedAt;

    public ChargingSessionProgressResponse() {
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getStartingCharge() {
        return startingCharge;
    }

    public void setStartingCharge(double startingCharge) {
        this.startingCharge = startingCharge;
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

    public double getChargingPower() {
        return chargingPower;
    }

    public void setChargingPower(double chargingPower) {
        this.chargingPower = chargingPower;
    }

    public double getEnergyDeliveredKWh() {
        return energyDeliveredKWh;
    }

    public void setEnergyDeliveredKWh(double energyDeliveredKWh) {
        this.energyDeliveredKWh = energyDeliveredKWh;
    }

    public double getRemainingEnergyKWh() {
        return remainingEnergyKWh;
    }

    public void setRemainingEnergyKWh(double remainingEnergyKWh) {
        this.remainingEnergyKWh = remainingEnergyKWh;
    }

    public long getElapsedSeconds() {
        return elapsedSeconds;
    }

    public void setElapsedSeconds(long elapsedSeconds) {
        this.elapsedSeconds = elapsedSeconds;
    }

    public long getEstimatedRemainingSeconds() {
        return estimatedRemainingSeconds;
    }

    public void setEstimatedRemainingSeconds(long estimatedRemainingSeconds) {
        this.estimatedRemainingSeconds = estimatedRemainingSeconds;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setLastUpdatedAt(LocalDateTime lastUpdatedAt) {
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
