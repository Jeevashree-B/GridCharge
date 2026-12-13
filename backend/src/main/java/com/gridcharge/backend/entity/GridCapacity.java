package com.gridcharge.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "grid_capacity")
public class GridCapacity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Depot name cannot be empty")
    private String depotName;

    @DecimalMin(value = "0.1",
            message = "Maximum capacity must be greater than zero")
    private double maximumCapacity;

    public GridCapacity() {
    }

    public GridCapacity(String depotName, double maximumCapacity) {
        this.depotName = depotName;
        this.maximumCapacity = maximumCapacity;
    }

    public Long getId() {
        return id;
    }

    public String getDepotName() {
        return depotName;
    }

    public void setDepotName(String depotName) {
        this.depotName = depotName;
    }

    public double getMaximumCapacity() {
        return maximumCapacity;
    }

    public void setMaximumCapacity(double maximumCapacity) {
        this.maximumCapacity = maximumCapacity;
    }
}