# Plano de migração do backend para Python e FastAPI

Objetivo: substituir o protótipo Java/Spring Boot por um backend Python/FastAPI, preservando o fluxo de registro do aparelho e envio de anúncio FCM que funcionou no Redmi A5. A agenda real e o bot do WhatsApp entram em entregas posteriores.

Marcar cada check após a validação e registrar o resultado observado. Usar o [README do backend](../backend/README.md), o [contrato FCM](fcm-event-contract.md) e o [registro do Redmi](testing/redmi-a5-notebook.md) como referência.

## 1. Preparar a base Python

- [x] Conferir as rotas, respostas, configurações e comportamento do Java que servem de referência. Manter o backend Java disponível durante a comparação.
- [x] Criar a aplicação FastAPI com dependências declaradas e módulos `devices`, `events` e `notifications`. Dentro de cada módulo, separar rotas, DTOs, serviços, domínio e repositório conforme a necessidade.

**Validação concluída:** dependências instaladas em um ambiente virtual limpo com Python 3.15.0, FastAPI 0.165.2 e Uvicorn 0.56.0. O servidor iniciou pelo PowerShell em `127.0.0.1:8080` e `GET /actuator/health` retornou HTTP 200 com `{"status":"UP"}`. Durante essa etapa, o backend Java serviu de referência para a comparação.

## 2. Migrar o cadastro de aparelhos

- [x] Reproduzir `PUT /api/test/devices/{deviceId}` com a chave de teste no cabeçalho, validação do FID e cadastro em memória. Reutilizar o UUID para atualizar o FID.
- [x] Preservar os campos de resposta e os códigos de erro do contrato existente, incluindo chave ausente ou incorreta, chave do servidor sem configuração e FID inválido.

**Validação concluída:** a rota respondeu com `deviceId` e `updatedAt`; uma segunda chamada com o mesmo UUID atualizou o FID existente. Foram conferidos `400` para FID inválido, `401` para chave ausente/incorreta e `503` quando a chave do servidor não está configurada. O FID e a chave não aparecem na resposta ou nos logs.

## 3. Migrar o envio de anúncios pelo Firebase

- [x] Reproduzir `POST /api/test/devices/{deviceId}/announcements` e o payload de dados `announcement.v1`, mantendo destino por FID, prioridade, prazos de validade e a frase de teste reconhecida pelo APK.
- [x] Carregar as credenciais Firebase pelo ambiente. O Firebase Admin Python oferece envio por FID, então a implementação usa o SDK.
- [x] Preservar os códigos de resposta e os logs de tentativa, aceite e falha, com correlação por `eventId`.

**Validação local concluída:** com um cliente FCM simulado, a rota retornou HTTP 202 com `eventId` e `fcmMessageId`. O payload preservou `announcement.v1`, texto, destino FID, prioridade alta, TTL FCM de 120 segundos e validade de 30 minutos. Aparelho desconhecido retornou 404, credenciais indisponíveis 503 e falha FCM 502. Logs correlacionam envio e falha por `eventId`, sem FID ou credencial. O envio real pelo Firebase foi iniciado na etapa 4.

## 4. Validar com o APK atual no Galaxy A30s

Revisão antes do teste real. A API respondeu com 400 para corpo ou UUID inválido, sem ecoar o conteúdo da requisição. A validação local capturou a mensagem serializada pelo Firebase Admin com FID, prioridade alta e TTL de 120 segundos. Também confirmou os logs de tentativa, aceite e falha e os retornos 503 para falha de credencial e 502 para falha de envio simulada.

- [x] Rodar o backend Python com a configuração Firebase de teste no notebook. Registrar o Galaxy A30s e enviar pela rota Python sem recompilar o APK.
- [x] Aceitar os resultados anteriores do piloto Android para app aberto, tela bloqueada, app removido dos recentes e Bluetooth com música. O usuário dispensou a repetição desses cenários para a migração do backend.

**Etapa 4 concluída.** O cadastro via Python retornou HTTP 200 e o envio retornou HTTP 202. O Firebase aceitou o envio e o Android recebeu o mesmo `eventId`. Após atualizar o APK, o log confirmou o uso do clipe Cedar, o Room registrou `COMPLETED` em uma tentativa e o usuário confirmou a voz Cedar. A matriz do piloto foi aceita com base nos testes anteriores do Android, sem repetição com o backend Python.

## 5. Tornar Python o backend padrão

- [x] Retirar o backend Java da árvore ativa e mover a API FastAPI para `backend/` no commit `201de89`. Atualizar o README, o guia do notebook, a arquitetura e o `AGENTS.md`.
- [x] Documentar instalação, configuração local, execução e envio de teste pelo FastAPI. Manter credenciais fora do Git.

**Etapa 5 concluída.** Em um clone limpo, a instalação das dependências e a inicialização da API em `127.0.0.1:8080` passaram. Saúde e cadastro retornaram HTTP 200, e o envio FCM real retornou HTTP 202. O Galaxy recebeu o mesmo evento e registrou a reprodução do clipe Cedar como `COMPLETED` na primeira tentativa. O usuário confirmou que ouviu o anúncio com a tela bloqueada. Veja o [registro do Galaxy](testing/galaxy-a30s.md).
