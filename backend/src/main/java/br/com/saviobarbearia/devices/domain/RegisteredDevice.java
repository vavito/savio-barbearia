package br.com.saviobarbearia.devices.domain;

import java.time.Instant;
import java.util.UUID;

public record RegisteredDevice(UUID deviceId, String fid, Instant updatedAt) {}
