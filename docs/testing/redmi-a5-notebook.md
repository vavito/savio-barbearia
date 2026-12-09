# Teste do Redmi A5 pelo notebook

## Preparar o notebook

1. Clone o repositório privado. Se já tiver uma cópia local, atualize com `git pull`.
2. Instale Java 21 para compilar o APK, Android SDK com a plataforma e Build Tools 37 e Platform Tools (ADB). Para executar o backend, instale Python 3.12 ou superior e PowerShell 7. Configure a localização do SDK no Android Studio ou em `android/local.properties`.
3. Coloque o arquivo de configuração do projeto Firebase de teste em `android/app/google-services.json`. Ele está ignorado no Git.
4. Configure a credencial de envio do Firebase no notebook e aponte `GOOGLE_APPLICATION_CREDENTIALS` para o arquivo guardado fora do repositório. No PowerShell, confirme que a variável está disponível no processo que inicia o backend.
5. Na pasta `android/`, rode `.\gradlew.bat :app:assembleDebug` se precisar gerar o APK. Na pasta `backend/`, siga o [guia do FastAPI](../../backend/README.md) para instalar as dependências, executar a API e testar o envio.

## Na barbearia

1. Conecte o Redmi pelo USB, desbloqueie a tela e autorize a depuração. Confira com `adb devices`.
2. Instale o APK de debug, abra o app e permita notificações. Confira o modelo e a versão do Android no diagnóstico.
3. Registre a instalação pelo FID e envie um anúncio de teste pelo backend. Confira nos logs o recebimento e a conclusão pelo mesmo ID. Valide com tela bloqueada e, se houver caixa Bluetooth, com música tocando.

## Contexto para o agente

Leia `AGENTS.md`, [plano remoto](../remote-implementation-plan.md), [voz dos anúncios](../announcement-voice.md) e [checklist do app](../design/TESTE-APP.md). O A30s já passou nos testes de design. Antes deste teste no Redmi, ligar o aviso remoto ao mesmo clipe Cedar do botão **Ouvir teste**. O clipe aprovado já faz parte dos recursos de debug. O teste com ele não exige uma chave da OpenAI.

## Preparação neste notebook — 02/12/2026

- Clone atualizado da `main`, com instruções e referências locais lidas.
- Java: Eclipse Temurin 21.0.10. Android SDK em `%LOCALAPPDATA%\Android\Sdk`, com plataforma 37.0, Platform Tools/ADB 37.0.1 e Build Tools 37.0.0 (instalado pelo Gradle durante a preparação).
- `android/local.properties` configurado e ignorado pelo Git. ADB disponível pelo caminho completo `%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`; não é necessário alterar o PATH global.
- Backend: `mvnw.cmd verify -B -ntp` concluiu com sucesso; o projeto ainda não possui testes automatizados. JAR iniciado localmente, `GET /actuator/health` retornou `UP` e o processo de teste foi encerrado.
- Áudio remoto: implementação preparada para reproduzir `cedar_preview` na variante debug quando o evento contém a frase de referência. Backend e script de probe foram alinhados com essa frase. Conferência auditiva e de interrupções ainda depende do aparelho.
- Primeira tentativa de build Android completo: bloqueada pela ausência de `android/app/google-services.json`; configuração fornecida posteriormente pelo usuário, conforme continuação abaixo.
- Compilação isolada: `.\gradlew.bat :app:compileDebugKotlin -x :app:processDebugGoogleServices --console=plain` concluiu com sucesso, sem inventar configuração Firebase. Houve um aviso de API de acessibilidade obsoleta em `AgendaPrototype.kt`, fora desta alteração. Esse comando verifica o código Kotlin, mas não substitui o build completo nem valida FCM.
- Lint: a tentativa com `:app:lintDebug` e a tarefa Google Services excluída foi bloqueada em `mapDebugSourceSetPaths`, que depende da saída de Google Services. Reexecutar com o arquivo real antes de instalar.
- Credencial de serviço Firebase: inicialmente ausente; configuração concluída na continuação abaixo. O envio real não foi executado.

### Continuação — arquivos Firebase fornecidos

