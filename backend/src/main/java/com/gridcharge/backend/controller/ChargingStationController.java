package com.gridcharge.backend.controller;

import com.gridcharge.backend.entity.ChargingStation;
import com.gridcharge.backend.service.ChargingStationService;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/stations")
public class ChargingStationController {

    private final ChargingStationService chargingStationService;

    public ChargingStationController(
            ChargingStationService chargingStationService) {

        this.chargingStationService = chargingStationService;
    }

    @PostMapping
    public ChargingStation addStation(
            @Valid @RequestBody ChargingStation station) {

        return chargingStationService.addStation(station);
    }

    @GetMapping
    public List<ChargingStation> getAllStations() {
        return chargingStationService.getAllStations();
    }

    @PutMapping("/{id}")
    public ChargingStation updateStation(
            @PathVariable Long id,
            @Valid @RequestBody ChargingStation station) {

        return chargingStationService.updateStation(id, station);
    }

    @DeleteMapping("/{id}")
    public String deleteStation(@PathVariable Long id) {

        chargingStationService.deleteStation(id);

        return "Charging station deleted successfully";
    }
}