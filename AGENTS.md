# AGENTS.md — Amanda Notebook

App Android nativo (Kotlin) de estudos, offline, para o tablet Lenovo Tab TB311FU com caneta capacitiva passiva.

## Leia antes de trabalhar
1. `PROJECT_STATUS.md`: estado atual, bugs, **próxima tarefa**.
2. `PROJECT_CONTEXT.md`: requisitos, decisões, medições do tablet.
3. `ROADMAP.md`: ordem e critérios de conclusão.
4. `SKILLS_MIGRATION.md`: modos de trabalho.
Para retomar com pouco contexto, comece pelo status. Consulte as seções relevantes dos demais arquivos. `PALM_REJECTION.md`, `TESTING.md` e `ARCHITECTURE.md` detalham a fase atual. Confira o código e os resultados antes de tratar um relato como causa confirmada.

## Continuidade entre sessões
- A cada mudança relevante, atualize `PROJECT_STATUS.md` com evidência, pendência e próxima ação. Registre decisões duradouras em `PROJECT_CONTEXT.md`, mudanças de etapa em `ROADMAP.md` e alterações no fluxo das skills em `SKILLS_MIGRATION.md`.
- Evite duplicar histórico e saídas de comandos. Verifique branch, diff, CI e release no início da sessão. Nunca deduza teste físico a partir de um build.

## Comunicação com o usuário
- Responder em português. Pediu o modo "caveman": frases curtas, sem enrolação. Documentos, commits, avisos de segurança e tutoriais em texto normal.
- Usa Windows (Prompt de Comando) e não é desenvolvedor Android. Tutoriais: passos numerados, um comando por linha, caminho real, aspas em caminhos, o que esperar ver.
- Tirar dúvidas com ele quando a resposta mudar o que será feito; não perguntar o desnecessário.
- Separar o que foi testado, o que só compilou e o que é hipótese. Nunca afirmar teste no tablet sem relato dele.

## Prioridades
Escrita fluida > rejeição de palma > estabilidade > PDF > organização > instalação fácil > desempenho > extras.
UI bem simples e fácil; verde suave e creme (nem chamativo, nem preto e branco); barra no topo; usuária destra, com opção canhoto; vertical e horizontal.

## Restrições
- Repositório **público**: nunca commitar senhas, tokens, keystore, `.env`, CSVs de toque, dumps ou escrita pessoal.
- Nunca pedir senha. Token só se indispensável: restrito, curto e revogado depois.
- Não trocar a assinatura do APK nem `applicationId` (impede atualizar sem apagar dados).
- Sem serviços pagos obrigatórios. Funções principais offline. Sem WebView/PWA.
- Cloudflare R2: adiado. Não publicar nada lá sem autorização.
- Não recomendar root. Não religar o filtro de palma do Android (instável neste aparelho).
- Sem force push. Trabalhar em `dev`; `main` só tem o commit inicial.
- Mudança no formato salvo (`pagina.txt`) exige migração sem perder dados.

## Código
- `PalmRejectionEngine` fica em Kotlin puro (sem imports Android) e toda regra nova ganha teste.
- Mudou regra de palma: reproduzir as coletas reais (ver PROJECT_STATUS) e **olhar o resultado**; contagem sozinha já escondeu letra apagada.
- Sem dependência nova sem necessidade clara; versões fixas e licença livre.
- Sem botão falso nem dado simulado. Comentários em inglês, textos de tela em português.
- Commits: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`. Atualizar `CHANGELOG.md` e `PROJECT_STATUS.md`.

## Comandos
Requisitos: JDK 17, Android SDK 35, **Gradle 8.9 instalado** (não há Gradle Wrapper).

    gradle testDebugUnitTest          # testes
    gradle lintDebug                  # lint
    gradle assembleDebug              # app/build/outputs/apk/debug/app-debug.apk

Testes, lint e montagem do APK também foram executados no notebook. O APK local de depuração usa outra assinatura. No tablet com anotações, atualize pelo APK assinado do GitHub Releases. Desinstalar apaga as anotações.

Entrega normal: push em `dev` → Actions → release `v0.1.N` automática → usuário baixa o APK em
https://github.com/PedroToazza/tablet-notebook-amanda/releases
Push em `dev`/`main` dispara o workflow, inclusive só de documentos. Com CI verde e assinatura configurada, publica release. Agrupe a documentação na entrega autorizada.