- `android/app/google-services.json` conferido: projeto `savio-barbearia-teste` e pacote `br.com.saviobarbearia`. Arquivo ignorado pelo Git.
- Credencial `firebase-admin.json` fornecida em Downloads: tipo de conta de serviço, projeto e leitura da chave RSA validados sem imprimir conteúdo.
- Arquivo movido de Downloads para `%LOCALAPPDATA%\SavioBarbearia\credentials\firebase-admin.json`. Pasta e arquivo com herança removida e acesso concedido somente ao usuário atual e SYSTEM.
- Variável de usuário `GOOGLE_APPLICATION_CREDENTIALS` configurada para esse caminho. Para um terminal já aberto, carregar antes de iniciar o backend: `$env:GOOGLE_APPLICATION_CREDENTIALS = [Environment]::GetEnvironmentVariable('GOOGLE_APPLICATION_CREDENTIALS', 'User')`. Definir também `SAVIO_TEST_API_KEY` nesse processo; não registrar o valor no Git.
- Autenticação de envio e permissões Firebase ainda dependem do teste remoto; a validação local do JSON não confirma entrega.
- Build completo e lint: `.\gradlew.bat :app:assembleDebug :app:lintDebug --console=plain` concluiu com sucesso com os arquivos reais. Corrigidos o escape do caminho Windows em `local.properties` e o registro do receptor interno via `ContextCompat.registerReceiver` com `RECEIVER_NOT_EXPORTED`. Cache `.kotlin/` incluído no `.gitignore`.
- APK disponível em `android/app/build/outputs/apk/debug/app-debug.apk`. Assinatura debug verificada por `apksigner`; recursos Cedar presentes no pacote. Lint sem erros, com 26 avisos (incluindo recomendações de dependências, recursos acessados por nome e callback legado de token FCM). Relatório local em `android/app/build/reports/lint-results-debug.html`.

### Pendências para continuar

1. Preservar os arquivos Firebase locais fora dos commits. Não colar chaves em documentos.
2. Para atualizar o APK, a partir de `android/`, executar `.\gradlew.bat :app:assembleDebug :app:lintDebug` no PowerShell.
3. Com o Redmi disponível, registrar modelo e Android/API sem número de série; instalar o APK e validar o mesmo áudio no botão e no evento remoto.
4. Repetir a matriz funcional da issue #1, incluindo parar o clipe, perda de foco, mídia/Bluetooth, duplicatas e expiração. Registrar `eventId`, estado final e resultado auditivo separadamente.

Nenhum resultado funcional, consumo de bateria ou versão de Android foi registrado para o Redmi nesta preparação.

## Primeira instalação no Redmi — 07/12/2026

- Aparelho identificado por ADB: Xiaomi `25028RN03L` (Redmi A5), Android 15/API 35, patch de segurança 2026-10-01. Número de série omitido.
- Depuração USB autorizada pelo usuário. `adb install -r` retornou `Success`; abertura de `br.com.saviobarbearia/.app.MainActivity` retornou `Status: ok`.
- Registro Firebase disponível no armazenamento privado do app, sem expor FID.
- Evento `redmi-initial-7c5beda0` enviado por `Send-FcmQueueProbe.ps1` e aceito pelo Firebase. Log do Android confirmou `fcm_received` e solicitação de reprodução.
- Cópia local do banco Room consultada: evento em `COMPLETED`, uma tentativa e `lastError` nulo. Usuário confirmou que ouviu o anúncio remoto, que o botão tocou o mesmo áudio e que conseguiu interromper a prévia. A interrupção do evento remoto pela notificação ainda precisa de teste próprio.
- Permissão `POST_NOTIFICATIONS` inicialmente negada; após ação do usuário, nova consulta ADB confirmou `granted=true` com `USER_SET`.
- Bateria observada: 93%, conectado e carregando por USB. Não constitui medição de consumo.
- Este primeiro envio usou o script FCM; o fluxo pela rota Spring Boot ainda não foi repetido no Redmi. Segundo plano, bloqueio, Doze, Bluetooth, duplicatas, expiração, rede e recuperação permanecem pendentes.

### Teste local com música e tela desligada — confirmação do usuário

- Usuário confirmou que acionou o botão **Anúncio com atraso** do app.
- O anúncio local funcionou com a tela desligada, interrompeu a música e, ao terminar, a música voltou sozinha.
- Evidência auditiva informada pelo usuário; não foram correlacionados `eventId`, tentativa ou logs deste teste local.
- Não confirma entrega FCM em segundo plano ou sob bloqueio de tela. Posteriormente, usuário esclareceu que usou caixa Bluetooth nos testes anteriores; modelo da caixa e app de música não foram identificados.

### FCM com música e tela desligada — 07/12/2026

