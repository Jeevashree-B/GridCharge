package com.gridcharge.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String vehicleNumber;

    private double batteryCapacity;

    private double currentCharge;

    private double targetCharge;

    private String status;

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
}