# Aparelho de teste Android

- Modelo reportado pelo aparelho: Samsung SM-A307GT (Galaxy A30s, `a30s`).
- Android reportado pelo aparelho: Android 11, API 30.
- Patch de segurança reportado: 2023-05-01.
- Versão instalada do app: `0.1.0` (debug).
- Estado de bateria observado: Economia de bateria desligada (`global low_power=0`); aparelho conectado via USB, carga em 100% no momento da consulta.
- Otimização de bateria observada após instalação: `RUN_ANY_IN_BACKGROUND` e `RUN_IN_BACKGROUND` sem operação explícita (modo padrão `allow`); app fora da whitelist de Doze; standby bucket `10` (Active) no momento da consulta.
- Tela de otimização de bateria da One UI: não conferida visualmente; observar durante o teste longo.
- Conexão ADB: aparelho autorizado e visível. Não registrar o número de série no projeto.

Usar este aparelho para os testes iniciais de compatibilidade. Registrar aqui a configuração de otimização específica do app após a instalação e os resultados observados durante as próximas etapas.

## Instalação inicial

- Build `:app:assembleDebug`: concluído com sucesso.
- APK: `android/app/build/outputs/apk/debug/app-debug.apk`.
- Instalação por ADB: sucesso.
- Abertura de `br.com.saviobarbearia/.app.MainActivity`: `Status: ok`, `Complete`.
- Tela da instalação inicial: base Compose, anterior à integração TTS.

## Etapa 2 — check 1

- Tela Compose de avisos por voz abre no Galaxy A30s.
- Texto de exemplo e horário aparecem na hierarquia acessível.
- Botão `Testar anúncio` aparece na variante debug; toque atualiza o estado para “Botão funcionando”.
- Build debug: sucesso; APK atualizado foi instalado e aberto.
- TTS inicializado e voz `pt-BR` confirmada pelo mecanismo.
- Toque em `Testar anúncio`: mecanismo aceitou o pedido de fala (`TextToSpeech.speak()` retornou sucesso).
- O callback de conclusão ainda não está implementado; a conclusão automática permanece pendente.

## Confirmação manual de voz — 12/11/2026

- Usuário confirmou anúncio completo, alto e claro com conexão.
- Usuário confirmou o mesmo resultado em modo avião, após o roteiro de desligar Wi-Fi/dados e fechar/reabrir o app.
- Voz offline validada neste aparelho com o mecanismo e os dados de voz atualmente instalados.
- Repetir a validação no Redmi; este resultado não confirma execução em segundo plano ou com tela bloqueada.

## Etapa 2 — callbacks de reprodução

- Build `:app:assembleDebug`: sucesso; APK debug atualizado e instalado no Galaxy A30s.
- A hierarquia da tela confirmou a mensagem `Anúncio concluído.` depois da reprodução normal.
- A tela mostrou `Anúncio interrompido antes de terminar.` depois de interromper a fala.
- Callback de erro e apresentação do código estão implementados; não foi induzido erro do mecanismo neste check.

## Etapa 3 — check 1: serviço e notificação

- `:app:assembleDebug`: sucesso; APK instalado e app aberto no Galaxy A30s.
- Ao tocar em `Testar anúncio`, `dumpsys activity services` confirmou `AnnouncementPlaybackService` em primeiro plano (`isForeground=true`).
- `dumpsys notification` confirmou o canal `announcement_playback`, notificação do serviço e ação `Interromper fala` com `PendingIntent` para o serviço.
- Reprodução normal exibiu `Anúncio concluído.`; interromper pela tela do app exibiu `Anúncio interrompido antes de terminar.` e encerrou o serviço.
- A ação foi inspecionada na notificação do sistema, mas seu toque direto na gaveta ainda não foi exercitado. Reprodução com tela bloqueada pertence ao próximo check.

## Etapa 3 — check 2: teste em segundo plano

