# Credencial Firebase do backend local

Projeto de teste: `savio-barbearia-teste`.

O Android usa `android/app/google-services.json`. O backend usa uma credencial própria de servidor; a chave privada nunca deve entrar no aplicativo Android.

Para desenvolvimento local, o Firebase Admin SDK Java pode carregar a credencial pelo mecanismo Application Default Credentials. Ao usar um JSON de conta de serviço, apontar `GOOGLE_APPLICATION_CREDENTIALS` para um arquivo fora do repositório, por exemplo `%LOCALAPPDATA%\SavioBarbearia\credentials\firebase-admin.json`. Configurar o projeto como `savio-barbearia-teste`.

A geração de uma chave privada cria acesso persistente aos serviços permitidos à conta de serviço. A chave da conta Firebase Admin SDK tem acesso administrativo e deve ser mantida localmente, sem impressão em logs ou envio ao APK. Para implantação, avaliar identidade da plataforma e uma conta com permissões limitadas ao necessário.

Estado: SDK Android configurado e build debug validado. Chave gerada após autorização explícita do usuário e armazenada no caminho local acima; pasta com acesso restrito ao usuário atual e SYSTEM. A variável de usuário `GOOGLE_APPLICATION_CREDENTIALS` foi configurada (novos terminais/processos recebem o valor; reiniciar a IDE quando necessário). O arquivo foi movido de Downloads, sem cópia no projeto. O envio real e as permissões efetivas de envio ainda serão validados com o backend.

Referências: [Firebase Admin SDK](https://firebase.google.com/docs/admin/setup), [autenticação FCM](https://firebase.google.com/docs/cloud-messaging/send/v1-api).
