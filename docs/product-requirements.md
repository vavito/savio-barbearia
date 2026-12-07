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

- Ao cliente manifestar que deseja cancelar, oferecer também a opção de remarcar.
- Se optar por remarcar, manter a reserva original enquanto consulta alternativas. Somente liberar o horário original quando o novo horário for confirmado e reservado com sucesso.
- Se o cliente confirmar que deseja cancelar mesmo, registrar o cancelamento e liberar o horário original; ainda oferecer uma nova marcação, sem manter a reserva cancelada.
- Os horários apresentados devem vir da disponibilidade real da agenda. Consultar opções ou abandonar a conversa de remarcação não cancela a reserva original.
- Regras aprovadas pelo usuário; o fluxo ainda precisa ser implementado.
- Permitir cancelamento e remarcação automáticos até o início previsto do atendimento. Depois desse horário, encaminhar para a esposa ou o barbeiro decidir, pois ele pode estar aguardando o cliente. Não cancelar nem alterar automaticamente a reserva nessa situação. Regra aprovada pelo usuário.

## Expediente e antecedência de reserva

- Segunda a sexta: 07:00 às 19:30.
- Sábado: 08:00 às 19:00. Atendimento de segunda a sábado.
- Intervalo de almoço: 12:00 às 13:00 de segunda a sábado, confirmado pelo usuário. Permitir ajuste manual desse bloqueio conforme a operação.
- Cliente pode agendar até 10 minutos antes do início.
- Durações dos serviços já incluem limpeza e preparação, conforme confirmação do usuário. Permitir atendimentos seguidos, sem intervalo adicional automático.
- Permitir agendamentos pelo WhatsApp com até 30 dias de antecedência, conforme aprovação do usuário.
- Oferecer horários de início em intervalos de 10 minutos (por exemplo, 14:00, 14:10, 14:20), exibindo somente os que comportam o serviço inteiro sem sobreposição, fora do almoço e dentro do expediente. Regra aprovada pelo usuário.
- Feriados seguem o expediente habitual do dia da semana, salvo bloqueio manual pelo barbeiro ou esposa no app. Não fechar automaticamente em feriados. Regra aprovada pelo usuário.
- Exceções e detalhes dos bloqueios manuais ainda precisam de definição.
- Se um bloqueio manual atingir atendimentos já agendados, mostrar os atendimentos afetados e impedir a conclusão do bloqueio até que barbeiro/esposa os remarquem ou cancelem. Não cancelar reservas automaticamente para criar o bloqueio. Regra aprovada pelo usuário.

## Serviços e duração

Combinações abaixo têm duração própria. Duração e preço seguem regras independentes.

| Serviço | Duração | Preço informado |
|---|---|---|
| Corte | 30 min | R$ 55 |
| Barba | 30 min | R$ 55 |
| Corte + barba | 50 min | R$ 100 |
| Sobrancelha na pinça, linha ou navalha | 20 min | R$ 20 |
| Pé do cabelo | 10 min | R$ 10 |
| Corte + barba + sobrancelha | 60 min | R$ 120: combo corte + barba (R$ 100) + sobrancelha (R$ 20) |
| Corte + selagem | 90 min | A partir de R$ 100 + corte (R$ 55): mínimo R$ 155 |
| Selagem | 50 min | A partir de R$ 100 |
| Depilação do nariz com cera | 20 min | R$ 20 |
| Pigmentação de cabelo ou barba | 30 min | A partir de R$ 25 |
| Pigmentação de cabelo + barba | 40 min | A partir de R$ 50 |

Cliente pode combinar todos os tipos de serviços em um atendimento, conforme esclarecimento do usuário. Para a duração, usar o tempo dos combos cadastrados e somar os serviços extras, sem contar um serviço duas vezes. Exemplo aprovado: corte + barba + depilação do nariz = 50 + 20 = 70 minutos.

