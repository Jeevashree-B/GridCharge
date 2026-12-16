package com.gridcharge.backend.controller;

import com.gridcharge.backend.dto.ChargingSessionProgressResponse;
import com.gridcharge.backend.dto.ChargingSessionRequest;
import com.gridcharge.backend.entity.ChargingSession;
import com.gridcharge.backend.service.ChargingSessionService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/charging-sessions")
public class ChargingSessionController {

    private final ChargingSessionService sessionService;

    public ChargingSessionController(
            ChargingSessionService sessionService) {

        this.sessionService = sessionService;
    }

    @PostMapping
    public ChargingSession addSession(
            @Valid @RequestBody ChargingSessionRequest request) {

        return sessionService.addSession(request);
    }

    @GetMapping
    public List<ChargingSession> getAllSessions() {
        return sessionService.getAllSessions();
    }

    @GetMapping("/active")
    public List<ChargingSession> getActiveSessions() {
        return sessionService.getActiveSessions();
    }

    @GetMapping("/{id}/progress")
    public ChargingSessionProgressResponse getSessionProgress(
            @PathVariable Long id) {

        return sessionService.getSessionProgress(id);
    }

    @PostMapping("/{id}/start")
    public ChargingSession startSession(@PathVariable Long id) {
        return sessionService.startSession(id);
    }

    @PostMapping("/{id}/cancel")
    public ChargingSession cancelScheduledSession(@PathVariable Long id) {
        return sessionService.cancelScheduledSession(id);
    }

    @PostMapping("/{id}/stop")
    public ChargingSession stopSession(@PathVariable Long id) {
        return sessionService.stopSession(id);
    }

    @PutMapping("/{id}")
    public ChargingSession updateSession(
            @PathVariable Long id,
            @Valid @RequestBody ChargingSession session) {

        return sessionService.updateSession(id, session);
    }

    @DeleteMapping("/{id}")
    public String deleteSession(@PathVariable Long id) {

        sessionService.deleteSession(id);

        return "Charging session deleted successfully";
    }
}