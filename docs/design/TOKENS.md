# Tokens visuais

Valores observados nas quatro telas da direção Agenda de trabalho. Os nomes nesta página descrevem os papéis no app. A consulta de variáveis do Figma não retornou definições para o frame Hoje, então os valores abaixo vêm das propriedades resolvidas dos frames. Veja as fontes no [índice](README.md).

## Cores

| Papel | Valor | Uso observado |
|---|---|---|
| Fundo | `#F4F6F8` | Fundo das telas |
| Superfície | `#FFFFFF` | Cartões e fundos sobre o azul |
| Texto principal | `#172B3A` | Títulos, horários e nomes |
| Texto secundário | `#536574` | Metadados, descrições e abas inativas |
| Primária | `#185AC0` | Próximo atendimento, links e aba ativa |
| Sobre a primária | `#FFFFFF` | Texto no cartão azul |
| Seleção | `#E6EEFC` | Indicador da aba selecionada |
| Divisória | `#D8E0E7` | Separação entre linhas |
| Cancelamento | `#9C3D30` | Texto do aviso de cancelamento |
| Fundo de cancelamento | `#FFF0EB` | Cartão de mudança recente em Hoje |

## Tipografia

Família **Inter**. Pesos observados: Regular (400), Semi Bold (600) e Bold (700). Use `sp` no Compose. Os multiplicadores de altura de linha observados são 1,35 para a maioria dos textos e 1,25 para o nome e o horário do cartão principal de Hoje.

| Elemento | Tamanho de referência | Peso |
|---|---|---|
| Título de tela | 28 sp | 700 |
| Nome no cartão do próximo atendimento | 32 sp | 700 |
| Horário no cartão do próximo atendimento | 64 sp | 700 |
| Nome no detalhe | 34 sp | 700 |
| Horário no detalhe | 44 sp | 700 |
| Título de seção em Hoje | 16 sp | 600 |
| Nome em uma linha de atendimento em Hoje | 14 sp | 600 |
| Rótulo da navegação | 13 sp | 600 |
| Metadados de uma linha de atendimento em Hoje | 12 sp | 400 |

## Espaçamentos e formas

| Uso observado | Medida de referência |
|---|---|
| Margem lateral do conteúdo | 20 dp |
| Espaço entre blocos principais | 12 dp |
| Espaço de cabeçalho entre marca e título | 4 dp |
| Preenchimento do cartão principal em Hoje | 22 dp |
| Preenchimento de cartão de informações no Detalhe | 16 dp |
| Preenchimento de cartão de mudança recente em Hoje | 12 dp |
| Preenchimento da navegação e espaço entre abas | 8 dp e 4 dp |
| Altura da navegação e da aba no mockup | 64 dp e 48 dp |
| Raio de cartão principal e aba | 12 dp |
| Raio do cartão de mudança recente | 10 dp |
| Raio do indicador de antecedência | 100 dp, formato de cápsula |
| Espessura da divisória | 1 dp |

O frame de 360 × 800 é referência visual. No Compose, use as margens e espaçamentos como medidas iniciais e deixe o conteúdo se adaptar à largura, à escala de fonte e às barras do Android. As medidas específicas de variantes ficam na documentação de componentes.

## Referências para a base Compose

| Escopo | Valores | Origem |
|---|---|---|
| Tema compartilhado | Fundo, superfície, textos, primária, seleção e divisória | Frames Hoje, Agenda, Detalhe e Avisos no [índice](README.md) |
| Tema compartilhado | Inter 400, 600 e 700, título de tela e medidas comuns de 4, 12 e 20 dp | Cabeçalhos e áreas principais dos frames no [índice](README.md) |
| Componente | Cores do aviso de cancelamento, preenchimentos dos cartões, tipografia de nome e horário, raios e medidas da navegação e da cápsula | Frame Hoje, frame Detalhe e variantes em [COMPONENTES.md](COMPONENTES.md) |

Na revisão inicial, o protótipo usava uma paleta marrom e o único recurso de fonte era Poppins Semi Bold. A base nova usa Inter variável para os pesos 400, 600 e 700 do tema. O recurso Poppins ainda atende ao monograma da tela de teste.
