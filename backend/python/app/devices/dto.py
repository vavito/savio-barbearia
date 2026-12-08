from datetime import datetime
from uuid import UUID

from pydantic import BaseModel


class RegisterDeviceRequest(BaseModel):
    fid: str | None = None


class RegistrationResponse(BaseModel):
    deviceId: UUID
    updatedAt: datetime
