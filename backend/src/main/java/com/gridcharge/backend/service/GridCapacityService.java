package com.gridcharge.backend.service;

import com.gridcharge.backend.entity.GridCapacity;
import com.gridcharge.backend.repository.GridCapacityRepository;
import com.gridcharge.backend.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GridCapacityService {

    private final GridCapacityRepository gridCapacityRepository;

    public GridCapacityService(
            GridCapacityRepository gridCapacityRepository) {

        this.gridCapacityRepository = gridCapacityRepository;
    }

    public GridCapacity addGridCapacity(GridCapacity gridCapacity) {
        return gridCapacityRepository.save(gridCapacity);
    }

    public List<GridCapacity> getAllGridCapacities() {
        return gridCapacityRepository.findAll();
    }

    public GridCapacity updateGridCapacity(
            Long id, GridCapacity updatedGridCapacity) {

        GridCapacity existingGridCapacity =
                gridCapacityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Grid capacity not found with ID: " + id));

        existingGridCapacity.setDepotName(
                updatedGridCapacity.getDepotName());

        existingGridCapacity.setMaximumCapacity(
                updatedGridCapacity.getMaximumCapacity());

        return gridCapacityRepository.save(existingGridCapacity);
    }

    public void deleteGridCapacity(Long id) {

        GridCapacity existingGridCapacity =
                gridCapacityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Grid capacity not found with ID: " + id));

        gridCapacityRepository.delete(existingGridCapacity);
    }
}