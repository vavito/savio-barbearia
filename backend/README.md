# Backend da barbearia

Aplicação Spring Boot com Java 21 e Maven Wrapper. Os pacotes de negócio são `devices` (instalações Android), `events` (eventos de anúncio) e `notifications` (entrega por FCM).

No PowerShell, a partir desta pasta, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

O servidor escuta em `127.0.0.1:8080`. A rota `GET /actuator/health` responde com `{"status":"UP"}` quando a aplicação está disponível.

## Cadastro de aparelho para teste

Defina `SAVIO_TEST_API_KEY` no ambiente do servidor antes de iniciá-lo. Envie `PUT /api/test/devices/{deviceId}` com o cabeçalho `X-Test-Api-Key` e um corpo JSON no formato `{"fid":"<FID da instalação Android>"}`.

Escolha um UUID para o aparelho e reutilize esse UUID quando o FID mudar. A resposta contém o UUID e o horário da atualização. O cadastro fica em memória e precisa ser refeito após reiniciar o backend.

A rota responde com `401` se a chave estiver ausente ou incorreta, `503` se a chave do servidor estiver sem configuração e `400` para um FID inválido.

## Envio de anúncio simulado

Com o aparelho cadastrado, envie `POST /api/test/devices/{deviceId}/announcements` com o mesmo cabeçalho e sem corpo. O backend usa a credencial indicada por `GOOGLE_APPLICATION_CREDENTIALS` e o projeto configurado em `savio.firebase.project-id`.

O HTTP 202 devolve `eventId` e `fcmMessageId` após o aceite pelo Firebase. Confira a entrega no diagnóstico do Android pelo mesmo `eventId`. Se o anúncio ficar pendente, use **Processar pendentes**.

Consulte `fcm_send_attempt`, `fcm_send_accepted` e `fcm_send_failed` no console do servidor. Os três registros incluem `eventId` e `deviceId`. O aceite inclui `fcmMessageId`, e as falhas incluem apenas códigos ou motivos definidos pelo backend. A entrega é confirmada pelo diagnóstico do Android.
