# Sávio Barbearia

O app em `android/` usa Kotlin e Jetpack Compose. O backend em `backend/` usa Python e FastAPI. Consulte [o guia do backend](backend/README.md) para execução local e testes com FCM.

## Implementação do design Android

- Comece pelo [índice de design](docs/design/README.md). Ao implementar uma tela ou variante, consulte o frame correspondente pelo conector do Figma e traduza layout, estados e interações para Compose.
- Use [TOKENS.md](docs/design/TOKENS.md) para cores, tipografia, espaçamentos e formas. Centralize os valores no tema ou nos tokens do aplicativo e reutilize-os nas telas.
- Use [COMPONENTES.md](docs/design/COMPONENTES.md) para identificar componentes, variantes e estados. Reaproveite componentes Compose e passe conteúdo, estado e ações por parâmetros.
- Use [MOTION.md](docs/design/MOTION.md) para durações, curvas, transições e movimento reduzido. Ao implementar as animações, centralize os valores em `MotionTokens.kt` e siga os valores especificados para Compose quando a prévia do Figma usar uma aproximação.
- Confira mudanças no componente compartilhado e nas telas que o usam. Registre alterações aprovadas nos documentos de design correspondentes.