Quando houver mais de uma composição possível, escolher a de menor duração total cobrindo todos os serviços selecionados uma única vez. Exemplo aprovado: corte + barba + selagem = combo corte/barba (50) + selagem (50) = 100 minutos, em vez de corte/selagem (90) + barba (30) = 120. Regra exclusiva para duração; não pressupõe a mesma política para preços.

Regra de preço revisada pelo usuário: aproveitar somente combos já cadastrados e somar os preços normais dos serviços extras. Não criar descontos ou novos preços de combo automaticamente. Exemplo confirmado: corte + barba + sobrancelha mantém duração de 60 min e custa R$ 100 + R$ 20 = R$ 120, substituindo a interpretação anterior de R$ 130. Quando não houver combo aplicável, somar os valores individuais. A regra de menor duração não autoriza por si só escolher o menor preço entre composições diferentes.

Valores “a partir de” são mínimos, não preços finais garantidos. Quando fizerem parte de combinações sem preço próprio, a soma também é um valor mínimo. Permitir o agendamento informando o mínimo e deixando explícito que o preço final será confirmado pelo barbeiro após avaliação, conforme aprovação do usuário. Limpeza e preparação já estão incluídas nos tempos informados.

## Pacote mensal / assinatura

- Valor informado: R$ 215, incluindo corte e barba, com possibilidade de comparecer todos os dias do mês.
- Incluir na primeira versão com cadastro da assinatura e confirmação de pagamento feitos manualmente pelo barbeiro ou esposa, sem cobrança automática. Proposta aprovada pelo usuário.
- Validade de 30 dias a partir da ativação, conforme aprovação do usuário; não encerrar automaticamente no fim do mês calendário.
- Permitir ao assinante um atendimento por dia, escolhendo corte, barba ou ambos, conforme disponibilidade da agenda. Regra aprovada pelo usuário. Corte ou barba ocupam 30 minutos; ambos ocupam 50 minutos, conforme catálogo.
- Corte e barba ficam cobertos pela assinatura; serviços extras (como sobrancelha e selagem) são cobrados separadamente pelo preço normal. Valores “a partir de” permanecem mínimos sujeitos à avaliação do barbeiro. Regra aprovada pelo usuário.
- Vincular assinatura à pessoa e ao número de WhatsApp cadastrado, sem transferência do benefício para outra pessoa. Troca de número feita manualmente pelo barbeiro ou esposa. Regra aprovada pelo usuário.
- Se o assinante cancelar antes do início do atendimento, liberar o limite diário para nova reserva naquele dia, conforme disponibilidade. Regra aprovada pelo usuário; não garante outro horário disponível.
- Se o assinante faltar ou solicitar cancelamento após o horário, barbeiro/esposa decide manualmente se libera outro atendimento pela assinatura naquele dia. Não liberar automaticamente o limite diário nessa situação. Regra confirmada pelo usuário.
- O benefício deve estar válido na data do atendimento, mesmo que a reserva tenha sido feita durante a vigência. Fora da validade, cobrar o preço normal ou renovar com pagamento confirmado; a reserva antecipada não estende o benefício. Regra confirmada pelo usuário.
- Ainda definir procedimento de renovação e apresentação da mudança de condição/preço ao cliente quando a data escolhida estiver fora da vigência.

## Confirmação pelo lembrete

