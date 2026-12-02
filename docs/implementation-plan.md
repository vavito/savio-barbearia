# Plano de implementação — prova de conceito Android

Objetivo: validar anúncios locais por voz no Samsung, incluindo fila, tela bloqueada e interação com outros aplicativos. Sem backend, FCM, WhatsApp ou IA nesta entrega.

Os checks começam desmarcados. Marcar somente após execução e registro da evidência correspondente. Um resultado limitado pelo sistema deve ser documentado, sem ser apresentado como sucesso.

## 1. Preparar o projeto e o aparelho

- [x] Criar projeto Kotlin + Compose com módulo `:app` e organização acordada.
- [x] Configurar Gradle Wrapper, SDK e permissões necessárias para os recursos usados.
- [x] Registrar modelo Samsung, versão Android/API, versão do app e estado de Economia de bateria.
- [x] Gerar APK de debug, instalar e abrir no Samsung.

**Validação:** build concluído e tela inicial aberta no aparelho real. Conferir compatibilidade com Android 12 e separar requisitos de versões posteriores.

Nota do segundo check: Gradle Wrapper 9.6.0 e Android SDK Platform 37.0, Build Tools 37.0.0 e Platform Tools estão configurados. A Platform 37 aparece na documentação de setup como preview do Android 17; vamos retestar quando a versão final estiver disponível. A tela Compose atual não usa recursos protegidos e não precisa de permissões de runtime; permissões de notificação serão avaliadas quando adicionarmos o serviço e a notificação de reprodução. O SDK foi instalado em `%LOCALAPPDATA%\Android\Sdk`; `local.properties` fica local e não deve ser versionado.

Nota do terceiro check: o aparelho confirmou modelo SM-A307GT, Android 11 (API 30) e patch de segurança 2023-05-01. O modo Economia de bateria estava desligado durante a consulta; a carga estava em 100% com USB conectado. A versão configurada do app é `0.1.0`. Após instalar, ADB reportou AppOps no padrão `allow`, app fora da whitelist de Doze e standby bucket `Active`; a tela específica da One UI deve ser observada no teste prolongado. Consulte [o registro do aparelho](testing/galaxy-a30s.md).

Nota do quarto check: `:app:assembleDebug` concluiu com `BUILD SUCCESSFUL`; APK instalado no Galaxy A30s e `MainActivity` aberta (`Status: ok`, `Complete`). APK gerado em `android/app/build/outputs/apk/debug/app-debug.apk`. Isso valida o esqueleto e a abertura inicial; os testes de TTS começam na etapa 2.

## 2. Reproduzir voz local

- [x] Criar tela com mensagem de exemplo e botão de teste exclusivo do debug.
- [x] Inicializar TTS, verificar `pt-BR` e informar ausência de mecanismo ou dados de voz.
- [x] Exibir estado e resultado da fala usando callbacks, incluindo erro e interrupção.
- [x] Verificar voz offline em modo avião.

**Validação:** mensagem compreensível, conclusão registrada pelo callback e falha apresentada sem travamento quando a voz estiver indisponível.

Nota da etapa 2, check 1: tela de anúncio de exemplo criada em Compose. O botão de teste aparece apenas em build debug; foi tocado no Galaxy A30s e atualizou o estado visual. `:app:assembleDebug` concluiu e o APK foi instalado/aberto. O botão ainda não chama TTS; isso pertence ao próximo check.

Nota da etapa 2, check 2: manifesto declara a consulta `TTS_SERVICE` exigida para visibilidade do mecanismo em apps que rodam no Android 11. O app inicializou o TTS no Galaxy A30s, confirmou suporte a `pt-BR` e `speak()` aceitou o texto do exemplo. A aceitação do pedido não mede conclusão audível; callbacks ficam no próximo check.

Nota da etapa 2, check 4: em 12/11/2026, o usuário confirmou reprodução completa, alta e clara com conexão e no teste em modo avião, seguindo o roteiro de fechar e reabrir o app sem Wi-Fi ou dados móveis. Resultado válido para o mecanismo e a voz instalados neste Galaxy A30s; repetir no Redmi.

Nota da etapa 2, check 3: callbacks de início, conclusão, erro e interrupção implementados com identificação da fala ativa para ignorar eventos antigos. No Galaxy A30s com Android 11, o estado visual passou a “Anúncio concluído.” ao terminar normalmente e “Anúncio interrompido antes de terminar.” ao parar durante a fala. Build debug concluído e APK instalado. O caminho de erro foi implementado, mas não foi forçado em execução; validar também quando houver indisponibilidade real do mecanismo ou dos dados de voz.

## 3. Testar reprodução fora da tela e Audio Focus

