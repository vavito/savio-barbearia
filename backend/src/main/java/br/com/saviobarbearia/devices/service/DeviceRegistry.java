package br.com.saviobarbearia.devices.service;

import br.com.saviobarbearia.devices.domain.RegisteredDevice;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Service;

@Service
public class DeviceRegistry {
    private final ConcurrentMap<UUID, RegisteredDevice> devices = new ConcurrentHashMap<>();

    public RegisteredDevice register(UUID deviceId, String fid) {
        return devices.compute(deviceId,
                (id, previous) -> new RegisteredDevice(id, fid, Instant.now()));
    }

    public Optional<RegisteredDevice> find(UUID deviceId) {
        return Optional.ofNullable(devices.get(deviceId));
    }
}
