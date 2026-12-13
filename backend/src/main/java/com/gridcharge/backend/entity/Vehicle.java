package com.gridcharge.backend.entity;

import jakarta.persistence.*;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Vehicle number cannot be empty")
    private String vehicleNumber;

    @DecimalMin(value = "0.1", message = "Battery capacity must be greater than zero")
    private double batteryCapacity;

    @DecimalMin(value = "0.0", message = "Current charge cannot be below zero")
    @DecimalMax(value = "100.0", message = "Current charge cannot exceed 100")
    private double currentCharge;

    @DecimalMin(value = "0.0", message = "Target charge cannot be below zero")
    @DecimalMax(value = "100.0", message = "Target charge cannot exceed 100")
    private double targetCharge;

    private String status;

    private LocalDateTime departureTime;

     public Vehicle() {
    }

    public Vehicle(String vehicleNumber, double batteryCapacity,
               double currentCharge, double targetCharge, String status) {

    this.vehicleNumber = vehicleNumber;
    this.batteryCapacity = batteryCapacity;
    this.currentCharge = currentCharge;
    this.targetCharge = targetCharge;
    this.status = status;
}

public Long getId() {
    return id;
}

public String getVehicleNumber() {
    return vehicleNumber;
}

public void setVehicleNumber(String vehicleNumber) {
    this.vehicleNumber = vehicleNumber;
}

public double getBatteryCapacity() {
    return batteryCapacity;
}

public void setBatteryCapacity(double batteryCapacity) {
    this.batteryCapacity = batteryCapacity;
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

public String getStatus() {
    return status;
}

public void setStatus(String status) {
    this.status = status;
}
public LocalDateTime getDepartureTime() {
    return departureTime;
}

public void setDepartureTime(LocalDateTime departureTime) {
    this.departureTime = departureTime;
}
}