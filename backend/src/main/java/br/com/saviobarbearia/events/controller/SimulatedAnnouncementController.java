package br.com.saviobarbearia.events.controller;

import br.com.saviobarbearia.events.service.SimulatedAnnouncementService;
import br.com.saviobarbearia.security.TestApiAccess;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SimulatedAnnouncementController {
    private final TestApiAccess access;
    private final SimulatedAnnouncementService announcements;

    public SimulatedAnnouncementController(TestApiAccess access, SimulatedAnnouncementService announcements) {
        this.access = access;
        this.announcements = announcements;
    }

    @PostMapping("/api/test/devices/{deviceId}/announcements")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SimulatedAnnouncementService.Submission send(
            @RequestHeader(name = "X-Test-Api-Key", required = false) String key,
            @PathVariable UUID deviceId) {
        access.requireKey(key);
        return announcements.submit(deviceId);
    }
}
