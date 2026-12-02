# Aplicativo Android

Módulo atual: `:app`, Kotlin + Jetpack Compose.

Abra esta pasta (`android/`) no Android Studio. O Gradle Wrapper está fixado em 9.6.0; a primeira sincronização baixa as dependências necessárias. O projeto usa AGP 9.5.1, compile/target SDK 37, Build Tools 37.0.0 e Java 17 como destino de bytecode. O Android SDK foi preparado em `%LOCALAPPDATA%\Android\Sdk` com Platform 37.0, Build Tools 37.0.0 e Platform Tools. A Platform 37 está identificada como preview do Android 17 na documentação de setup; reteste quando sair a versão final. `local.properties` contém o caminho desta máquina e é ignorado pelo Git.

A base Compose atual não usa permissões protegidas do Android. A permissão de notificações será configurada junto com o serviço de reprodução, quando essa funcionalidade for implementada.

Pacote: `br.com.saviobarbearia`. As pastas `.gitkeep` reservam os pacotes acordados para implementação gradual.
