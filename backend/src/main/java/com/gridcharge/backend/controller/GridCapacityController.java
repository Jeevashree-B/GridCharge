package com.gridcharge.backend.controller;

import com.gridcharge.backend.entity.GridCapacity;
import com.gridcharge.backend.service.GridCapacityService;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/grid-capacity")
public class GridCapacityController {

    private final GridCapacityService gridCapacityService;

    public GridCapacityController(
            GridCapacityService gridCapacityService) {

        this.gridCapacityService = gridCapacityService;
    }

    @PostMapping
    public GridCapacity addGridCapacity(
            @Valid @RequestBody GridCapacity gridCapacity) {

        return gridCapacityService.addGridCapacity(gridCapacity);
    }

    @GetMapping
    public List<GridCapacity> getAllGridCapacities() {
        return gridCapacityService.getAllGridCapacities();
    }

    @PutMapping("/{id}")
    public GridCapacity updateGridCapacity(
            @PathVariable Long id,
            @Valid @RequestBody GridCapacity gridCapacity) {

        return gridCapacityService.updateGridCapacity(id, gridCapacity);
    }

    @DeleteMapping("/{id}")
    public String deleteGridCapacity(@PathVariable Long id) {

        gridCapacityService.deleteGridCapacity(id);

        return "Grid capacity deleted successfully";
    }
}