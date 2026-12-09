from datetime import datetime, timezone
from uuid import UUID

from app.devices.domain import RegisteredDevice
from app.devices.repository import InMemoryDeviceRepository


class DeviceRegistry:
    def __init__(self, repository: InMemoryDeviceRepository) -> None:
        self._repository = repository

    def register(self, device_id: UUID, fid: str) -> RegisteredDevice:
        device = RegisteredDevice(
            device_id=device_id,
            fid=fid,
            updated_at=datetime.now(timezone.utc),
        )
        return self._repository.save(device)

    def find(self, device_id: UUID) -> RegisteredDevice | None:
        return self._repository.find(device_id)