- Oferecer **Confirmar atendimento** e **Remarcar** no lembrete de todos os serviços, conforme confirmação do usuário.
- Se o cliente não responder ao lembrete, manter o agendamento normalmente, sem cancelamento automático. Regra aprovada pelo usuário.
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
- A esposa poderá instalar o app no próprio celular e ter acesso próprio à mesma agenda da barbearia. Alterações devem ser compartilhadas entre os aparelhos e o atendimento pelo WhatsApp.
- Disponibilizar configuração manual por aparelho para ativar/desativar os avisos de voz. Não restringir automaticamente os anúncios ao Redmi nem vincular a reprodução ao papel de barbeiro/esposa; os usuários escolhem em cada instalação.
- Marcações presenciais, feitas em conversa manual ou decorrentes de encaixes devem ser registradas nessa mesma agenda.
- As alterações devem refletir na disponibilidade oferecida pelo WhatsApp. App e automação devem usar a mesma agenda, evitando oferecer intervalos já ocupados.
- Quando barbeiro/esposa criarem, remarcarem ou cancelarem um atendimento pelo app, enviar automaticamente ao cliente uma mensagem no WhatsApp com a operação e os dados atualizados. Regra aprovada pelo usuário.
- Sem internet, permitir consultar a agenda já carregada, sinalizando que os dados podem estar desatualizados. Exigir conexão para criar, remarcar ou cancelar; não confirmar alterações offline que possam conflitar com reservas do WhatsApp ou do outro aparelho. Regra aprovada pelo usuário.
- A aprovação define o requisito; não implementa essas operações nesta etapa. Forma de autenticação e permissões para exceções ainda precisam de definição.

## Operação e atendimento — respostas do cliente em 07/12/2026

- Usar o número atual da barbearia, já utilizado no WhatsApp Business.
- Cliente pode marcar, cancelar e reagendar pelo WhatsApp sem aprovação do barbeiro, dentro das regras de disponibilidade. A operação terá ações manuais do barbeiro, especialmente atrasos, encaixes e exceções; não pressupor operação inteiramente automática.
- Barbeiro e esposa são responsáveis por supervisionar as mensagens. Atualmente o WhatsApp está disponível somente no Redmi; um deles pega o aparelho para atender manualmente por vez. O acesso próprio da esposa à agenda pelo app não implica que ela já tenha acesso ao WhatsApp em outro aparelho.
- Disponibilizar **Assumir atendimento**, que pausa as respostas automáticas somente na conversa escolhida, e **Retomar automação**, que as reativa por ação explícita da esposa/barbeiro. As demais conversas continuam automáticas. Regra aprovada pelo usuário; localização desses controles ainda precisa ser definida.
- Durante o atendimento manual de uma conversa, manter os lembretes de agendamento ao cliente e ao barbeiro. A pausa afeta as respostas automáticas, não esses lembretes. Regra aprovada pelo usuário.
- Somente o barbeiro tem acesso ao número para receber códigos de confirmação atualmente. Nenhuma senha ou código foi solicitado ou armazenado.
- Segundo o usuário, ainda não existe conta empresarial na Meta; ele pretende criar a estrutura a partir de sua própria conta. Titularidade do portfólio da barbearia e acessos administrativos devem ser definidos antes da integração.
- Equipe: apenas um barbeiro. Não permitir atendimentos sobrepostos; ele atende uma pessoa por vez. Não há escolha de profissional nesta etapa.
- Lembrete ao cliente confirmado para todos os atendimentos, 15 minutos antes, referente ao serviço e horário agendados. A redação exata ainda será definida.
- Redmi ficará na barbearia com internet e caixa Bluetooth.

### Informações ainda em coleta

Campos deixados em branco pelo usuário permanecem pendentes; não assumir regras padrão sem confirmação.