- Botão exclusivo do debug agenda a fala para 10 segundos depois, por `Handler.postDelayed`; mantém o serviço e a notificação ativos durante a espera e permite cancelar.
- No Galaxy A30s, abri Configurações durante a espera. O serviço continuou em primeiro plano, executou o TTS e a tela mostrou `Anúncio concluído.` ao voltar ao app.
- O serviço e a notificação foram removidos após a conclusão; não apareceu falha fatal do app no logcat consultado.
- O callback confirmou a conclusão do mecanismo TTS. Em 13/11/2026, o usuário confirmou que ouviu o anúncio com Configurações aberta e, depois, que ele também tocou com a tela desligada; ao retornar ao app, viu `ANÚNCIO CONCLUÍDO`.
- O atraso pode se estender em repouso profundo; o teste não promete entrega futura em qualquer condição de economia de energia.

## Etapa 3 — check 3: foco de áudio

- Serviço solicita foco temporário `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` com atributos `USAGE_MEDIA` e `CONTENT_TYPE_SPEECH`; os mesmos atributos são aplicados ao TTS.
- Durante a reprodução no Galaxy A30s, `dumpsys audio` mostrou `br.com.saviobarbearia` no topo da pilha de foco.
- Após `Anúncio concluído.`, a pilha já não continha o app; serviço e notificação também foram encerrados.
- Estados para foco negado e foco perdido estão implementados. Não foram provocados artificialmente neste check; verificar resposta real ao abrir Spotify/YouTube no próximo teste.

## Ajuste para testar pausa — 13/11/2026

- A pedido do usuário, o pedido de foco mudou de `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` para `AUDIOFOCUS_GAIN_TRANSIENT`, para solicitar pausa temporária da mídia.
- Build debug concluído e instalado no Galaxy A30s. O Android concedeu o foco na fala de teste e a pilha ficou sem o app depois da conclusão.
- Em 13/11/2026, o usuário confirmou que Spotify e YouTube pausaram durante o anúncio e retomaram após o término.
- Pausa/retomada verificadas nos dois apps no Galaxy A30s; o modo ducking anterior foi substituído porque a mídia permanecia alta demais.

## Etapa 3 — check 5: alto-falante e Bluetooth

- Em 13/11/2026, o usuário confirmou que a fala saiu normalmente pelo alto-falante do Galaxy A30s e por um fone Bluetooth.
- A mídia pausou durante o anúncio e voltou ao terminar.
- Ao desconectar o Bluetooth durante a fala, o anúncio continuou pelo alto-falante do telefone.
- Resultado válido para o Galaxy A30s e o fone testado; não generalizar para outros aparelhos/acessórios.

## Etapa 4 — fila, deduplicação e recuperação

- Room schema versão 1 criado; eventos têm `eventId` como chave primária, status, tentativas e validade de 30 minutos.
- APK debug atualizado, instalado e aberto no Galaxy A30s com Android 11.
- Lote de três eventos foi anunciado em sequência. A tela mostrou todos como `Concluído`, uma tentativa por evento e zero pendências; o serviço liberou o foco e removeu a notificação ao terminar.
- O usuário confirmou que ouviu os três anúncios em sequência, sem sobreposição. Reenvio dos mesmos três IDs mostrou `0 novo(s); 3 duplicado(s)` e ficou silencioso.
- Um evento agendado ficou em reprodução durante o encerramento/reabertura do processo; ao abrir um novo processo, foi recuperado como `Resultado incerto`, sem repetição automática. Ao usar `Tentar novamente`, concluiu na segunda tentativa.
- O usuário confirmou que o lote de 20 foi falado em sequência, com 20 itens concluídos e sem sobreposição observada; o reenvio mostrou `0 novo(s); 20 duplicado(s)` e não falou novamente.
- O usuário confirmou que a pendência de teste continuou como `Pendente` após forçar a parada e reabrir o app. Ao tocar em `Processar pendentes (1)`, o item mudou para `Expirado` sem áudio.
- Checks da etapa 4 concluídos neste Galaxy A30s. O comportamento de ambiguidade entre término do áudio e gravação do `COMPLETED` permanece documentado; a repetição manual pode repetir uma fala já ouvida.

## Etapa 5 — check 1: diagnóstico

