from threading import Lock
from uuid import UUID

from app.devices.domain import RegisteredDevice


class InMemoryDeviceRepository:
    def __init__(self) -> None:
        self._devices: dict[UUID, RegisteredDevice] = {}
        self._lock = Lock()

    def save(self, device: RegisteredDevice) -> RegisteredDevice:
        with self._lock:
            self._devices[device.device_id] = device
        return device

    def find(self, device_id: UUID) -> RegisteredDevice | None:
        with self._lock:
            return self._devices.get(device_id)
