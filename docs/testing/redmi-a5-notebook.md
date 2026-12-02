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