- Usuário preparou música tocando e tela desligada. Antes do envio, ADB confirmou `mWakefulness=Asleep`.
- Script `Send-FcmQueueProbe.ps1` enviou `redmi-screenoff-music-1fff6982`, aceito pelo Firebase. Android registrou recebimento e solicitação de reprodução às 15:31:00; log `playback_result` registrou `COMPLETED`, tentativa 1, às 15:31:11 (horários do aparelho).
- Consulta ao Room confirmou o mesmo ID em `COMPLETED`, uma tentativa, sem erro.
- Usuário confirmou que ouviu o anúncio remoto e que a música pausou e retomou sozinha ao terminar.
- Validação cobre o envio pelo script FCM com tela desligada e, conforme esclarecimento posterior do usuário, áudio pela caixa Bluetooth. Bloqueio por senha, Doze e envio pela rota Spring Boot não foram confirmados neste cenário.

### FCM após remoção dos recentes — 07/12/2026

- Usuário removeu o app dos recentes. Antes do envio, a consulta de recentes não mostrou o pacote e o estado do aplicativo permaneceu `stopped=false`, sem force-stop.
- Evento `redmi-removed-recents-20261207-01` aceito pelo Firebase via script. Consulta inicial ao Room mostrou `PLAYING`, tentativa 1; consulta posterior confirmou `COMPLETED`, tentativa 1, sem erro.
- Log `playback_result` confirmou o mesmo ID em `COMPLETED` às 15:32:42 (horário do aparelho).
- Usuário confirmou que ouviu o anúncio completo. Resultado específico para remoção dos recentes; não valida force-stop ou reinício.

### Deduplicação após conclusão — 07/12/2026

- Reenviado pelo script o mesmo evento `redmi-removed-recents-20261207-01`, já concluído.
- Firebase aceitou o reenvio; diagnóstico persistido e log `fcm_received` às 15:33:29 indicaram `Evento duplicado; fila preservada.`.
- Room manteve uma única entrada `COMPLETED`, tentativa 1, sem erro. Não houve nova tentativa de reprodução.
- Usuário confirmou que o celular ficou silencioso, sem repetir o anúncio.

### Expiração e controle válido — 07/12/2026

- Enviado pelo script `redmi-expired-20261207-01` com `-Expired`. Firebase aceitou; diagnóstico Android indicou `Evento salvo com validade vencida; não será falado.`.
- Depois enviado o controle válido `redmi-expired-control-20261207-01` para processar a fila.
- Room confirmou o vencido em `EXPIRED`, zero tentativas, motivo `expired`; controle em `COMPLETED`, uma tentativa, sem erro. Log confirmou conclusão do controle às 15:34:37 (horário do aparelho).
- Usuário confirmou que o primeiro envio ficou silencioso e apenas o controle válido tocou uma vez, completo.

### Perda e retorno de rede — 07/12/2026

- Usuário desligou a conexão do Redmi, mantendo USB conectado. ADB confirmou `Active default network: none` antes do envio e novamente após o aceite pelo Firebase.
- Evento `redmi-offline-20261207-01` enviado via script com TTL FCM de 120 segundos. Enquanto sem rede, diagnóstico manteve o evento anterior e o Room continha zero entradas para esse ID.
- Usuário religou o Wi-Fi e confirmou que o anúncio tocou ao reconectar. Consulta posterior confirmou rede padrão ativa e diagnóstico com o mesmo evento, salvo e com reprodução solicitada.
- Room confirmou `redmi-offline-20261207-01` em `COMPLETED`, uma tentativa, sem erro.
- Resultado cobre a reconexão dentro do prazo de entrega deste teste; não valida indisponibilidade maior que o TTL, sincronização da agenda ou entrega imediata em qualquer condição.

### FCM com bloqueio de tela ativo — 07/12/2026

- Antes do envio, ADB confirmou bloqueio ativo (`deviceLocked=1`, `showing=true`, `secure=true`), tela em `Asleep` e rede padrão disponível. Dados pessoais do usuário do aparelho omitidos.
- Evento `redmi-locked-20261207-01` aceito pelo Firebase via script e recebido no Android às 15:37:44 (horário do aparelho).
- Room passou de `PLAYING`, tentativa 1, para `COMPLETED`, tentativa 1, sem erro. Após a conclusão, `showing=true` e `secure=true` continuavam ativos.
- Usuário confirmou que ouviu o anúncio completo sem desbloquear o Redmi.

