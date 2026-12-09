# Backend da barbearia

API em Python 3.12 ou superior com FastAPI. Os módulos são `devices` (cadastro de instalações), `events` (anúncios simulados) e `notifications` (envio pelo Firebase Cloud Messaging).

## Instalar e iniciar

Escolha uma chave temporária para esta sessão de teste. No PowerShell 7, a partir de `backend/`:

```powershell
py -m venv .venv
.\.venv\Scripts\python.exe -m pip install -e .

$env:SAVIO_TEST_API_KEY = Read-Host 'Chave temporária SAVIO_TEST_API_KEY' -MaskInput
$env:SAVIO_FIREBASE_PROJECT_ID = 'savio-barbearia-teste'
$env:GOOGLE_APPLICATION_CREDENTIALS = 'C:\caminho\fora-do-repositorio\firebase-admin.json'
.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 127.0.0.1 --port 8080
```

Use o caminho da sua credencial de serviço do Firebase. Guarde o arquivo fora do repositório. A chave temporária `SAVIO_TEST_API_KEY` protege as rotas de teste e deve ser a mesma no servidor e no cliente.

Em outro terminal, consulte a saúde com `Invoke-RestMethod http://127.0.0.1:8080/actuator/health`. A resposta é `{"status":"UP"}`. A documentação interativa fica em [localhost:8080/docs](http://127.0.0.1:8080/docs).

## Cadastrar o aparelho e enviar um anúncio

Conecte pelo ADB o aparelho de teste com o APK debug instalado e aberto. Confirme o registro no diagnóstico do app. Com um único aparelho conectado, execute no segundo terminal:

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
[xml]$probe = (& $adb shell run-as br.com.saviobarbearia cat shared_prefs/fcm_probe.xml) -join ''
$fid = ($probe.map.string | Where-Object name -eq 'installation_id').InnerText
if (-not $fid) { throw 'Confirme o registro do Firebase no diagnóstico do app.' }

$localApiKey = Read-Host 'Chave temporária SAVIO_TEST_API_KEY' -MaskInput
$headers = @{'X-Test-Api-Key' = $localApiKey}
$deviceId = [guid]::NewGuid()
$deviceUrl = "http://127.0.0.1:8080/api/test/devices/$deviceId"
$body = @{fid = $fid} | ConvertTo-Json -Compress
Invoke-RestMethod -Uri $deviceUrl -Method Put -Headers $headers -ContentType 'application/json' -Body $body
Invoke-RestMethod -Uri "$deviceUrl/announcements" -Method Post -Headers $headers
```

O cadastro fica em memória. Refaça-o após reiniciar a API e use o mesmo UUID para atualizar o FID durante a sessão. O envio retorna HTTP 202, `eventId` e `fcmMessageId` quando o Firebase aceita a mensagem. Confira o mesmo `eventId` no diagnóstico e na fila do Android para verificar a entrega e a reprodução. O console registra tentativa, aceite ou falha com `eventId`. Se o evento ficar pendente, abra o aplicativo e use **Processar pendentes**.
