# Evento remoto de anúncio — versão 1

Enviar pela API FCM como mensagem de **dados** (`message.data`), com todos os valores em strings:

```json
{
  "type": "announcement.v1",
  "eventId": "identificador-unico-do-evento",
  "text": "Texto do anúncio.",
  "createdAtMillis": "1795781465000",
  "expiresAtMillis": "1795783265000"
}
```

Datas são Unix em milissegundos. A validade deve ser posterior à criação e no máximo 30 minutos depois. IDs têm até 128 caracteres e texto até 1000; ambos precisam estar preenchidos. Os números acima são ilustrativos: o remetente deve gerar datas atuais.

O serviço valida os dados e aguarda a inserção no Room antes de informar sucesso. `eventId` é a chave única: reenvio preserva texto, validade e estado anteriores. Eventos vencidos ficam salvos e são marcados como expirados quando a fila é processada, antes de qualquer fala. Mensagens inválidas não entram na fila.

Após salvar um evento novo e válido, o app solicita a reprodução. No Android 12 ou superior, esse caminho automático exige que a mensagem chegue com prioridade alta. Se o início for bloqueado, o evento permanece na fila e o diagnóstico de recebimento indica como usar `Processar pendentes`.

Para repetir o ensaio em desenvolvimento, com A30s conectado, registro FID confirmado no diagnóstico e credencial local configurada:

```powershell
./scripts/Send-FcmQueueProbe.ps1 -EventId "meu-teste-unico"
```

Repetir o mesmo ID verifica a deduplicação. O script local envia diretamente ao FCM e mantém o FID e a chave privada fora da saída. Para testar o envio pela API FastAPI, siga o [guia do backend](../backend/README.md). Após o aceite do FCM, confira a entrega no diagnóstico e na fila do aparelho.

O app registra a instalação por Firebase Installation ID (FID), método recomendado atualmente pelo Firebase. O identificador fica apenas no armazenamento privado do app; o script local o lê sem exibi-lo e envia usando `message.fid`. O callback de registro atualiza o valor e o horário sempre que o Firebase confirma ou renova o registro.
