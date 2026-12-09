import os

from app.notifications.client import FcmClient

fcm_client = FcmClient(
    project_id=os.getenv(
        "SAVIO_FIREBASE_PROJECT_ID",
        "savio-barbearia-teste",
    ),
)
