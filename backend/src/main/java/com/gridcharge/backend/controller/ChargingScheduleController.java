package com.gridcharge.backend.controller;

import com.gridcharge.backend.dto.ChargingScheduleItem;
import com.gridcharge.backend.service.ChargingScheduleService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/charging-schedule")
public class ChargingScheduleController {

    private final ChargingScheduleService scheduleService;

    public ChargingScheduleController(
            ChargingScheduleService scheduleService) {

        this.scheduleService = scheduleService;
    }

    @GetMapping
    public List<ChargingScheduleItem> generateSchedule() {

        return scheduleService.generateSchedule();
    }
}