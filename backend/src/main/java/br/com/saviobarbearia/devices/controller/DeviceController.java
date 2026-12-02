package br.com.saviobarbearia.devices.controller;

import br.com.saviobarbearia.devices.dto.RegisterDeviceRequest;
import br.com.saviobarbearia.devices.service.DeviceRegistry;
import br.com.saviobarbearia.security.TestApiAccess;
import java.time.Instant;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/test/devices")
public class DeviceController {
    private static final Pattern FID = Pattern.compile("[c-f][A-Za-z0-9_-]{21}");
    private final DeviceRegistry registry;
    private final TestApiAccess access;

    public DeviceController(DeviceRegistry registry, TestApiAccess access) {
        this.registry = registry;
        this.access = access;
    }

    @PutMapping("/{deviceId}")
    public RegistrationResponse register(
            @RequestHeader(name = "X-Test-Api-Key", required = false) String key,
            @PathVariable UUID deviceId,
            @RequestBody RegisterDeviceRequest request) {
        access.requireKey(key);
        if (request.fid() == null || !FID.matcher(request.fid()).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "FID inválido");
        }
        var device = registry.register(deviceId, request.fid());
        return new RegistrationResponse(device.deviceId(), device.updatedAt());
    }

    public record RegistrationResponse(UUID deviceId, Instant updatedAt) {}
}
