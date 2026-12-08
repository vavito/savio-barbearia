from datetime import timedelta
from threading import Lock

import firebase_admin
from firebase_admin import App, credentials, messaging


class FcmClient:
    _app_name = "savio-barbearia-python"

    def __init__(self, project_id: str) -> None:
        self._project_id = project_id
        self._app: App | None = None
        self._app_lock = Lock()

    def send(self, fid: str, data: dict[str, str]) -> str:
        message = messaging.Message(
            fid=fid,
            data=data,
            android=messaging.AndroidConfig(
                priority="high",
                ttl=timedelta(seconds=120),
            ),
        )
        return messaging.send(message, app=self._get_app())

    def _get_app(self) -> App:
        if self._app is None:
            with self._app_lock:
                if self._app is None:
                    try:
                        self._app = firebase_admin.get_app(self._app_name)
                    except ValueError:
                        self._app = firebase_admin.initialize_app(
                            credential=credentials.ApplicationDefault(),
                            options={"projectId": self._project_id, "httpTimeout": 10},
                            name=self._app_name,
                        )
        return self._app
