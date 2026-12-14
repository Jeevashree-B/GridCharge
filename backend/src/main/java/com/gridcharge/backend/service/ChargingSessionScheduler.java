package com.gridcharge.backend.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically advances active charging sessions and completes sessions
 * that have reached their target battery percentage.
 */
@Component
@ConditionalOnProperty(
        name = "gridcharge.simulation.scheduler.enabled",
        havingValue = "true"
)
public class ChargingSessionScheduler {

    private final ChargingSessionService chargingSessionService;

    public ChargingSessionScheduler(ChargingSessionService chargingSessionService) {
        this.chargingSessionService = chargingSessionService;
    }

    @Scheduled(fixedDelayString = "${gridcharge.simulation.tick-ms:5000}")
    public void tickActiveSessions() {
        chargingSessionService.getActiveSessions();
    }
}
