
package com.gridcharge.backend.controller;

import com.gridcharge.backend.entity.Vehicle;
import com.gridcharge.backend.service.VehicleService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public Vehicle addVehicle(@Valid @RequestBody Vehicle vehicle) {
        return vehicleService.addVehicle(vehicle);
    }

    @GetMapping
    public List<Vehicle> getAllVehicles() {
        return vehicleService.getAllVehicles();
    }

    @PutMapping("/{id}")
    public Vehicle updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody Vehicle vehicle) {

        return vehicleService.updateVehicle(id, vehicle);
    }


@DeleteMapping("/{id}")
public String deleteVehicle(@PathVariable Long id) {

    vehicleService.deleteVehicle(id);

    return "Vehicle deleted successfully";
}

}