### Caixa Bluetooth e desconexão durante a fala — 07/12/2026

- Usuário esclareceu que os testes anteriores foram feitos com caixa Bluetooth, incluindo música, pausa para o anúncio e retomada automática. Modelo da caixa não informado; resultados se limitam ao acessório usado.
- Enviado pelo script o evento `redmi-bt-disconnect-20261207-01`. Firebase aceitou; Room e log `playback_result` confirmaram `COMPLETED`, uma tentativa, sem erro (15:45:32 no log do aparelho).
- Usuário desconectou a caixa durante o anúncio e confirmou que a fala continuou pelo alto-falante do Redmi.
- Teste não incluiu reconexão da caixa durante a fala nem interrupção por chamada telefônica.

### FCM sob Doze forçado — 07/12/2026

- Usuário preparou tela desligada, internet ligada e USB conectado. Aplicados `dumpsys battery unplug` e `dumpsys deviceidle force-idle`; consulta `get deep` confirmou `IDLE` antes do envio.
- Evento `redmi-doze-20261207-01` aceito pelo Firebase via script. Após 15 segundos, Room confirmou `COMPLETED`, uma tentativa, sem erro; log `playback_result` confirmou o mesmo ID às 15:47:04 (horário do aparelho).
- Usuário confirmou que ouviu o anúncio completo durante o teste.
- Ao final, executados `dumpsys deviceidle unforce` e `dumpsys battery reset` em bloco de limpeza. Consulta confirmou `ACTIVE`, USB alimentando e bateria de 97%, sem simulação mantida.
- Resultado do ensaio de Doze forçado; não equivale a uma sessão prolongada de repouso natural nem mede consumo de bateria.

### Recuperação após force-stop — 07/12/2026

- Criado via FCM o evento vencido `redmi-recovery-20261207-01`. Antes do force-stop, Room confirmou uma entrada `PENDING`, zero tentativas, sem erro; o evento vencido não solicita reprodução automática.
- Executado `am force-stop br.com.saviobarbearia`; consulta confirmou `stopped=true`. Banco manteve a mesma entrada `PENDING`, zero tentativas.
- App reaberto pela Activity, com `Status: ok`. Nova consulta confirmou a pendência preservada, ainda com zero tentativas.
- Persistência após force-stop confirmada. Reinício do aparelho e envio do controle válido após reabertura ainda pendentes nesta etapa; não foi testada entrega enquanto o app estava em force-stop.

### Recuperação após reinício e reabertura — 07/12/2026

- Usuário reiniciou, desbloqueou e reabriu o app. ADB mostrou aproximadamente 82 segundos desde o boot; Room manteve `redmi-recovery-20261207-01` em `PENDING`, zero tentativas, sem erro antes do controle.
- Evento válido `redmi-recovery-control-20261207-01` aceito pelo Firebase via script após a reabertura.
- Ao processar a fila, a pendência vencida passou a `EXPIRED`, zero tentativas, motivo `expired`; controle passou a `COMPLETED`, uma tentativa, sem erro. Log confirmou conclusão do controle às 15:52:03 (horário do aparelho).
- Usuário confirmou que ouviu o controle completo. Persistência e retomada após reinício com reabertura confirmadas; não implica recebimento automático antes do primeiro desbloqueio ou sem reabrir o app.

### Fluxo completo pelo Spring Boot — 07/12/2026

- Backend executado localmente em `127.0.0.1:18080`, Java 21, credencial Firebase carregada pelo ambiente e chave de teste temporária fora do Git. Saúde retornou `UP`.
- Cadastro da instalação do Redmi pela rota protegida retornou HTTP 200, sem expor o FID.
- Envio pela rota `POST /api/test/devices/{deviceId}/announcements` retornou HTTP 202 para `0cd87918-55ec-457d-aa06-0b2e5c662643`. Logs do backend registraram tentativa e aceite pelo Firebase com o mesmo ID.
- Room confirmou esse evento em `COMPLETED`, uma tentativa, sem erro. Usuário confirmou que ouviu o anúncio completo, correlacionando aceite do backend e conclusão no Android.
- Servidor de teste encerrado e chave temporária removida após a conferência.

### Sessão prolongada e bateria

- Não executada, por decisão explícita do usuário em 07/12/2026. Não há conclusão sobre consumo de bateria ou estabilidade durante uma hora no Redmi.
- Leituras pontuais com USB conectado e o ensaio de Doze não substituem essa avaliação.