- [x] Implementar serviço de reprodução com notificação e ação de parar, iniciado a partir da interface visível.
- [x] Criar teste local com atraso curto, restrito ao debug, para bloquear a tela ou abrir outro app antes do anúncio; não usar alarme exato para contornar restrições.
- [x] Solicitar foco temporário, liberá-lo ao terminar e tratar foco negado ou perdido.
- [x] Comparar pausa solicitada e redução de volume com Spotify e YouTube.
- [x] Testar alto-falante e Bluetooth, inclusive desconexão durante a fala.

**Validação:** registrar se a voz toca com tela bloqueada e outro app aberto, se é inteligível e como o áudio concorrente se comporta depois. Não aumentar volume global automaticamente nem prometer retomada do outro app.

Nota da etapa 3, check 1: serviço de reprodução em primeiro plano, canal e notificação contínua com ação `Interromper fala` implementados. No Galaxy A30s com Android 11, `dumpsys` confirmou `isForeground=true`, a notificação do canal `announcement_playback` e a ação ligada ao serviço. Reprodução normal atualizou a tela para “Anúncio concluído.”; interrupção pelo controle do app atualizou para “Anúncio interrompido antes de terminar.”. O toque direto da ação na área de notificações e a reprodução com a tela bloqueada ficam para validação posterior. O Android 13+ solicita permissão de notificações ao iniciar o teste; negar a permissão não impede o serviço, mas limita a exibição da notificação na gaveta.

Nota da etapa 3, check 2: botão de teste debug inicia uma espera de 10 segundos com `Handler.postDelayed`, mantendo o serviço em primeiro plano e a notificação com opção de parar. No Galaxy A30s, abri Configurações antes do término da espera; o serviço continuou em primeiro plano, iniciou a fala e o callback atualizou o app para “Anúncio concluído.”. Em 13/11/2026, o usuário confirmou que ouviu o anúncio enquanto Configurações estava aberta e, em uma validação posterior, que ele também tocou com a tela desligada; ao voltar ao app, viu “ANÚNCIO CONCLUÍDO”. O serviço e a notificação foram removidos ao concluir. Não foi usado `AlarmManager`/alarme exato. O atraso é aproximado e pode se estender se o aparelho entrar em repouso profundo.

Nota da etapa 3, check 3: o serviço solicita `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` com atributos `USAGE_MEDIA`/`CONTENT_TYPE_SPEECH`, os mesmos configurados no TTS. No Galaxy A30s, `dumpsys audio` mostrou o serviço como dono do foco durante a fala; após o callback de conclusão, o foco foi abandonado, a pilha ficou sem o app e a notificação/serviço encerraram. Negação e perda de foco tratadas como estados visíveis com parada da fala; esses dois casos não foram induzidos artificialmente e serão observados também no teste com Spotify/YouTube.

Nota de ajuste, 13/11/2026: a pedido do usuário, a build passou de `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` para `AUDIOFOCUS_GAIN_TRANSIENT`, que solicita pausa temporária da mídia. O build foi instalado no Galaxy A30s. O usuário confirmou que Spotify e YouTube pausaram durante o anúncio e retomaram quando a fala terminou; comparação concluída.

Nota da etapa 3, check 5: em 13/11/2026, o usuário confirmou a fala pelo alto-falante do Galaxy A30s e por fone Bluetooth, com pausa e retomada da mídia ao redor do anúncio. Ao desconectar o Bluetooth durante a fala, o anúncio continuou pelo alto-falante do aparelho. Check concluído para este Galaxy e este fone; outros modelos Bluetooth ainda podem se comportar de forma diferente.

## 4. Adicionar fila e recuperação mínima

- [x] Persistir eventos e estados no Room; processar um evento por vez.
- [x] Deduplicar por `eventId` e adicionar envio de lote no debug.
- [x] Permitir consultar pendências e repetir manualmente um anúncio.
- [x] Definir validade dos eventos e tratar reprodução interrompida como resultado incerto.

**Validação:** no Galaxy A30s, três eventos distintos tocaram em sequência e foram salvos como concluídos; o usuário confirmou que ouviu os três sem sobreposição e que o reenvio dos mesmos IDs ficou silencioso (`0 novo(s); 3 duplicado(s)`). Um evento deixado em reprodução durante o encerramento do processo foi recuperado como `Resultado incerto`; a repetição manual foi concluída na segunda tentativa. O usuário também confirmou que o lote de 20 tocou em sequência, que seu reenvio ficou silencioso (`0 novo(s); 20 duplicado(s)`) e que uma pendência sobreviveu à parada forçada/reabertura do app; ao processá-la, expirou sem fala. Etapa 4 validada no Galaxy A30s.

Nota de implementação: o Room usa schema versão 1. Eventos expiram após 30 minutos; eventos `PLAYING` encontrados quando um novo processo abre tornam-se `INTERRUPTED_UNCERTAIN`. O serviço aguarda um callback TTS por evento e só então avança. Se o processo terminar depois de a fala ocorrer, mas antes de gravar `COMPLETED`, o resultado é incerto e a repetição manual pode falar o anúncio outra vez; não há garantia de execução exatamente uma vez.

