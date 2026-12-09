# Voz dos anúncios

- Voz escolhida: Cedar, da OpenAI.
- Integração prevista: API Realtime com `gpt-realtime-2.1-mini`. O backend gera o áudio e o Android reproduz o arquivo.
- Estilo: português brasileiro, tom descontraído, pausa breve depois da saudação e horário falado com clareza.

Frase de referência aprovada:

> Faala jogador. Seu próximo cliente é o Pedro. O corte está marcado para as duas e meia da tarde.

Para a prévia, usar o toque inteiro, seguido de aproximadamente 1,4 segundo de pausa e da fala da Cedar (ajuste solicitado em 07/12/2026; antes eram 0,4 segundo). O MP3 original está em `android/app/src/debug/res/raw/cedar_preview_chime.mp3`. O toque dura cerca de 2 segundos e foi publicado por eqylizer sob CC0. [Three-Note Doorbell or Notification](https://freesound.org/people/eqylizer/sounds/624599/)

A prévia foi aprovada de ouvido no Galaxy A30s em 29/11/2026. O clipe aprovado está em `android/app/src/debug/res/raw/cedar_preview.m4a`. Ele usa a saudação “Faala jogador!” com alongamento leve e uma pausa de cerca de 0,3 segundo antes do restante da fala. Use esse clipe como referência de ritmo e timbre.

A frase é um exemplo de lembrete. Nome do cliente, serviço e horário virão da agenda. Marcações e cancelamentos terão frases próprias.

## Ajuste de volume e pausa — 07/12/2026

- Usuário solicitou aviso mais alto e intervalo maior entre o toque e a voz, relatando fade-in no som do Redmi.
- Aplicado ganho de 4 dB ao clipe compartilhado `cedar_preview.m4a` e inserido um segundo de silêncio na posição 1,7 segundo, dentro da pausa existente. O toque inteiro e o ritmo da fala foram preservados. Botão e anúncio remoto continuam usando esse mesmo recurso.
- Pico decodificado medido por FFmpeg passou de -6,2 dBFS para -2,2 dBFS, sem saturação digital detectada. A nova duração é aproximadamente 8,9 segundos; voz começa em cerca de 2,88 segundos. Destaque visual da fala ajustado de 1850 para 2850 ms em `MotionTokens`.
- Usuário aprovou de ouvido a revisão no Redmi em 07/12/2026 após instalação e uso do botão de teste. A conferência remota da nova revisão ainda não foi repetida. Ajuste de volume na interface fica como [implementação futura](product-requirements.md), mantendo a pausa fixa.
- Fonte anterior recuperável pelo Git em `d18a6fe:android/app/src/debug/res/raw/cedar_preview.m4a`. Processamento: dividir em 1,7 s, inserir silêncio mono/24 kHz de 1 s, concatenar e aplicar `volume=4dB`; saída AAC mono/24 kHz a 128 kbit/s. Evitar reaplicar ganho sobre a versão já processada.

## Segunda revisão de volume para a caixa definitiva — 07/12/2026

- Após experimentar a caixa em que o sistema ficará conectado, o usuário pediu mais volume. A aprovação anterior não foi suficiente para esse acessório.
- Refeito o áudio a partir da fonte original em `d18a6fe`, preservando a inserção de 1 segundo de silêncio em 1,7 s. Aplicado `loudnorm=I=-14:TP=-2:LRA=7`, com saída AAC mono/24 kHz a 128 kbit/s. A normalização dinâmica eleva o nível médio limitando os picos, em vez de apenas somar ganho e saturar.
- Arquivo final medido: -14,94 LUFS integrados, pico verdadeiro -1,91 dBTP, duração 8,9 s. Versão anterior: -20,61 LUFS; aumento de aproximadamente 5,7 LU. Pausa e sincronização visual preservadas.
- Botão e anúncio remoto usam o mesmo recurso atualizado. Após instalar e testar no Redmi com a caixa definitiva, o usuário confirmou em 07/12/2026 que o volume ficou suficiente. O volume do celular e da caixa também influencia o resultado. Não foi repetida a matriz remota com esta revisão.

## Validação inicial no Redmi A5

- [x] Validar no aparelho a implementação do aviso remoto com o mesmo clipe aprovado do botão **Ouvir Cedar**, com o toque de três notas, a pausa e a fala.
- [x] Confirmar no Redmi A5 que o botão e o aviso remoto tocam o mesmo áudio.

Implementação preparada em 02/12/2026: o backend e `Send-FcmQueueProbe.ps1` enviam a frase de referência acima. Na variante debug, o serviço reconhece essa frase exata e reproduz o recurso `cedar_preview`, usado também pelo botão, sem inicializar o TTS. Outros textos e a variante release continuam usando TTS. A fila registra conclusão no callback do player; parar ou perder foco de áudio que interrompa a reprodução registra interrupção. Perda transitória com ducking continua sem cancelar o clipe. Não há geração de áudio dinâmico nem necessidade de chave OpenAI neste teste.

Validação no Redmi em 07/12/2026: evento `redmi-initial-7c5beda0` recebido e persistido como `COMPLETED` na primeira tentativa. Usuário confirmou que ouviu, que o áudio foi igual ao botão e que conseguiu interromper a prévia. Música, Bluetooth e interrupção do anúncio remoto ainda dependem da matriz específica.

Validação pelo backend Python no Galaxy A30s em 08/12/2026: o APK debug atualizado registrou `playback_source=cedar_clip`; o evento terminou `COMPLETED` na primeira tentativa e o usuário confirmou a voz Cedar. Um pedido transitório de ducking do SystemUI não interrompeu a reprodução após o ajuste do serviço.

## Troca para voz masculina

Requisito futuro: substituir a voz atual dos avisos por uma voz masculina em português brasileiro.

- [ ] Ouvir amostras e aprovar a voz antes de substituir o áudio atual.
- [ ] Aplicar a mesma voz ao botão **Ouvir teste** e aos anúncios remotos recebidos pelo Firebase, mantendo o toque e a pausa aprovados.
- [ ] Validar os dois caminhos no Redmi A5 com a caixa Bluetooth da barbearia, conferindo clareza e volume da fala.
