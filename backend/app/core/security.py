import hmac
import os
from typing import Annotated

from fastapi import Header, HTTPException, status


def require_test_api_key(
    supplied_key: Annotated[str | None, Header(alias="X-Test-Api-Key")] = None,
) -> None:
    expected_key = os.getenv("SAVIO_TEST_API_KEY", "")

    if not expected_key.strip():
        raise HTTPException(status_code=status.HTTP_503_SERVICE_UNAVAILABLE)

    if supplied_key is None or not hmac.compare_digest(
        expected_key.encode("utf-8"),
        supplied_key.encode("utf-8"),
    ):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED)
