package br.com.saviobarbearia.events.service;

import br.com.saviobarbearia.devices.service.DeviceRegistry;
import br.com.saviobarbearia.notifications.client.FcmClient;
import com.google.firebase.messaging.FirebaseMessagingException;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SimulatedAnnouncementService {
    private static final Logger log = LoggerFactory.getLogger(SimulatedAnnouncementService.class);
    private final DeviceRegistry devices;
    private final FcmClient fcm;

    public SimulatedAnnouncementService(DeviceRegistry devices, FcmClient fcm) {
        this.devices = devices;
        this.fcm = fcm;
    }

    public Submission submit(UUID deviceId) {
        var device = devices.find(deviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var eventId = UUID.randomUUID();
        var now = Instant.now();
        var data = Map.of(
                "type", "announcement.v1",
                "eventId", eventId.toString(),
                "text", "Faala jogador. Seu próximo cliente é o Pedro. O corte está marcado para as duas e meia da tarde.",
                "createdAtMillis", Long.toString(now.toEpochMilli()),
                "expiresAtMillis", Long.toString(now.plus(Duration.ofMinutes(30)).toEpochMilli()));
        log.info("fcm_send_attempt eventId={} deviceId={}", eventId, deviceId);
        try {
            var messageId = fcm.send(device.fid(), data);
            log.info("fcm_send_accepted eventId={} deviceId={} fcmMessageId={}",
                    eventId, deviceId, messageId);
            return new Submission(eventId, messageId);
        } catch (IOException e) {
            log.warn("fcm_send_failed eventId={} deviceId={} reason=credentials_unavailable",
                    eventId, deviceId);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Credencial Firebase indisponível");
        } catch (FirebaseMessagingException e) {
            log.warn("fcm_send_failed eventId={} deviceId={} errorCode={} messagingErrorCode={}",
                    eventId, deviceId, e.getErrorCode(), e.getMessagingErrorCode());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Envio ao Firebase não confirmado");
        }
    }

    public record Submission(UUID eventId, String fcmMessageId) {}
}
