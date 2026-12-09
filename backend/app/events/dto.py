from uuid import UUID

from pydantic import BaseModel

from app.events.domain import AnnouncementSubmission


class AnnouncementResponse(BaseModel):
    eventId: UUID
    fcmMessageId: str

    @classmethod
    def from_submission(cls, submission: AnnouncementSubmission) -> "AnnouncementResponse":
        return cls(
            eventId=submission.event_id,
            fcmMessageId=submission.fcm_message_id,
        )
