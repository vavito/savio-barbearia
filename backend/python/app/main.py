from fastapi import FastAPI

from app.devices.controller import router as devices_router
from app.events.controller import router as events_router
from app.notifications.controller import router as notifications_router

app = FastAPI(
    title="Sávio Barbearia",
    description="API de teste para o aplicativo de agendamentos da barbearia.",
    version="0.1.0",
)


@app.get("/actuator/health", tags=["health"])
async def health() -> dict[str, str]:
    return {"status": "UP"}


app.include_router(devices_router)
app.include_router(events_router)
app.include_router(notifications_router)
