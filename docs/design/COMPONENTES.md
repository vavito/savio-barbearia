# Componentes e estados

Inventário da direção Agenda de trabalho. Os IDs são os mesmos do Figma. As medidas abaixo descrevem as variantes de referência no frame de 360 × 800. Para cores, tipografia e espaçamentos comuns, consulte [TOKENS.md](TOKENS.md).

## Controles e listas

| Componente | Onde aparece e o que exibe | Variantes no Figma |
|---|---|---|
| [M1–M2 · Ouvir teste](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-183) | Avisos por voz. Botão principal de 320 × 48. | Padrão, pressionado, desabilitado |
| [M1–M2 · Reagendar](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-215) e [Cancelar](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-247) | Detalhe. Botões de 155 × 48 cada. Ações futuras marcadas no protótipo. | Padrão, pressionado, desabilitado |
| [M1 · Próximo atendimento](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-294) | Hoje. Cartão de 320 × 252 com situação, cliente, horário, serviço, antecedência e acesso ao detalhe. | Padrão, pressionado |
| M1 · A seguir | Hoje. Linhas de 296 × 52 para [confirmado](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-333), [livre](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-366) e [cancelado](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-401). | Padrão, pressionado em cada exemplo |
| M1 · Cartão de agenda | Agenda. Cartões de 320 × 80 para [Pedro](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-440), [Lucas](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-480) e [Rafael](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-556). O [horário livre](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-517) tem 320 × 82. | Padrão, pressionado em cada exemplo |
| [M3 · Switch de avisos](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-591) | Avisos por voz. Controle visual de 42 × 24 reutilizado para os tipos de aviso. | Ligado, desligado |
| [M4 · Antecedência](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-637) | Avisos por voz. Linha de 320 × 47 com a opção de 5 minutos. | Padrão, desmarcado, selecionado |
| M1 · Controles de calendário | Agenda. [Data anterior](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-660) e [próxima data](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-676). | Padrão, pressionado |
| [M5 · Navegação principal](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=31-797) | Barra de 360 × 64 no frame. | Hoje, Agenda, Avisos e Origem, usada no detalhe |

As variantes acima estão catalogadas em Movimento Normal e Movimento Reduzido. Em Compose, use o mesmo componente com parâmetros para estado, conteúdo e ação. Os nomes dos clientes são exemplos e devem vir dos dados da agenda.

## Estados do calendário, atendimento e áudio

| Referência | Estados ou composição |
|---|---|
| [C1–C2 · Agenda](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=53-2860) | Conjunto de estados do calendário. Há uma [referência separada de tempos para a mudança de 18 para 19](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=61-3973). |
| [P1 · Antecedência](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=53-511) | Padrão e atualizado, com o exemplo de “Em 15 min” para “Em 14 min”. |
| [S1 · Situação](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=53-553) | Padrão, confirmado, cancelado e livre. Manter o texto da situação junto do tratamento visual. |
| [V1 · Teste por voz](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=53-454) | Padrão, pressionado, início, fases alta e baixa de cada uma das três notas, fala e desabilitado. A sequência representa a reprodução do toque e da Cedar. |

Durações, curvas e transições estão em [MOTION.md](MOTION.md), extraído da especificação do Figma.
