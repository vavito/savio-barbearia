# Motion — especificação

Fonte: [Motion — especificação no Figma](https://www.figma.com/design/yaoHgIwXLyYd35u8mVb8Lg/Savio-Barbearia---App?node-id=61-4866). Consulte também [componentes](COMPONENTES.md) e [tokens visuais](TOKENS.md).

**Sávio · Agenda de barbearia · Android / Kotlin / Jetpack Compose**

Referência consolidada de M1–M5, T1–T4, C1–C2, L1, B1–B2, S1, P1 e V1. Os valores das tabelas são a especificação para o Compose; as diferenças da prévia estão na seção 6. Atualização: navegação inferior somente com ícones nas quatro telas e descarte do aviso da home com reacomodação de A seguir. Os demais conteúdos foram preservados. Estados são variantes de componentes, não cópias de telas.

## 1. Valores padrão e variáveis do Figma

Coleção: **Motion — tokens**. Durações e atrasos são variáveis nativas **TIMING**, armazenadas em segundos. Curvas são variáveis nativas **EASING**, com valores estruturados, não textos.

| **Token** | **Tipo** | **Valor no Figma** | **Uso / valor legível** |
|---|---|---|---|
| duration/instantanea | TIMING | 0.1 s | 100 ms |
| duration/curta | TIMING | 0.2 s | 200 ms |
| duration/media | TIMING | 0.3 s | 300 ms |
| duration/voltar-excecao | TIMING | 0.25 s | 250 ms — somente T3, exceção aprovada |
| delay/stagger | TIMING | 0.04 s | 40 ms entre itens, máximo 6 |
| easing/padrao | EASING | cubic-bezier(0.2, 0, 0, 1) | Padrão |
| easing/entrada | EASING | cubic-bezier(0.05, 0.7, 0.1, 1) | Entrada |
| easing/saida | EASING | cubic-bezier(0.3, 0, 0.8, 0.15) | Saída |
| spring/damping-ratio | FLOAT | 0.75 | Razão de amortecimento ζ |
| spring/stiffness | FLOAT | 400 | Rigidez |
| spring/mass | FLOAT | 1 | Massa |
| spring/damping | FLOAT | 30 | Amortecimento físico |
| spring/initial-velocity | FLOAT | 0 | Velocidade inicial |

**Mola suave:** massa 1, rigidez 400 e amortecimento 30 produzem ζ = 30 / (2 × √400) = 0,75. Na prévia, a mola usa uma janela nominal de 300 ms; no Compose, a resposta física não tem duração fixa. A referência Motion converte os parâmetros para bounce 0,25.

**Toque:** botões e setas 96%; cards e itens de lista 98%. **Stagger:** item i inicia em i × 40 ms, i = 0…5: 0, 40, 80, 120, 160 e 200 ms. Os atrasos são composição da sequência, não novas durações de animação.

**Vinculação aplicada:** duração curta e curva padrão nos estilos base de L1/B1; o atraso de 40 ms foi vinculado onde corresponde ao segundo item. Os atrasos acumulados de 80/120 ms permanecem valores derivados. As outras variantes, posições de keyframes e transições nativas mantêm seus valores resolvidos. Esta tabela é documentação estática: seus textos não se atualizam automaticamente quando um token muda.

## 2. Microinterações — M1 a M5

| **ID** | **Elemento** | **Gatilho** | **Propriedades** | **Duração** | **Curva** | **Atraso** | **Movimento reduzido** |
|---|---|---|---|---|---|---|---|
| M1a | Ouvir teste, Reagendar, Cancelar e setas | Pressionar | Escala 100% → 96% | 100 ms | Padrão | 0 ms | Fade entre estados; sem escala |
| M1b | Card Próximo, itens A seguir e cards da Agenda | Pressionar | Escala 100% → 98% | 100 ms | Padrão | 0 ms | Fade entre estados; sem escala |
| M1c | Mesmos controles | Soltar ou sair do alvo | Escala → 100% | Mola; 300 ms nominais na prévia | Mola suave | 0 ms | Fade de retorno em 300 ms, padrão |
| M2 | Botões habilitados / desabilitados | Alterar disponibilidade | Conteúdo 100% ↔ 38%; fundo usa cinza de borda existente | 200 ms | Padrão | 0 ms | Mesmo cross-fade; nenhum deslocamento |
| M3 | Novas marcações, Cancelamentos e Lembretes | Alternar switch | Círculo muda de posição; trilho faz cross-fade | 200 ms | Padrão | 0 ms | Fade entre as duas posições fixas, sem deslizamento |
| M4a | Opção de antecedência de 5 minutos | Selecionar / desmarcar | Borda 1 ↔ 2 px e cor | 200 ms | Padrão | 0 ms | Cross-fade dos estados; sem movimento |
| M4b | Selecionado ✓ | Selecionar / desmarcar | Opacidade e escala 80% ↔ 100% | 200 ms | Padrão | 0 ms | Somente fade |
| M5a | Indicador azul da aba ativa | Trocar Hoje / Agenda / Avisos | Posição horizontal do fundo ativo | 300 ms nominais | Mola suave | 0 ms | Fade entre posições fixas em 300 ms, padrão |
| M5b | Ícone da aba ativa | Trocar aba | Cor do ícone: padrão ↔ azul | 100 ms | Padrão | 0 ms | Mesmo fade de cor em 100 ms, sem movimento |

M2: desabilitado não responde ao toque. D/E são apenas amostras de desabilitar/habilitar na prévia. M5 é a intenção Compose; a navegação entre telas da prévia foi substituída pela aproximação de T1. Não combinar dois efeitos concorrentes sobre a mesma propriedade.

## 3. Navegação entre as quatro telas — T1 a T4

| **ID** | **Elemento** | **Gatilho** | **Propriedades** | **Duração** | **Curva** | **Atraso** | **Movimento reduzido** |
|---|---|---|---|---|---|---|---|
| T1a | Tela da aba atual | Toque em outra aba | Opacidade 100% → 0% | 100 ms | Saída | 0 ms | Mesmo fade, sem deslocamento |
| T1b | Tela da nova aba | Após saída da atual | Opacidade 0% → 100%; Y 8 → 0 px | 200 ms | Entrada | Após os 100 ms de saída | Somente fade de 200 ms, entrada |
| T2 | Hoje → Detalhe | Card Próximo ou Ver detalhes | Detalhe X +100% → 0; Hoje X 0 → −20% com fade; Pedro e 14:30 compartilhados | 300 ms | Entrada | 0 ms | Fade de 300 ms; sem deslocamento ou trajetória compartilhada |
| T3 | Detalhe → aba de origem | Seta de voltar | Detalhe X 0 → +100%; origem X −20% → 0 com fade; inverso dos compartilhados | 250 ms — exceção | Saída | 0 ms | Fade de 250 ms; sem deslocamento |
| T4 | Agenda → Detalhe | Toque em atendimento | Mesmo T2; nome e horário do item como elementos compartilhados | 300 ms | Entrada | 0 ms | Fade de 300 ms; sem deslocamento ou trajetória compartilhada |

Percentuais de deslocamento referem-se à largura da tela. T3 retorna a Hoje ou Agenda conforme a origem, preservando os dados do atendimento selecionado.

## 4. Calendário, listas, banner e dados — C1 a P1

| **ID** | **Elemento** | **Gatilho** | **Propriedades** | **Duração** | **Curva** | **Atraso** | **Movimento reduzido** |
|---|---|---|---|---|---|---|---|
| C1a | Destaque azul do dia | Selecionar novo dia | Posição horizontal até o novo dia | 300 ms | Mola suave | 0 ms | Fade entre posições fixas em 300 ms, padrão |
| C1b | Texto dos dias | Alterar seleção | Cor selecionada ↔ padrão | 100 ms | Padrão | 0 ms | Mesmo fade de cor, sem movimento |
| C1c | Lista anterior | Trocar dia | Opacidade 100% → 0% | 100 ms | Padrão | 0 ms | Mesmo fade |
| C1d | Nova lista | Após saída anterior | Opacidade 0% → 100%; Y 8 → 0 px | 200 ms | Padrão | 100 ms | Somente fade, mesmo tempo e atraso |
| C2a | Dias da semana | Acionar ‹ ou › | Deslocamento de 24 px na direção do clique e fade | 300 ms | Padrão | 0 ms | Somente fade; reposição sem deslocamento animado |
| C2b | Setas da semana | Pressionar / soltar | Toque M1: escala 100% → 96% → 100% | Pressão 100 ms; retorno por mola | Padrão / mola | 0 ms | Fade, sem escala |
| L1 | A seguir e cards da Agenda | Entrada da tela | Opacidade 0% → 100%; Y 12 → 0 px | 200 ms por item | Padrão | i × 40 ms; máximo 6 | Somente fade; mantém duração e stagger |
| B1a | Banner de cancelamento | Receber cancelamento | Opacidade 0% → 100%; Y −12 → 0 px | 200 ms | Padrão | 0 ms | Somente fade |
| B1b | Conteúdo abaixo do banner | Entrada do banner | Refluxo pela altura do banner + espaçamento: 71 px neste layout | 200 ms | Padrão | 0 ms, junto do banner | Conteúdo na posição final, sem empurrão animado |
| B2a | Aviso de mudança recente | Soltar swipe válido para a direita | X atual → fora da borda direita; opacidade → 0%; sem colapsar o espaço ainda | 200 ms | Saída | 0 ms após confirmar gesto | Só fade de saída em 200 ms; X fixo |
| B2b | Título A seguir, Ver agenda e lista abaixo | Após terminar B2a | Recolher altura medida do aviso + um gap; neste layout, Y −71 px (59 + 12); sem escala ou alteração dos dados | 200 ms | Padrão | Após B2a, sem pausa intencional | Cross-fade de 200 ms entre posições fixas; sem interpolar Y |
| B2c | Aviso com gesto insuficiente | Soltar antes do limiar ou arrastar para a esquerda | Retornar X → 0 e opacidade → 100%; manter o espaço e os itens nas posições originais | Mola; 300 ms nominais na prévia de referência M1 | Mola suave | 0 ms | Fade de retorno em 300 ms, padrão; sem deslocamento |
| S1 | Texto e fundo do chip de situação | Alterar Confirmado / Cancelado / Livre | Cross-fade das cores e do texto | 200 ms | Padrão | 0 ms | Mesmo cross-fade; sem movimento |
| P1 | Texto Em 15 min | Número muda | Antigo Y 0 → −8 px com fade; novo Y 8 → 0 px com fade | 200 ms | Padrão | 0 ms | Cross-fade entre números, sem deslocamento |
| P1-reset | Amostra da antecedência | Tecla O na prévia | Retorno da amostra 14 → 15 por fade | 100 ms | Padrão | 0 ms | Mesmo fade; controle de demonstração, não evento do app |

L1 contém 3 itens em A seguir e 4 na Agenda: atrasos atuais 0/40/80 ms e 0/40/80/120 ms. O limite de 6 itens é a regra para implementação. B1 usa 59 px de banner + 12 px de espaçamento; esse deslocamento é derivado do layout, não um novo token de tempo.

### Navegação por ícones — atualização

- Casa = Hoje; calendário = Agenda; engrenagem = Configurações de avisos, mantendo o destino existente Avisos por voz. Não muda as três opções de avisos nem a função Ouvir teste.
- Ícones de 22 × 22 px nos mesmos alvos de 112 × 48 px; posições, fundo ativo, altura da barra e barra de gesto preservados. Sem rótulos visuais. No aplicativo, expor os nomes acessíveis Hoje, Agenda e Configurações de avisos e o estado selecionado para TalkBack.
- M5b passa a animar a cor do ícone, não um rótulo. Manter a aba de origem no detalhe e os vínculos de cor da origem. A seleção não depende apenas do glyph: o fundo azul continua indicando a aba ativa.

### B2 — regras de implementação do descarte

- Reconhecer o gesto apenas na área do aviso e somente para a direita. Durante o arraste, aplicar deslocamento horizontal limitado a valores ≥ 0, sem mover o conteúdo abaixo. Priorizar a rolagem vertical se o gesto for predominantemente vertical.
- Critério proposto para o app: ao soltar, confirmar se o deslocamento à direita atingir 35% da largura medida do aviso (112 dp para largura de320 dp), ou se a velocidade à direita atingir1000 dp/s após reconhecer o gesto horizontal. São critérios de interação, não tokens de motion. Validar a sensibilidade no dispositivo.
- Se confirmado: concluir a saída B2a sem tocar a altura do espaço; só depois executar B2b. Medir a altura real do aviso + um espaçamento no Compose:71 dp é apenas o valor desta amostra. Alturas maiores por fonte ampliada devem recolher o valor medido, sem cortes. O grupo A seguir inclui o título, Ver agenda e todos os itens; sobe como um bloco.
- Se não confirmado, aplicar B2c. Não remover aviso em swipe para a esquerda. Não disparar navegação, cancelamento nem mudança de preferências durante o gesto. Desabilitar novos descartes enquanto a sequência estiver em andamento.
- Remover apenas esse aviso informativo. Rafael permanece cancelado e consultável em A seguir e na Agenda; Próximo confirmado não muda; não desligar a leitura por voz nem os switches. Não reexecutar as entradas B1/L1 dos itens que já estavam visíveis por causa do descarte.
- Estado no app: guardar os IDs dos avisos descartados e mantê-los ao trocar abas, abrir/voltar do detalhe ou recriar a tela; um novo evento com outro ID pode gerar um novo aviso. Não reexibir o mesmo aviso apenas por voltar à home. A persistência entre aberturas deve acompanhar o armazenamento desse estado por ID. A prévia usa estado local de componente e retornos sem reinício; não simula armazenamento persistente nem eventos novos.
- Acessibilidade no app: oferecer ação semântica Limpar aviso para TalkBack e anunciar Aviso removido. Não mover o foco para a lista sem necessidade; se o foco estava no aviso removido, encaminhá-lo para o título A seguir. No modo reduzido, não acompanhar o dedo com translação visual; usar os fades B2a/B2b.
- Prévia: abrir Hoje e arrastar o aviso; a segunda etapa acontece automaticamente. R/N antes do teste alternam Movimento via a variável existente. Reiniciar a prévia restaura a amostra. O On drag nativo demonstra a direção de saída, mas não garante rejeição de gestos à esquerda, limiar de35%, velocidade ou retorno de gesto incompleto; B2c e esses critérios são para implementar e validar no app.

## 5. Prévia de voz — V1

Atualização no aplicativo em 07/12/2026, solicitada pelo usuário após o teste no Redmi: a pausa de áudio entre toque e voz foi ampliada em 1 segundo. `MotionTokens.CedarSpeechPosition` passa de 1850 para 2850 ms para manter o destaque do texto sincronizado com o recurso de áudio. Tempos de fade e posições das notas permanecem iguais. A tabela abaixo documenta a referência visual original; o arquivo Figma não foi alterado nesta revisão de áudio. Aprovação auditiva da nova versão ainda pendente.

| **ID** | **Elemento** | **Gatilho** | **Propriedades** | **Duração** | **Curva** | **Atraso** | **Movimento reduzido** |
|---|---|---|---|---|---|---|---|
| V1a | Ícone de Ouvir teste | Iniciar teste | Cross-fade ▶ → ⏸ | 100 ms | Padrão | 0 ms após soltar | Mesmo cross-fade |
| V1b | Três notas | Após ícone | Cada nota: escala 100% → 115% → 100%, uma de cada vez | 100 ms ida + 100 ms volta | Padrão | Intervalo de 100 ms entre notas | Opacidade 60% ↔ 100%; sem escala; mesmos tempos |
| V1c | Texto da fala | Final das três notas | Opacidade 60% → 100% | 200 ms | Padrão | Pausa de 300 ms após as notas | Mesmo fade |
| V1d | Ícone e estado de reprodução | Encerrar ou interromper a amostra | Retorno por cross-fade ⏸ → ▶ | 100 ms | Padrão | Ao encerrar / interromper | Mesmo cross-fade |

A prévia é visual, sem áudio. As notas começam após o cross-fade do ícone; seus inícios relativos são 0/300/600 ms. Cada nota leva 200 ms para ida e volta; os intervalos são pausas de 100 ms. Após a terceira, pausa de 300 ms e fade da fala de 200 ms. Esses totais são composição dos tempos aprovados.

## 6. Especificação Compose × aproximação no protótipo

| **Família** | **Valor exato para Compose** | **Aproximação / limite da prévia** |
|---|---|---|
| M1 | Pressão 100 ms; retorno pela mola física | Retorno nominal de 300 ms. No C2, o retorno da seta fica acoplado à transição da semana |
| M5 | Indicador 300 ms/mola e cor do ícone 100 ms/padrão, independentes | Prévia entre telas atualmente usa T1: dissolve 200 ms. Não demonstra o deslize independente do indicador |
| T1 | Saída 100 ms/saída; entrada 200 ms/entrada e Y8→0 | Dissolve simultâneo de 200 ms/entrada. Não reproduz tempos/curvas independentes nem Y8 px |
| T2 / T4 | Entrada lateral 300 ms/entrada; anterior −20% com fade; elementos compartilhados | Move in pela direita 300 ms/entrada. Anterior parada; sem fade/paralaxe de −20% e sem compartilhamento de Pedro/14:30 ou nome/horário |
| T3 | Inverso de T2 em 250 ms/saída | Move out para a direita 250 ms/saída. Origem parada, sem seu movimento/fade nem elementos compartilhados |
| C1 clicável | Indicador 300 ms/mola; texto 100 ms; lista sai100 e entra200 independentemente | Indicador, texto e saída da lista compartilham 300 ms/mola; reentrada200 ms/padrão. Lista também se desloca8 px durante a saída |
| C1 na linha do tempo | Mesmos tempos independentes | Referência separada com indicador300, texto100 e lista100+200. Usa uma única lista e também desloca0→8 px enquanto some; no Compose, a saída é somente fade |
| C2 | Dias deslocam24 px com fade em300 ms/padrão | Saída300 ms e reposição por fade100 ms. Demonstra motion, não troca dados de semana |
| L1 / B1 | Entrada da tela / chegada de cancelamento | Sequências na linha do tempo; não são eventos reais de carregamento ou cancelamento no protótipo clicável |
| S1 / P1 | Reagir às mudanças reais dos dados | Teclas de demonstração e variantes; não representam persistência, cancelamento real ou relógio em execução |
| B2 | Durante o gesto, card segue o dedo; confirmação por direção, distância/velocidade; saída200 ms/saída e depois recolhimento200 ms/padrão; retorno por mola se inválido | Instância B2 na home: On drag → Saindo → Limpo. Saída à direita de360 px com fade; depois título e lista sobem71 px. Encadeamento com atraso técnico de1 ms, sem pausa intencional. Não valida limiar/velocidade nem simula o retorno B2c. Reduzido: saída por opacidade e depois dissolve entre posições fixas |

O calendário mantém os agendamentos, datas e textos fornecidos como amostra fixa. Não foi inventada disponibilidade para outros dias ou semanas. Os elementos compartilhados solicitados pertencem à implementação Compose, não foram simulados por duplicação de telas.

## 7. Movimento reduzido e uso

- Regra universal: somente fade. Sem translação, escala, empurrão ou trajetória compartilhada. Trocas de posição acontecem sem interpolação espacial.
- Manter os tempos, curvas de fade e atrasos indicados em cada linha. A mola é substituída por fade com curva padrão; não aplicar mola à opacidade como exigência da implementação.
- R ativa movimento reduzido e N restaura normal na prévia. As variantes novas usam Movimento = Normal / Reduzido. Os componentes anteriores de M1–M5 também têm variantes próprias.
- P demonstra15→14; O reinicia. S1:1=Confirmado,2=Cancelado,3=Livre. D/E são amostras de desabilitar/habilitar botões. Esses atalhos não fazem parte da interface Android.
- No Compose, conectar gatilhos a estados reais; preservar a aba de origem e o atendimento selecionado durante a navegação. Não disparar ações em botões desabilitados.
- Atualização aplicada: navegação por ícones e estados B2 de descarte/reacomodação. Fora dessas alterações, manter layout, cores, textos e regras de negócio existentes.
