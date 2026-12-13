package com.gridcharge.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "charging_stations")
public class ChargingStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Station name cannot be empty")
    private String stationName;

    @DecimalMin(value = "0.1", message = "Power capacity must be greater than zero")
    private double powerCapacity;

    @NotBlank(message = "Connector type cannot be empty")
    private String connectorType;

    @NotBlank(message = "Station status cannot be empty")
    private String status;

    public ChargingStation() {
    }

    public ChargingStation(String stationName, double powerCapacity,
                           String connectorType, String status) {

        this.stationName = stationName;
        this.powerCapacity = powerCapacity;
        this.connectorType = connectorType;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String stationName) {
        this.stationName = stationName;
    }

    public double getPowerCapacity() {
        return powerCapacity;
    }

    public void setPowerCapacity(double powerCapacity) {
        this.powerCapacity = powerCapacity;
    }

    public String getConnectorType() {
        return connectorType;
    }

    public void setConnectorType(String connectorType) {
        this.connectorType = connectorType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}