- APK debug compilado, instalado e aberto no Galaxy A30s.
- O cartão exibiu `samsung SM-A307GT`, Android 11/API 30, app 0.1.0, TTS pt-BR disponível e notificações ativadas.
- Estado Room mostrado: 33 eventos; 31 concluídos, 2 expirados, zero pendentes/reproduzindo/falhos/incertos.
- Última falha: nenhuma registrada. O botão `Atualizar notificações` permite reler o estado de notificações após mudança em Configurações.
- Check concluído no build debug; a matriz e o intervalo prolongado foram registrados nas seções seguintes.
- O comportamento de ambiguidade entre término do áudio e gravação do `COMPLETED` permanece documentado; a repetição manual pode repetir uma fala já ouvida.

## Etapa 5 — matriz: removido dos recentes

- Em 13/11/2026, o usuário agendou um aviso para 10 segundos, saiu do app e removeu a atividade dos recentes.
- O anúncio tocou mesmo assim. Resultado confirmado para remoção dos recentes no Galaxy A30s; isso é diferente de `Forçar parada` nas Configurações.

## Etapa 5 — matriz: reinício do aparelho

- O usuário reiniciou o Galaxy A30s com a pendência de teste salva.
- Após reabrir o app, processou a pendência e ela apareceu como `Expirado`, confirmando a persistência do estado após o reinício.

## Etapa 5 — matriz: Doze forçado via ADB

- Aparelho conectado; `dumpsys deviceidle get deep` começou em `ACTIVE`.
- Com o app aberto, foi agendado um anúncio local para 10 segundos depois e executado `dumpsys deviceidle force-idle`; o sistema reportou `IDLE`.
- Durante `IDLE`, `AnnouncementPlaybackService` continuou em primeiro plano. O log do Samsung TTS mostrou síntese concluída e a fila passou de 36 para 37 eventos, com mais um `Concluído` e zero falhas.
- Executados `dumpsys deviceidle unforce` e `dumpsys battery reset`; estado confirmado de volta em `ACTIVE`.
- Resultado confirmado pelo usuário: ouviu o anúncio durante Doze forçado. Execução e callback concluídos, sem falhas registradas; o aparelho foi restaurado para `ACTIVE`.

## Etapa 5 — matriz: notificações bloqueadas

- Pelo painel de notificações do app nas Configurações do Android, `Exibir notificações` foi desligado; o cartão de diagnóstico passou a indicar `Bloqueadas`.
- O usuário iniciou `Testar anúncio`; a fila passou de 37 para 38 eventos, com mais um `Concluído` e zero falhas. O log do Samsung TTS mostrou a síntese concluída.
- As notificações do app foram restauradas para `Ativado`; ao voltar ao app, o diagnóstico mostrou `Notificações: Ativadas`.
- O usuário confirmou que ouviu o anúncio com as notificações bloqueadas.

## Etapa 5 — intervalo prolongado sem anúncios

- O usuário deixou o Galaxy A30s sem anúncios por uma hora, com o aparelho fora do carregador e a tela apagada.
- Bateria observada: 100% no início e 97% ao fim. Essa é a variação geral do aparelho nesse período; não atribuir os 3 pontos exclusivamente ao app.
- Depois do intervalo, o app abriu e um novo anúncio de teste funcionou.
- Intervalo de uma hora validado neste Galaxy A30s; este check não estima sozinho consumo médio em produção nem cobre outros aparelhos.

## Decisão após a etapa 5

- Recomendação: avançar para um protótipo FCM com backend mínimo para medir entrega remota e início permitido do serviço.
- Antes de produção, ainda será necessário testar FCM de ponta a ponta e repetir a matriz no Redmi e em versões Android/One UI mais recentes.

## FCM — primeiro recebimento remoto (27/11/2026)

