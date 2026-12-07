# Voz dos anúncios

- Voz escolhida: Cedar, da OpenAI.
- Integração prevista: API Realtime com `gpt-realtime-2.1-mini`. O backend gera o áudio e o Android reproduz o arquivo.
- Estilo: português brasileiro, tom descontraído, pausa breve depois da saudação e horário falado com clareza.

Frase de referência aprovada:

> Faala jogador. Seu próximo cliente é o Pedro. O corte está marcado para as duas e meia da tarde.

Para a prévia, usar o toque inteiro, seguido de 0,4 segundo de silêncio e da fala da Cedar. O MP3 original está em `android/app/src/debug/res/raw/cedar_preview_chime.mp3`. O toque dura cerca de 2 segundos e foi publicado por eqylizer sob CC0. [Three-Note Doorbell or Notification](https://freesound.org/people/eqylizer/sounds/624599/)

A prévia foi aprovada de ouvido no Galaxy A30s em 29/11/2026. O clipe aprovado está em `android/app/src/debug/res/raw/cedar_preview.m4a`. Ele usa a saudação “Faala jogador!” com alongamento leve e uma pausa de cerca de 0,3 segundo antes do restante da fala. Use esse clipe como referência de ritmo e timbre.

A frase é um exemplo de lembrete. Nome do cliente, serviço e horário virão da agenda. Marcações e cancelamentos terão frases próprias.

## Pendente para o teste no Redmi A5

- [x] Validar no aparelho a implementação do aviso remoto com o mesmo clipe aprovado do botão **Ouvir Cedar**, com o toque de três notas, a pausa e a fala.
- [x] Confirmar no Redmi A5 que o botão e o aviso remoto tocam o mesmo áudio.

Implementação preparada em 02/12/2026: o backend e `Send-FcmQueueProbe.ps1` enviam a frase de referência acima. Na variante debug, o serviço reconhece essa frase exata e reproduz o recurso `cedar_preview`, usado também pelo botão, sem inicializar o TTS. Outros textos e a variante release continuam usando TTS. A fila registra conclusão no callback do player; parar ou perder foco de áudio registra interrupção. Não há geração de áudio dinâmico nem necessidade de chave OpenAI neste teste.

Validação no Redmi em 07/12/2026: evento `redmi-initial-7c5beda0` recebido e persistido como `COMPLETED` na primeira tentativa. Usuário confirmou que ouviu, que o áudio foi igual ao botão e que conseguiu interromper a prévia. Música, Bluetooth e interrupção do anúncio remoto ainda dependem da matriz específica.
