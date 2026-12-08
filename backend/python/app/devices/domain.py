from dataclasses import dataclass
from datetime import datetime
from uuid import UUID


@dataclass(frozen=True)
class RegisteredDevice:
    device_id: UUID
    fid: str
    updated_at: datetime
