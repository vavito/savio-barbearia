from app.devices.repository import InMemoryDeviceRepository
from app.devices.service import DeviceRegistry

device_repository = InMemoryDeviceRepository()
device_registry = DeviceRegistry(device_repository)
