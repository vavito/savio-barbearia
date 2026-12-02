# Plano — anúncios remotos com FCM

Objetivo: validar **backend → FCM → Android → fila Room → anúncio por voz**, aproveitando a prova de conceito local já testada no Galaxy A30s (Android 11).

Escopo: backend Java + Spring Boot organizado por módulos, eventos simulados e interface Android de teste. Design final, agenda completa, WhatsApp e IA ficam para depois.

Marcar os checks somente após execução e registrar os resultados em `docs/testing/`.

## 1. Preparar o Firebase

- [x] Criar um projeto Firebase de teste e cadastrar o aplicativo Android.
- [x] Configurar o SDK no app e as credenciais do backend, mantendo segredos fora do repositório e do APK.
- [x] Obter o token FCM do A30s e confirmar o recebimento de uma mensagem de teste.

**Validação:** mensagem recebida no aparelho real, com identificação e horário registrados.

Recebimento inicial validado em 27/11/2026 no Galaxy A30s com token legado; detalhes em `testing/galaxy-a30s.md`. O check atual migra o protótipo para Firebase Installation ID (FID) e registro recomendado pelo SDK, inclusive no script local de envio.

Registro do primeiro check (27/11/2026): projeto `savio-barbearia-teste` criado pelo usuário no plano Spark; aplicativo Android `br.com.saviobarbearia` registrado com o nome `Savio Barbearia Android Teste`. O console confirmou o cadastro e avançou para a configuração do arquivo do app. SDK e recebimento FCM pertencem aos próximos checks.

Configuração Android (27/11/2026): assistente do console concluído. Arquivo `google-services.json` validado para o projeto/pacote e colocado em `android/app/`, ignorado pelo Git. Plugin Google Services 4.6.0, Firebase BoM 35.2.0 e Firebase Messaging adicionados ao Gradle; `:app:assembleDebug` concluiu com sucesso. A credencial de envio do backend e o recebimento real no aparelho ainda estão pendentes; por isso o segundo check permanece aberto.

Conclusão do segundo check (27/11/2026): após autorização explícita do usuário, chave de conta de serviço gerada e movida de Downloads para `%LOCALAPPDATA%\SavioBarbearia\credentials\firebase-admin.json`, fora do repositório. Pasta restrita ao usuário atual e SYSTEM; variável de usuário `GOOGLE_APPLICATION_CREDENTIALS` aponta para esse arquivo. Conteúdo e chave RSA validados sem expor segredos. A autenticação de envio será validada quando o backend for implementado; o próximo check é obter o token do A30s e receber uma mensagem de teste.

## 2. Receber eventos no Android

- [x] Integrar o recebimento FCM à fila Room existente, com `eventId` e validade.
- [x] Tratar atualização do registro FID e deduplicação de mensagens.
- [x] Exibir recebimento, pendências e falhas no diagnóstico.

**Validação:** evento recebido fica salvo; reenviar o mesmo ID não cria outra entrada nem repete uma fala concluída.

Primeiro check da etapa 2 (27/11/2026): serviço FCM integrado ao Room com validação do contrato `announcement.v1`. Build compilado e instalado no A30s. Evento `queue-check-20261127-01` recebido e salvo; reenvio identificado como duplicado. Consulta direta do banco (incluindo WAL, com processo parado) confirmou uma única linha `PENDING`, zero tentativas, validade de 1.800.000 ms. App reaberto após a conferência. O usuário processou manualmente a pendência remota e confirmou a fala. A reprodução automática ainda não foi implementada. Contrato em `fcm-event-contract.md`; atualização do registro FID e validação de duplicatas após conclusão são o check atual.

Segundo check da etapa 2 (27/11/2026): migração da API obsoleta de token para Firebase Installation ID (FID), usando o modo FID, `register()` e callback `onRegistered()`. Build e instalação passaram no Galaxy A30s; callback persistiu o identificador e horário no armazenamento privado, sem mostrá-lo. O script local foi migrado para enviar em `message.fid`. Reenvio de `queue-check-20261127-01`, já falado e `COMPLETED`, foi recebido como `Evento duplicado; fila preservada.`. Consulta ao Room confirmou uma única linha, ainda `COMPLETED`, tentativa 1. A duplicata não voltou para processamento nem gerou nova fala.

Terceiro check da etapa 2 (27/11/2026): usuário confirmou no A30s que o diagnóstico atualizado mostra registro FCM, último recebimento, estados/contagem da fila e falhas. Etapa 2 concluída.

## 3. Criar o backend mínimo

- [x] Criar Spring Boot com módulos `devices`, `events` e `notifications`, seguindo a organização acordada.

O primeiro check da etapa 3 foi validado com a compilação pelo Maven Wrapper e o retorno `UP` do endpoint de saúde da aplicação local.

