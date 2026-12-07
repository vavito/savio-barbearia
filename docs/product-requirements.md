# Requisitos do cliente

Requisitos informados pelo usuário em 07/12/2026. Este documento registra o comportamento desejado; não indica funcionalidades já implementadas ou testadas.

## Aparelho de destino

- Redmi A5 com Android 15/API 35, confirmado por ADB e pelo usuário.
- Manter a validação de avisos e áudio nesse aparelho. Resultados técnicos e auditivos ficam em [testes do Redmi](testing/redmi-a5-notebook.md).

## Lembrete com 15 minutos de antecedência

- O barbeiro deve receber o aviso de lembrete 15 minutos antes do início do atendimento.
- O atendimento pelo WhatsApp deve enviar também um lembrete ao cliente nesse mesmo momento, 15 minutos antes do horário marcado.
- Os dois lembretes devem se referir ao mesmo agendamento e ser programados para o mesmo instante. Recebimento nos canais depende das respectivas entregas e conexões.
- O valor de 5 minutos presente nas referências do protótipo é uma amostra anterior; a antecedência solicitada pelo cliente é de 15 minutos. A interface ainda precisa ser ajustada na etapa de implementação.

## Cancelamento e reagendamento pelo WhatsApp

Quando o cliente cancelar o atendimento:

1. Registrar o cancelamento do agendamento atual.
2. Perguntar no atendimento pelo WhatsApp se ele deseja reagendar.
3. Se desejar, mostrar os horários disponíveis para escolher um novo atendimento.

Os horários apresentados devem vir da disponibilidade real da agenda. O fluxo de escolha e confirmação do novo horário ainda precisa ser implementado.

## Ajuste de volume dos avisos — implementação futura

- Incluir somente um controle de volume em **Avisos por voz**, com preferência salva no aparelho.
- Aplicar o volume escolhido ao botão **Ouvir teste** e aos anúncios remotos.
- Manter a pausa entre toque e voz fixa, conforme a versão aprovada no Redmi. Não incluir ajuste de pausa.
- O resultado sonoro também depende do volume do celular e da caixa Bluetooth.
- Registrado em 07/12/2026 por solicitação do usuário como trabalho futuro; não implementar nesta etapa.

## Estado atual

- Android 15 e o clipe de teste foram confirmados no Redmi.
- Lembretes de agenda em 15 minutos, envio ao cliente pelo WhatsApp e reagendamento com disponibilidade são requisitos para as próximas etapas, ainda não validados.
- Testes locais e remotos realizados no Redmi estão registrados no [guia de testes](testing/redmi-a5-notebook.md). Sessão prolongada de bateria não executada por decisão do usuário.
- Usuário aprovou o aumento de volume e a pausa maior do clipe em 07/12/2026; controle de volume na interface continua como implementação futura.
