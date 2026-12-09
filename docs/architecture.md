# Arquitetura

## Escopo e decisões

- Frontend: aplicativo Android nativo, Kotlin + Jetpack Compose + ViewModel. Não haverá frontend web.
- Android começa com um módulo Gradle `:app`, organizado por funcionalidade.
- Backend: Python com FastAPI, organizado por módulos de negócio. Cadastro de aparelhos em memória no protótipo. PostgreSQL fica para a fase de persistência da agenda.
- O protótipo cobre anúncios locais e envio remoto pelo Firebase Cloud Messaging (FCM). Agenda real, WhatsApp e geração dinâmica de voz ficam para etapas posteriores.

## Fluxo dos anúncios

```mermaid
flowchart TD
    A[Evento local simulado] --> C[Entrada de eventos]
    B[FastAPI envia pelo FCM] --> C
    C --> D[(Fila persistente local)]
    C --> E[Notificação visual]
    D --> F[Coordenador de anúncios]
    F --> G{Execução e áudio permitidos?}
    G -- Sim --> H[Serviço de reprodução]
    H --> I[Audio Focus]
    I --> J[Clipe Cedar de teste ou TextToSpeech]
    J --> K[Registrar conclusão ou falha]
    K --> D
    G -- Não --> L[Manter pendente e informar o usuário]
```

A tela Compose envia ações ao ViewModel, que salva eventos no Room e inicia o serviço de reprodução. O serviço processa a fila sequencialmente, sem depender da permanência da tela aberta; ele não garante sobrevivência a um encerramento do processo.

- Fila: um anúncio por vez, identificação única por `eventId`, estados pendente, reproduzindo, concluído, falha, resultado incerto e expirado; validade local de 30 minutos.
- Persistência: Room para eventos e tentativas; não depender apenas da fila interna do TTS.
- Voz: o APK debug usa o clipe Cedar para a frase de teste. Os demais anúncios usam TextToSpeech, com verificação de `pt-BR` e de voz offline instalada.
- Áudio: solicitar `AUDIOFOCUS_GAIN_TRANSIENT`; manter o foco durante anúncios consecutivos e liberá-lo quando a fila ficar ociosa ou a fala for interrompida.
- Conclusão: o serviço grava o término informado pelo player ou pelo TextToSpeech.
- Recuperação: preservar pendências e permitir repetição manual. Um evento deixado em reprodução ao encerrar o processo fica com resultado incerto; uma repetição pode falar novamente se a falha ocorrer depois do áudio e antes de gravar a conclusão.

## Organização do repositório

```text
savio_barbearia/
├── android/                 # Aplicativo e seu Gradle Wrapper
├── backend/                 # API FastAPI e configuração Python
├── docs/                    # Arquitetura, plano e resultados dos testes
├── infra/                   # Futuro: ambiente local e implantação
└── README.md
```

As pastas de implementação serão criadas quando necessárias.

### Android

Pacotes dentro de `android/app/src/main/java/br/com/saviobarbearia/`:

```text
app/                         # Activity e Application
announcements/
├── ui/                      # Telas e componentes Compose
├── viewmodel/               # Estado visual e ações
├── domain/                  # Eventos, estados e regras
├── repository/              # Persistência e recuperação
├── service/                 # Serviço Android de reprodução da fila
├── tts/                     # TextToSpeech
└── audio/                   # Audio Focus e interrupções
diagnostics/
├── ui/
└── viewmodel/
settings/
├── ui/
├── viewmodel/
└── repository/
core/
├── database/                # Configuração Room
├── network/                 # Futuro: cliente HTTP
└── ui/theme/                # Tema compartilhado
```

Gerador de eventos simulados em `src/debug/`. Testes de regras em `src/test/`; testes dependentes do Android em `src/androidTest/`. Evitar `service/` genérico: no Android, Service é um componente específico do sistema.

### Backend

Estrutura em `backend/app/`:

```text
main.py                      # Criação da API e registro das rotas
core/                        # Autenticação para as rotas de teste
devices/                     # Cadastro das instalações Android
events/                      # Anúncios simulados
notifications/               # Cliente Firebase Admin
```

Dentro de cada módulo de negócio, criar conforme a necessidade:

```text
controller.py                # Endpoints HTTP
dto.py                       # Dados de entrada e saída
service.py                   # Coordenação das operações
domain.py                    # Conceitos e regras de negócio
repository.py                # Consulta e persistência
client.py                    # Integrações externas
```

Os módulos compartilham operações por meio de serviços ou clientes. Agenda e WhatsApp ganharão módulos próprios quando forem implementados. Veja [como instalar e executar a API](../backend/README.md).

## Limites da solução

- Tela bloqueada e segundo plano precisam ser validados em aparelho real. Force-stop exige reabertura pelo usuário; remoção dos recentes é um cenário diferente.
- Foreground Service `mediaPlayback` é candidato para reprodução. Manter um serviço ocioso durante todo o expediente é hipótese de teste, não decisão aprovada de produção.
- Não prometer reinício automático da voz após reboot, pausa universal de outros aplicativos ou entrega imediata de FCM.
- FCM será sinal de atualização, não fila confiável. Sincronização com backend será necessária na etapa remota.
- Aparelho dedicado com aplicativo visível permanece alternativa se a operação em segundo plano não atingir a confiabilidade desejada.

Referências oficiais para revisar na implementação: [Foreground Services](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start), [tipos de serviço](https://developer.android.com/develop/background-work/services/fgs/service-types), [Audio Focus](https://developer.android.com/media/optimize/audio-focus), [TextToSpeech](https://developer.android.com/reference/android/speech/tts/TextToSpeech), [áudio no Android 17](https://developer.android.com/about/versions/17/changes/bg-audio) e [prioridade FCM](https://firebase.google.com/docs/cloud-messaging/android-message-priority).