- [x] Cadastrar e atualizar o FID do aparelho em uma rota de teste protegida.
- [x] Criar operação para gerar um evento simulado e enviá-lo pelo FCM.

Envio pelo Spring Boot validado no Galaxy A30s. A rota retornou HTTP 202 e o Android confirmou que o mesmo evento foi salvo na fila.

- [x] Registrar envio, resposta do FCM e falhas, sem expor tokens ou credenciais nos logs.

Etapa 3 concluída. Validação local com um FID registrado e um FID sem registro confirmou HTTP 202 e 502, respectivamente. Os logs registraram tentativa, aceite e falha pelo `eventId`, sem incluir os FIDs ou a chave da rota.

**Validação:** backend rodando no computador envia um evento ao A30s; aceitação pelo FCM é registrada separadamente do recebimento no celular.

## 4. Validar o fluxo completo

- [x] Reproduzir o evento recebido quando o Android permitir; manter pendente e informar quando o início imediato for impedido.
- [x] Registrar recebimento e resultado da reprodução para distinguir envio, entrega e conclusão.
- [x] Testar app aberto, segundo plano, tela bloqueada, removido dos recentes e Doze.
- [x] Testar duplicatas, expiração, perda/retorno de rede e recuperação após force-stop/reinício com reabertura do app.

**Validação:** comparar horários e estados em cada cenário; documentar atrasos e bloqueios sem prometer entrega ou voz imediata em todas as condições.

Expiração validada no A30s. O evento `matrix-expired-01` chegou com validade vencida e ficou `EXPIRED` com zero tentativas após o processamento da fila. O anúncio válido de controle `matrix-expired-control-01` ficou `COMPLETED` com uma tentativa.

Perda e retorno de rede validados no A30s com `matrix-offline-0f9f80f0`. O Firebase aceitou o envio enquanto o aparelho estava sem rede padrão. O Android registrou o recebimento após restaurar a conexão e concluiu a primeira tentativa de reprodução. As configurações de rede usadas antes do teste foram restauradas.

Recuperação validada no A30s. O evento de teste vencido `matrix-recovery-01` continuou `PENDING` com zero tentativas após encerramento forçado e após reinício, desbloqueio e reabertura. Ao chegar o controle válido, a fila marcou o anterior como `EXPIRED` com zero tentativas e concluiu o controle na primeira tentativa. O controle chegou após a janela inicial de 20 segundos e o reenvio com o mesmo ID foi identificado como duplicado. Etapa 4 concluída.

Matriz FCM no Galaxy A30s (27/11/2026). O Android recebeu e concluiu na primeira tentativa em segundo plano (`matrix-background-e53711f2`), com a tela apagada (`matrix-screen-off-f9836c1c`), após remoção dos recentes (`matrix-removed-recents-01`) e sob Doze forçado (`matrix-doze-f31c9021`, estado `IDLE`). O usuário confirmou que ouviu esses quatro anúncios. Doze forçado foi desativado ao final. Depois que o usuário configurou o bloqueio de tela, o evento `matrix-locked-screen-01` também foi recebido e concluído na primeira tentativa. O ADB confirmou o bloqueio ativo antes do envio e após a conclusão.

Reprodução automática validada no A30s (Android 11). O evento `auto-voice-stage4-02` chegou por FCM e atingiu `COMPLETED` com uma tentativa no Room. O bloqueio de início em segundo plano do Android 12 ou superior ainda precisa ser exercitado em aparelho compatível.

Rastreamento validado no A30s com o evento `0edc3818-437c-4d3e-b446-d9ba09275ffc`. O mesmo ID apareceu no aceite do backend, no recebimento pelo Android e no resultado `COMPLETED` da primeira tentativa. O usuário confirmou que ouviu. O reenvio foi registrado como duplicado e o log mostrou um único resultado de reprodução.

## 5. Fechar a avaliação

- [x] Executar uma sessão com intervalos entre eventos e observar estabilidade e bateria.
- [ ] Registrar limitações, resultados e pendências; repetir no Redmi quando identificado.
- [ ] Decidir os ajustes necessários antes de avançar para agenda, WhatsApp, IA e interface final.

Sessão no Galaxy A30s com USB desconectado, em 27/11/2026. Três envios, nos minutos 1, 7 e 13, foram aceitos pelo Firebase. Para cada ID, o Android registrou recebimento e `COMPLETED` com uma tentativa. O usuário ouviu os três e informou 94% de bateria no início e 93% no fim. A conferência via USB ocorreu cerca de 14 minutos após o início. A variação é do aparelho durante a sessão e não isola o consumo do app.

**Aceite:** evento remoto rastreável até o estado final no Android, fila preservada, duplicatas controladas e limitações de execução documentadas.