## 5. Rodar a sessão de testes e decidir o próximo passo

- [x] Disponibilizar diagnóstico básico: aparelho, Android, TTS, notificações, fila e último erro.
- [x] Executar a matriz abaixo e registrar resultado esperado versus observado.
- [x] Fazer teste prolongado com intervalo entre anúncios; observar estabilidade e bateria.
- [x] Registrar limitações e decidir se o desenho permite avançar para FCM.

Nota do primeiro check da etapa 5: cartão de diagnóstico adicionado ao build debug. No Galaxy A30s, mostrou `samsung SM-A307GT`, Android 11/API 30, app 0.1.0, voz pt-BR disponível, notificações ativadas, 33 eventos salvos (31 concluídos e 2 expirados) e nenhuma falha registrada. Contagens e última falha vêm do Room; estado de notificações pode ser atualizado pelo botão do cartão.

| Cenário | Resultado esperado | Observado no Galaxy A30s |
|---|---|---|
| App aberto | Voz e callback de conclusão | **Confirmado:** voz pt-BR clara; a tela indicou conclusão. |
| Segundo plano e tela bloqueada | Fala durante a espera e com a tela apagada | **Confirmado:** usuário ouviu o anúncio com Configurações aberta e com a tela desligada. |
| Removido dos recentes | Observar se o serviço continua e registrar a influência da One UI | **Confirmado pelo usuário:** saiu do app, removeu-o dos recentes e o anúncio agendado para 10 s tocou. Não equivale a force-stop. |
| Force-stop | Sem promessa de execução após parada; estado recuperado ao reabrir | **Confirmado:** evento interrompido virou resultado incerto; pendência de teste sobreviveu à parada e reabertura. |
| Spotify e YouTube | Pausa durante a fala e retomada ao terminar | **Confirmado pelo usuário:** os dois pausaram e retomaram. |
| Bluetooth | Saída no fone e continuidade ao desconectar | **Confirmado pelo usuário:** fala no fone e continuação no alto-falante após desconectar. |
| Modo avião | Voz local disponível sem rede | **Confirmado pelo usuário:** voz offline reproduzida. |
| Lote e duplicatas | Ordem, ausência de sobreposição e deduplicação | **Confirmado pelo usuário:** lote de 20 em sequência; reenvio 0 novo/20 duplicados e silencioso. |
| Reinício do aparelho | Estado recuperado ao reabrir, sem voz automática prometida | **Confirmado pelo usuário:** após reiniciar, a pendência de teste permaneceu disponível; ao processá-la, apareceu como `Expirado`. |
| Restrição de bateria / Doze | Execução e atrasos sob restrição real | **Confirmado pelo usuário:** ADB forçou `IDLE`; o anúncio foi ouvido, TTS terminou e a fila registrou `Concluído`. O aparelho voltou a `ACTIVE` após `unforce`/`battery reset`. |
| Notificações desativadas | Diagnóstico e comportamento da notificação | **Confirmado pelo usuário:** Configurações bloqueou notificações, o diagnóstico mostrou `Bloqueadas` e o anúncio ainda foi ouvido. TTS concluiu sem falha; notificações foram restauradas a `Ativadas`. |
| Longo intervalo sem anúncios | Validade da sessão e bateria ao longo do tempo | **Confirmado pelo usuário:** após 1 hora sem anúncios, bateria foi de 100% para 97%; app abriu e reproduziu um anúncio de teste depois do intervalo. A queda é medida geral do aparelho, não atribuída só ao app. |

Os resultados confirmados vêm dos checks anteriores e da confirmação do usuário. O teste prolongado cobre um intervalo de uma hora neste aparelho; não é uma medição isolada de consumo do aplicativo nem garantia para outros modelos.

**Decisão da prova de conceito:** avançar para um protótipo FCM + backend mínimo, usando a etapa remota para medir entrega e início permitido da reprodução. Isso não é aprovação para produção: ainda não houve teste FCM real, teste no Redmi ou validação em Android/One UI mais recentes. Uma fala interrompida entre o áudio e a gravação de `COMPLETED` pode continuar incerta e repetir se o barbeiro tentar novamente.

**Aceite da prova de conceito:** APK instalável, voz local validada, fila funcional e resultados reproduzíveis documentados. Limitações de segundo plano devem estar explícitas. Um teste no Samsung não aprova automaticamente o Redmi ou Androids mais recentes.

## Entregáveis e continuidade

- Projeto Android e APK de debug.
- Instruções curtas de instalação e teste.
- Registro em `docs/testing/galaxy-a30s.md` com modelo, versões, resultados e consumo observado.
- Depois: FCM e backend mínimo para medir entrega remota e início permitido do serviço; repetir os testes no Redmi quando identificado.