- Build debug compilado, instalado e aberto no A30s conectado com internet. Diagnóstico adicionado para obter o token e consultar o último recebimento; token mantido no armazenamento privado, sem ser impresso no chat/logs.
- Houve inicialmente indisponibilidade de Firebase Installations; uma nova consulta obteve o token. Não foi necessário alterar as configurações de rede do aparelho.
- Envio de mensagem de dados pela API HTTP v1, autenticado pela conta de serviço autorizada; ID de teste `teste-fcm-1795781465`. FCM aceitou o envio e o callback do app recebeu o mesmo ID às 09:11:06.694, horário de São Paulo.
- ID e horário foram conferidos no armazenamento privado. O Android confirmou notificação ativa do canal `fcm_probe`, ID 4201, título `Teste Firebase recebido`.
- O usuário confirmou visualmente que a notificação chegou ao celular. Esse check confirma entrega de uma mensagem localmente registrada no app aberto; cenários em segundo plano ainda não foram validados. Anúncio por voz e deduplicação Room serão integrados na etapa 2.

## FCM — integração inicial à fila Room (27/11/2026)

- Build debug compilado e instalado com `AnnouncementMessagingService`, substituindo o serviço de teste anterior.
- Enviado `queue-check-20261127-01` como mensagem de dados `announcement.v1`; armazenamento de diagnóstico confirmou `Anúncio salvo na fila; aguardando processamento.`
- Reenviado o mesmo ID; diagnóstico confirmou `Evento duplicado; fila preservada.`
- Com o processo parado, consulta ao banco e seu WAL confirmou exatamente uma linha para esse ID: `PENDING`, zero tentativas e validade de 30 minutos. Aplicativo reaberto após a consulta.
- O usuário processou manualmente a pendência remota e confirmou que o anúncio funcionou. Sem fala automática neste check.

## FCM — registro atualizado por Firebase Installation ID

- O Firebase recomenda migrar do token de registro legado para Firebase Installation ID (FID), incluindo no Android `register()`/`onRegistered()` e no envio HTTP v1 o campo `message.fid`.
- Manifesto habilita o modo FID. `AnnouncementMessagingService` salva o FID e horário confirmado pelo callback no armazenamento privado; o diagnóstico solicita registro/atualização e exibe somente estado e horário, sem revelar o identificador.
- Script de teste atualizado para ler o FID do armazenamento privado sem imprimi-lo e enviá-lo como destino individual. Build e instalação passaram no A30s; o callback registrou o FID e seu horário.
- Reenvio do evento já concluído `queue-check-20261127-01` chegou como duplicado. Room permaneceu com uma linha `COMPLETED`, tentativa 1; não voltou à fila nem repetiu a fala.

## Backend Python — FCM real com o APK atual (08/12/2026)

- FastAPI iniciado localmente no notebook com a credencial Firebase de teste carregada pelo ambiente; credencial e FID não foram exibidos nem enviados ao Git.
- Cadastro do Galaxy pela rota Python retornou HTTP 200; envio de `announcement.v1` retornou HTTP 202 e foi aceito pelo Firebase.
- O APK debug atualizado foi instalado por cima, preservando os dados. No evento `05893bbe-c00d-47f1-8fed-5172a5571b40`, o Android registrou `playback_source=cedar_clip`, recebeu o mesmo `eventId` e concluiu a reprodução; Room confirmou `COMPLETED`, uma tentativa.
- Durante a reprodução, o SystemUI pediu foco transitório com ducking. O serviço passou a deixar esse tipo de foco continuar sem cancelar o clipe. O usuário confirmou de ouvido a voz Cedar.
- Este envio confirma o fluxo Python/FCM/Cedar no Galaxy A30s com Android 11. Para a migração, o usuário aceitou os resultados anteriores do piloto Android para app aberto, tela bloqueada, app removido dos recentes e Bluetooth com música, sem repetir a matriz com o backend Python.

## Backend padrão em Python — validação em clone limpo (08/12/2026)

- API executada diretamente de `backend/` a partir do clone limpo da migração `201de89`, com ambiente virtual novo. Saúde e cadastro retornaram HTTP 200 e o envio real retornou HTTP 202.
- O Galaxy recebeu o evento `3a548ed7-b656-4322-b60a-ba69d44a6fbc` e registrou `playback_source=cedar_clip` e `COMPLETED` na primeira tentativa. O usuário confirmou que ouviu o aviso com a tela bloqueada. O servidor de validação foi encerrado.
