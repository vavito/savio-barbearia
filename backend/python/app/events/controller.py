from typing import Annotated
from uuid import UUID

from fastapi import APIRouter, Depends, status

from app.core.security import require_test_api_key
from app.devices.dependencies import device_registry
from app.events.dto import AnnouncementResponse
from app.events.service import SimulatedAnnouncementService
from app.notifications.dependencies import fcm_client

router = APIRouter(prefix="/api/test", tags=["events"])
announcements = SimulatedAnnouncementService(device_registry, fcm_client)


@router.post(
    "/devices/{device_id}/announcements",
    response_model=AnnouncementResponse,
    status_code=status.HTTP_202_ACCEPTED,
)
def send_announcement(
    device_id: UUID,
    _: Annotated[None, Depends(require_test_api_key)],
) -> AnnouncementResponse:
    submission = announcements.submit(device_id)
    return AnnouncementResponse.from_submission(submission)
