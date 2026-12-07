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

## Operação e atendimento — respostas do cliente em 07/12/2026

- Usar o número atual da barbearia, já utilizado no WhatsApp Business.
- Objetivo inicial: automatizar o atendimento completo. Cliente pode marcar, cancelar e reagendar pelo WhatsApp sem aprovação do barbeiro.
- Preservar a possibilidade de atendimento manual pelo celular. A esposa do barbeiro supervisionará as mensagens; ele também poderá acompanhar, com menor frequência.
- Somente o barbeiro tem acesso ao número para receber códigos de confirmação atualmente. Nenhuma senha ou código foi solicitado ou armazenado.
- Segundo o usuário, ainda não existe conta empresarial na Meta; ele pretende criar a estrutura a partir de sua própria conta. Titularidade do portfólio da barbearia e acessos administrativos devem ser definidos antes da integração.
- Equipe: apenas um barbeiro. Não permitir atendimentos sobrepostos; ele atende uma pessoa por vez. Não há escolha de profissional nesta etapa.
- Lembrete ao cliente confirmado para todos os atendimentos, 15 minutos antes, referente ao serviço e horário agendados. A redação exata ainda será definida.
- Redmi ficará na barbearia com internet e caixa Bluetooth.

### Informações ainda em coleta

Campos deixados em branco pelo usuário permanecem pendentes; não assumir regras padrão sem confirmação.

| Assunto | Informação pendente |
|---|---|
| Expediente | Dias de trabalho, abertura/fechamento, almoço, folgas e exceções |
| Antecedência de reserva | Quanto tempo antes o cliente pode marcar |
| Serviços | Nomes, preços, duração e combinações como corte + barba |
| Cancelamento | Prazo mínimo e liberação imediata ou não do horário para outra pessoa |
| Mensagem de lembrete | Texto exato a ser enviado ao cliente |
| Atendimento humano | Como a esposa/barbeiro assume uma conversa, pausa a automação e a reativa |
| Alterações manuais | Como registrar na agenda as marcações feitas pessoalmente ou em conversa manual |

### Integração do número existente

- A documentação da Meta descreve coexistência entre WhatsApp Business app e Cloud API no mesmo número, com sincronização de mensagens individuais. O fluxo documentado tem requisitos próprios, incluindo integração por Solution Partner ou Tech Provider e Embedded Signup. Validar disponibilidade e caminho de integração para esta conta; ainda não há conexão criada.
- Atendimento manual e automático exigem coordenação por conversa para evitar respostas simultâneas e mudanças conflitantes na agenda. Essa regra ainda precisa ser desenhada, sem retirar a autonomia de agendamento solicitada pelo cliente.
- Recomendação de organização a confirmar: manter ativos e acesso administrativo da barbearia sob controle do cliente, concedendo acesso técnico ao desenvolvedor; o uso da conta pessoal do desenvolvedor para iniciar a configuração não deve ser confundido com definição de titularidade.
- Fonte oficial consultada em 07/12/2026: [Meta — Onboard WhatsApp Business app users](https://developers.facebook.com/documentation/business-messaging/whatsapp/embedded-signup/onboarding-business-app-users).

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
