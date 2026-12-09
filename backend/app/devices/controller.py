import re
from typing import Annotated
from uuid import UUID

from fastapi import APIRouter, Depends, HTTPException, status

from app.core.security import require_test_api_key
from app.devices.dependencies import device_registry
from app.devices.dto import RegisterDeviceRequest, RegistrationResponse

router = APIRouter(prefix="/api/test/devices", tags=["devices"])
FID_PATTERN = re.compile(r"[c-f][A-Za-z0-9_-]{21}")


@router.put("/{device_id}", response_model=RegistrationResponse)
async def register_device(
    device_id: UUID,
    request: RegisterDeviceRequest,
    _: Annotated[None, Depends(require_test_api_key)],
) -> RegistrationResponse:
    if request.fid is None or FID_PATTERN.fullmatch(request.fid) is None:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="FID inválido",
        )

    device = device_registry.register(device_id, request.fid)
    return RegistrationResponse(
        deviceId=device.device_id,
        updatedAt=device.updated_at,
    )
