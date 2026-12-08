# Backend Python

Esta é a nova base do backend em Python com FastAPI. Ela convive temporariamente com a implementação Java durante a migração, para permitir a comparação do contrato e os testes no Redmi A5.

## Ambiente local

No PowerShell, a partir desta pasta:

```powershell
py -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
python -m pip install -e .
python -m uvicorn app.main:app --reload --host 127.0.0.1 --port 8080
```

O health check responde em `http://127.0.0.1:8080/actuator/health`. A documentação interativa da API fica em `http://127.0.0.1:8080/docs`.

O FastAPI já inclui health check, cadastro de aparelhos em memória e envio de anúncios pelo FCM. A agenda real e o bot do WhatsApp entram em entregas posteriores.

## Configuração local do Firebase

Antes de iniciar o servidor que enviará anúncios, defina estas variáveis na mesma janela do PowerShell:

```powershell
$env:SAVIO_TEST_API_KEY = "chave-local-de-teste"
$env:SAVIO_FIREBASE_PROJECT_ID = "savio-barbearia-teste"
$env:GOOGLE_APPLICATION_CREDENTIALS = "C:\caminho\fora-do-repositorio\firebase-admin.json"
```

O SDK Admin do Firebase usa a credencial indicada por `GOOGLE_APPLICATION_CREDENTIALS`. A chave de teste protege as rotas `/api/test`. Não adicione a credencial ao repositório.
