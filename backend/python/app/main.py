from fastapi import FastAPI, Request, status
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse

from app.devices.controller import router as devices_router
from app.events.controller import router as events_router

app = FastAPI(
    title="Sávio Barbearia",
    description="API de teste para o aplicativo de agendamentos da barbearia.",
    version="0.1.0",
)


@app.get("/actuator/health", tags=["health"])
async def health() -> dict[str, str]:
    return {"status": "UP"}


@app.exception_handler(RequestValidationError)
async def invalid_request(_: Request, __: RequestValidationError) -> JSONResponse:
    return JSONResponse(
        status_code=status.HTTP_400_BAD_REQUEST,
        content={"detail": "Requisição inválida"},
    )


app.include_router(devices_router)
app.include_router(events_router)
