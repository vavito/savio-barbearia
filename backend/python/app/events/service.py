import logging
import os
from datetime import datetime, timedelta, timezone
from uuid import UUID, uuid4

from fastapi import HTTPException, status
from firebase_admin.exceptions import FirebaseError
from google.auth.exceptions import DefaultCredentialsError

from app.devices.service import DeviceRegistry
from app.events.domain import AnnouncementSubmission
from app.notifications.client import FcmClient

logger = logging.getLogger(__name__)
ANNOUNCEMENT_TEXT = (
    "Faala jogador. Seu próximo cliente é o Pedro. "
    "O corte está marcado para as duas e meia da tarde."
)


class SimulatedAnnouncementService:
    def __init__(self, devices: DeviceRegistry, fcm: FcmClient) -> None:
        self._devices = devices
        self._fcm = fcm

    def submit(self, device_id: UUID) -> AnnouncementSubmission:
        device = self._devices.find(device_id)
        if device is None:
            raise HTTPException(status_code=status.HTTP_404_NOT_FOUND)

        event_id = uuid4()
        now = datetime.now(timezone.utc)
        data = {
            "type": "announcement.v1",
            "eventId": str(event_id),
            "text": ANNOUNCEMENT_TEXT,
            "createdAtMillis": str(int(now.timestamp() * 1000)),
            "expiresAtMillis": str(
                int((now + timedelta(minutes=30)).timestamp() * 1000)
            ),
        }
        logger.info("fcm_send_attempt eventId=%s deviceId=%s", event_id, device_id)

        try:
            message_id = self._fcm.send(device.fid, data)
        except DefaultCredentialsError as error:
            logger.warning(
                "fcm_send_failed eventId=%s deviceId=%s reason=credentials_unavailable",
                event_id,
                device_id,
            )
            raise HTTPException(
                status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
                detail="Credencial Firebase indisponível",
            ) from error
        except FirebaseError as error:
            error_code = getattr(error, "code", None) or type(error).__name__
            logger.warning(
                "fcm_send_failed eventId=%s deviceId=%s errorCode=%s",
                event_id,
                device_id,
                error_code,
            )
            raise HTTPException(
                status_code=status.HTTP_502_BAD_GATEWAY,
                detail="Envio ao Firebase não confirmado",
            ) from error

        logger.info(
            "fcm_send_accepted eventId=%s deviceId=%s fcmMessageId=%s",
            event_id,
            device_id,
            message_id,
        )
        return AnnouncementSubmission(event_id, message_id)
