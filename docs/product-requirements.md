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

## Expediente e antecedência de reserva

- Segunda a sexta: 07:00 às 19:30.
- Sábado: 08:00 às 19:00. Atendimento de segunda a sábado.
- Intervalo de almoço informado: 12:00 às 13:00. Confirmar se também vale aos sábados.
- Cliente pode agendar até 10 minutos antes do início.
- Feriados, exceções, bloqueios manuais, intervalo entre serviços e limite de dias no futuro ainda precisam de definição.

## Serviços e duração

Preços ainda não informados. Combinações abaixo têm duração própria e não devem ser calculadas pela soma dos serviços individuais.

| Serviço | Duração |
|---|---|
| Corte | 30 min |
| Barba | 30 min |
| Corte + barba | 50 min |
| Sobrancelha na pinça, linha ou navalha | 20 min |
| Pé do cabelo | 10 min |
| Corte + barba + sobrancelha | 60 min |
| Corte + selagem | 90 min |
| Selagem | 50 min |
| Depilação do nariz com cera | 20 min |
| Pigmentação de cabelo ou barba | 30 min |
| Pigmentação de cabelo + barba | 40 min |

Confirmar como tratar combinações não listadas, se todas as técnicas de sobrancelha têm o mesmo preço e se existem intervalos de preparação/limpeza.

## Confirmação pelo lembrete

- Usuário solicitou oferecer **Confirmar atendimento** e **Remarcar** no lembrete de corte/barba.
- Confirmar se essas opções também se aplicam aos demais serviços.
- Definir o efeito da ausência de resposta. Não foi autorizado cancelar automaticamente um atendimento por falta de confirmação.
- Para reservas feitas com pelo menos 10 e menos de 15 minutos de antecedência, enviar confirmação ao cliente e aviso ao barbeiro imediatamente, sem lembrete retroativo ou duplicado. Regra aprovada em 07/12/2026. Na fronteira de exatamente 15 minutos, o disparo imediato deve ser unificado para evitar duplicação com o lembrete previsto.

## Atrasos e encaixes — decisão revisada em 07/12/2026

- Não mostrar nem comunicar ao cliente um tempo de tolerância de atraso.
- Quando o cliente chegar atrasado, o barbeiro decide manualmente, conforme a situação real, se ainda consegue atender ou encaixar em outro horário.
- Não cancelar, prometer atendimento, autorizar encaixe ou deslocar os demais agendamentos automaticamente por causa do atraso.
- A revisão substitui a proposta anterior de base de 5 minutos, teto de 20 minutos e cálculo de tolerância conforme a folga. Não implementar esse cálculo nem gatilhos automáticos baseados nesses limites nesta etapa.
- A disponibilidade oferecida para novas reservas continua respeitando duração dos serviços, almoço, fechamento e ausência de sobreposição. Exceções operacionais por atraso ficam com o barbeiro.
- Barbeiro ou esposa podem registrar mudanças de horário manualmente pelo app, conforme controle de agenda aprovado abaixo. Registro de chegada/conclusão do atendimento ainda não foi definido.

## Controle manual da agenda pelo app — aprovado em 07/12/2026

- Barbeiro e esposa poderão criar, remarcar e cancelar atendimentos diretamente pelo app.
- Marcações presenciais, feitas em conversa manual ou decorrentes de encaixes devem ser registradas nessa mesma agenda.
- As alterações devem refletir na disponibilidade oferecida pelo WhatsApp. App e automação devem usar a mesma agenda, evitando oferecer intervalos já ocupados.
- A aprovação define o requisito; não implementa essas operações nesta etapa. Acesso da esposa ao app, permissões para exceções e tratamento quando o aparelho estiver sem internet ainda precisam de definição.

## Operação e atendimento — respostas do cliente em 07/12/2026

- Usar o número atual da barbearia, já utilizado no WhatsApp Business.
- Cliente pode marcar, cancelar e reagendar pelo WhatsApp sem aprovação do barbeiro, dentro das regras de disponibilidade. A operação terá ações manuais do barbeiro, especialmente atrasos, encaixes e exceções; não pressupor operação inteiramente automática.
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
| Expediente | Almoço aos sábados, feriados, exceções, bloqueios e intervalo de preparação |
| Antecedência de reserva | Limite de dias no futuro e passo de horários oferecidos |
| Serviços | Preços, combinações adicionais e regras de duração/preparação |
| Cancelamento | Prazo mínimo e liberação imediata ou não do horário para outra pessoa |
| Mensagem de lembrete | Texto exato a ser enviado ao cliente |
| Atendimento humano | Como a esposa/barbeiro assume uma conversa, pausa a automação e a reativa |
| Alterações manuais | Acesso da esposa ao app, permissões para exceções e operação sem internet; criação, remarcação e cancelamento pelo app já aprovados |
| Confirmação | Serviços cobertos e ausência de resposta; confirmação ao cliente e aviso ao barbeiro imediatos para reserva com 10 a menos de 15 min, sem duplicação, já aprovados |
| Atraso e encaixe | Registro de chegada/conclusão e permissões para exceções; mudanças de horário pelo app aprovadas, sem exibir tolerância ou calcular autorização automática por atraso |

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

## Atendimento de ligações por IA — implementação futura

- Usuário solicitou registrar para o futuro a possibilidade de atender ligações e conversar com IA.
- Canal de chamada, escopo e integração ainda não definidos. Fora da primeira implementação de agenda e WhatsApp.

## Estado atual

- Android 15 e o clipe de teste foram confirmados no Redmi.
- Lembretes de agenda em 15 minutos, envio ao cliente pelo WhatsApp e reagendamento com disponibilidade são requisitos para as próximas etapas, ainda não validados.
- Testes locais e remotos realizados no Redmi estão registrados no [guia de testes](testing/redmi-a5-notebook.md). Sessão prolongada de bateria não executada por decisão do usuário.
- Usuário aprovou o aumento de volume e a pausa maior do clipe em 07/12/2026; controle de volume na interface continua como implementação futura.