### Interrupção do anúncio remoto pela notificação — 07/12/2026

- Evento `redmi-notification-stop-20261207-01` enviado pelo script e aceito pelo Firebase.
- Usuário confirmou toque em **Interromper fala** durante o anúncio e parada imediata da fala.
- Room confirmou `INTERRUPTED_UNCERTAIN`, tentativa 1, motivo `stopped by user`. Log confirmou o mesmo estado às 15:56:18 (horário do aparelho). Serviço `AnnouncementPlaybackService` não apareceu na consulta posterior de serviços ativos.
- Interrupção intencional corretamente diferenciada de conclusão; não houve marcação indevida como `COMPLETED`.

## Avaliação da sessão de 07/12/2026

| Cenário | Resultado observado |
|---|---|
| Instalação, abertura e Firebase no Android 15/API 35 | Confirmados |
| Mesmo clipe Cedar no botão e no evento remoto | Confirmado pelo usuário |
| Música, caixa Bluetooth, pausa e retomada | Confirmados pelo usuário |
| FCM com tela desligada e com bloqueio seguro | Concluído na primeira tentativa; usuário ouviu |
| App removido dos recentes | Concluído na primeira tentativa; usuário ouviu |
| Doze forçado | Concluído na primeira tentativa; modo de teste restaurado |
| Duplicata de evento concluído | Uma entrada, uma tentativa, sem repetição auditiva |
| Evento vencido e controle válido | Vencido sem tentativa; controle concluído |
| Perda e retorno de rede dentro do TTL | Entrega após reconexão; concluído |
| Force-stop e reinício com reabertura | Pendência preservada; controle posterior concluído |
| Desconexão Bluetooth durante a fala | Continuação pelo alto-falante confirmada |
| Backend Spring Boot → FCM → Room → áudio | HTTP 202 e mesmo ID concluído; usuário ouviu |
| Interrupção pela notificação | Parada confirmada; resultado incerto intencional registrado |
| Sessão prolongada e consumo de bateria | Não executada por decisão do usuário |

Os cenários funcionais acima foram executados no Redmi e no acessório disponível, sem falha observada nesses ensaios. Não há validação de estabilidade prolongada, repouso natural por horas ou consumo de bateria. Force-stop exige reabertura; o teste de recuperação não promete entrega enquanto o app está parado. Entrega FCM e início de áudio continuam sujeitos ao Android e à conexão.

### Próximas etapas de produto

- Usar esta sessão como evidência da prova de conceito no aparelho de destino, mantendo as limitações registradas.
- Implementar agenda real e programação dos lembretes de 15 minutos, com envio ao barbeiro e ao cliente pelo WhatsApp no mesmo horário previsto, conforme [requisitos do cliente](../product-requirements.md).
- Implementar cancelamento e oferta de reagendamento com horários disponíveis reais. Esses fluxos não fazem parte do protótipo testado.

## Revisão do áudio após a matriz — 07/12/2026

- A pedido do usuário, clipe compartilhado do botão e do anúncio remoto recebeu ganho de 4 dB e mais 1 segundo de pausa entre toque e voz, para acomodar o fade-in relatado no Redmi. Detalhes e medidas em [voz dos anúncios](../announcement-voice.md).
- Build `:app:assembleDebug :app:lintDebug` concluído com sucesso. APK atualizado instalado por ADB (`Success`) e Activity aberta (`Status: ok`).
- Usuário aprovou de ouvido o novo volume/intervalo após testar no Redmi. Conferência remota desta revisão ainda não repetida. Os resultados da matriz acima correspondem ao clipe anterior; não representam repetição automática da matriz com esta alteração.

### Volume para a caixa definitiva

- Usuário testou na caixa que ficará em uso e solicitou mais volume. Essa avaliação substitui a aprovação anterior quanto à suficiência do volume nesse acessório.
- Clipe reprocessado a partir da fonte original com a mesma pausa maior e normalização dinâmica: -14,94 LUFS, pico verdadeiro -1,91 dBTP, aproximadamente 5,7 LU acima da revisão anterior. Detalhes em [voz dos anúncios](../announcement-voice.md).
- `:app:assembleDebug :app:lintDebug` passou; APK atualizado instalado (`Success`) e aberto (`Status: ok`) no Redmi. Usuário confirmou que o volume ficou suficiente na caixa definitiva. Não foi repetida a matriz remota com este clipe; ausência de distorção não foi confirmada separadamente.