| Assunto | Informação pendente |
|---|---|
| Expediente | Outras exceções; bloqueio com reservas exige remarcação/cancelamento prévios, feriados seguem expediente habitual salvo bloqueio manual, almoço de segunda a sábado e ausência de intervalo adicional de preparação já confirmados |
| Antecedência de reserva | Regras definidas: mínimo de 10 min, até 30 dias no futuro e horários ofertados a cada 10 min, conforme disponibilidade para o serviço inteiro |
| Serviços | Preços por combos existentes + extras, sem descontos inventados; preços “a partir de” com mínimo informado e valor final confirmado pelo barbeiro após avaliação. Definir composição do preço quando mais de um combo for aplicável |
| Assinatura | Procedimento de renovação e comunicação de preço fora da vigência; benefício válido na data do atendimento, faltas/cancelamentos após o horário com decisão humana e cancelamento anterior liberando limite diário já aprovados |
| Cancelamento | Regras definidas: automático até o início, decisão humana depois; liberação após cancelamento confirmado e preservação da reserva durante consulta de remarcação |
| Mensagem de lembrete | Texto exato a ser enviado ao cliente |
| Atendimento humano | Localização dos controles; Assumir atendimento e Retomar automação por conversa e manutenção dos lembretes durante a pausa já aprovados |
| Alterações manuais | Autenticação e permissões para exceções; agenda compartilhada, voz configurável por aparelho e consulta offline sem alterações já aprovados |
| Confirmação | Regras definidas: Confirmar atendimento e Remarcar para todos os serviços, ausência de resposta mantém reserva e avisos imediatos para reserva com 10 a menos de 15 min sem duplicação |
| Atraso e encaixe | Registro de chegada/conclusão e permissões para exceções; mudanças de horário pelo app aprovadas, sem exibir tolerância ou calcular autorização automática por atraso |

### Integração do número existente

- A documentação da Meta descreve coexistência entre WhatsApp Business app e Cloud API no mesmo número, com sincronização de mensagens individuais. O fluxo documentado tem requisitos próprios, incluindo integração por Solution Partner ou Tech Provider e Embedded Signup. Validar disponibilidade e caminho de integração para esta conta; ainda não há conexão criada.
- Atendimento manual e automático exigem coordenação por conversa. Os controles Assumir atendimento e Retomar automação já foram aprovados; localização e integração com o uso manual do WhatsApp no Redmi ainda precisam ser desenhadas, preservando a autonomia de agendamento solicitada pelo cliente.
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

## Outros pedidos futuros do cliente

Pedidos registrados para planejamento posterior; não implementar nesta etapa. Escopo, prioridade e critérios de aceite ainda serão definidos.

| Pedido | Objetivo e pontos a definir |
|---|---|
| Módulo financeiro no app | Controlar o financeiro da barbearia. Definir operações e relatórios necessários; ainda não foram especificados caixa, despesas, recebimentos ou integrações de pagamento. |
| Instagram → WhatsApp | Direcionar quem procura atendimento pelo Instagram para o WhatsApp, centralizando o agendamento. Definir se será link no perfil, orientação manual, resposta automática ou combinação desses meios. |
| Relatório de clientes no app | Disponibilizar relatórios sobre os clientes. Definir indicadores, filtros, períodos e dados necessários antes da implementação. |
| QR code para avaliação no Maps | Criar QR code que abra o link de avaliação do perfil correto da barbearia no Google Maps. Confirmar o perfil e seu link antes de gerar o material. |
| Presença da barbearia no Google Maps | Cadastrar ou revisar o perfil da barbearia, melhorar sua apresentação e descoberta e obter o link para compartilhar pelo WhatsApp. Verificar existência do perfil, acesso do responsável e dados comerciais. Posicionamento na busca é objetivo de melhoria, não critério de ranking garantido. |

O link do local/perfil para compartilhar no WhatsApp e o link específico de avaliação para o QR code têm finalidades distintas e devem ser identificados separadamente.

## Estado atual

- Android 15 e o clipe de teste foram confirmados no Redmi.
- Lembretes de agenda em 15 minutos, envio ao cliente pelo WhatsApp e reagendamento com disponibilidade são requisitos para as próximas etapas, ainda não validados.
- Testes locais e remotos realizados no Redmi estão registrados no [guia de testes](testing/redmi-a5-notebook.md). Sessão prolongada de bateria não executada por decisão do usuário.
- Usuário aprovou o aumento de volume e a pausa maior do clipe em 07/12/2026; controle de volume na interface continua como implementação futura.
