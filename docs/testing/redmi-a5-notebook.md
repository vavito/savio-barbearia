# Teste do Redmi A5 pelo notebook

## Preparar o notebook

1. Clone o repositório privado. Se já tiver uma cópia local, atualize com `git pull`.
2. Instale Java 21, Android SDK com a plataforma e Build Tools 37 e Platform Tools (ADB). Configure a localização do SDK no Android Studio ou em `android/local.properties`.
3. Coloque o arquivo de configuração do projeto Firebase de teste em `android/app/google-services.json`. Ele está ignorado no Git.
4. Configure a credencial de envio do Firebase no notebook e aponte `GOOGLE_APPLICATION_CREDENTIALS` para o arquivo guardado fora do repositório. No PowerShell, confirme que a variável está disponível no processo que inicia o backend.
5. Na pasta `android/`, rode `.\gradlew.bat :app:assembleDebug`. Na pasta `backend/`, siga o [README do backend](../../backend/README.md) para executar localmente com a chave de teste definida.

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
- Build Android completo: bloqueado pela ausência de `android/app/google-services.json`. Não foi criado arquivo substituto nem APK pronto para instalação.
- Compilação isolada: `.\gradlew.bat :app:compileDebugKotlin -x :app:processDebugGoogleServices --console=plain` concluiu com sucesso, sem inventar configuração Firebase. Houve um aviso de API de acessibilidade obsoleta em `AgendaPrototype.kt`, fora desta alteração. Esse comando verifica o código Kotlin, mas não substitui o build completo nem valida FCM.
- Lint: a tentativa com `:app:lintDebug` e a tarefa Google Services excluída foi bloqueada em `mapDebugSourceSetPaths`, que depende da saída de Google Services. Reexecutar com o arquivo real antes de instalar.
- Credencial de serviço Firebase: ausente no caminho documentado `%LOCALAPPDATA%\SavioBarbearia\credentials\firebase-admin.json`. O envio real não foi executado. Configurar `GOOGLE_APPLICATION_CREDENTIALS` ao disponibilizar a credencial fora do repositório e definir `SAVIO_TEST_API_KEY` no processo que inicia o backend.

### Pendências para continuar

1. Disponibilizar o `google-services.json` original do projeto `savio-barbearia-teste` em `android/app/` e a credencial de envio fora do repositório. Não colar chaves em documentos ou commits.
2. A partir de `android/`, executar `.\gradlew.bat :app:assembleDebug :app:lintDebug` no PowerShell.
3. Com o Redmi disponível, registrar modelo e Android/API sem número de série; instalar o APK e validar o mesmo áudio no botão e no evento remoto.
4. Repetir a matriz funcional da issue #1, incluindo parar o clipe, perda de foco, mídia/Bluetooth, duplicatas e expiração. Registrar `eventId`, estado final e resultado auditivo separadamente.

Nenhum resultado funcional, consumo de bateria ou versão de Android foi registrado para o Redmi nesta preparação.
