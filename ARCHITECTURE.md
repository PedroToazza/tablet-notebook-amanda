# Arquitetura atual

Um módulo Android nativo `app`, Kotlin e Views. As versões e as decisões ficam em [PROJECT_CONTEXT.md](PROJECT_CONTEXT.md).

- `MainActivity` monta a barra com `FlowLayout`, o menu e a exportação CSV.
- `PadView` recebe os eventos e o histórico, trata o Apoio e chama `PalmRejectionEngine` por ponteiro. O motor, em Kotlin puro, avalia pixels de tela e devolve o motivo final. A página usa coordenadas próprias de largura 1200.
- A página mantém traços vetoriais, desenho em andamento, cache em bitmap e pilhas de desfazer/refazer. A persistência usa `AtomicFile` em `filesDir/pagina.txt`. O formato ainda não tem versão. A migração para cadernos deve preservar a página existente.
- **Testar escrita** abre outra `PadView` em diálogo com `WritingTest`. Ela usa o mesmo motor e observa os eventos antes do Apoio. `WritingTestCounters` acompanha os contatos por ID e início na faixa. O teste não carrega, salva ou apaga a página nem escreve preferências. Não usa o modo Diagnóstico.

Fluxo e limites da classificação em [PALM_REJECTION.md](PALM_REJECTION.md). Roteiro em [TESTING.md](TESTING.md).
