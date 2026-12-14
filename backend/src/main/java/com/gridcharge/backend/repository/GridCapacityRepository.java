package com.gridcharge.backend.repository;

import com.gridcharge.backend.entity.GridCapacity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GridCapacityRepository
        extends JpaRepository<GridCapacity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT g FROM GridCapacity g ORDER BY g.id ASC")
    List<GridCapacity> findAllOrderByIdWithLock();
}