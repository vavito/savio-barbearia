from dataclasses import dataclass
from uuid import UUID


@dataclass(frozen=True)
class AnnouncementSubmission:
    event_id: UUID
    fcm_message_id: str
