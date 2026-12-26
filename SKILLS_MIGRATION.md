# Skills

Codex lê skills em `.agents/skills/<nome>/SKILL.md` (no repositório) ou `$HOME/.agents/skills`, com `name` e `description` no cabeçalho. Fonte: https://developers.openai.com/codex/skills (confira, pode mudar). Nenhuma pasta foi criada no repositório; copie o que quiser adotar.

## Usadas neste projeto

### caveman (plugin instalado pelo usuário)
- **Finalidade:** respostas curtíssimas sem perder conteúdo técnico. Pedida pelo usuário no primeiro pedido; continua ativa até ele dizer "normal mode" ou "stop caveman".
- **Dependências:** nenhuma.
- **Adaptação** (`.agents/skills/caveman/SKILL.md`):

```
---
name: caveman
description: Respostas curtas em português. Usar quando o usuário pedir caveman ou brevidade, até pedir o modo normal.
---
Fale curto. Corte saudações, enrolação e narração de ferramentas. Mantenha termos, números, comandos e negações exatos.
Clareza vence compressão. Texto normal em avisos de segurança, ações irreversíveis, tutoriais de vários passos, código, commits e documentos.
```

### brainstorming (plugin "superpowers")
- **Finalidade:** entender o que o usuário quer e aprovar o desenho antes de criar algo novo.
- **Como foi usada:** consultada no início. A fase 1 foi feita direto porque o prompt mandava começar; o design foi definido com três perguntas (paleta, barra, mão).
- **Adaptação:** antes de cadernos e PDF, apresentar em poucas linhas o entendimento e o desenho, com 1 pergunta por vez, e esperar o "sim". Pular para correções pequenas ou quando ele pedir para fazer direto. A skill original exige ainda plano escrito (`writing-plans`) e documento em `docs/superpowers/specs/`.
- **Dependências:** o plugin completo é opcional. [H] Há distribuição do superpowers para Codex; verificar antes de instalar.

## Disponíveis no ambiente anterior e **não** aplicadas
| Skill | Utilidade futura | No Codex |
|---|---|---|
| systematic-debugging, verification-before-completion | Próximos bugs de toque | Adotar o princípio: causa com evidência antes de corrigir; rodar verificação antes de dizer "feito" |
| test-driven-development, writing-plans, executing-plans | Cadernos e PDF | Opcionais |
| core-rules (do usuário) | Segurança, zero regressão, TDD, 80% de cobertura, funções curtas, sem números mágicos | [P] O código atual não segue tudo (sem TDD; limiares fixos; linhas densas). Perguntar antes de tornar obrigatório |
| token-lean (do usuário) | Economizar contexto | Buscas pontuais, saídas curtas |
| frontend-design, design-critique, ux-copy, accessibility-review | Design definitivo | Usar na fase 8 |
| pdf | Gerar PDFs de teste | Não é o motor de PDF do app |

## Ferramentas usadas fora de skills
| Ferramenta | Uso | No Codex |
|---|---|---|
| Git, GitHub Actions | Versão, build, release | Igual |
| kotlinc 2.0.21 | Testar o motor sem Android | `gradle testDebugUnitTest` ou kotlinc |
| `android.jar` 34 (repositório Sable/android-platforms) | Checar compilação sem SDK | Desnecessário com o SDK oficial |
| Python 3 + Pillow | Desenhar traços reproduzidos | Igual (scripts no pacote privado) |
| adb (`getevent`, `dumpsys input`, `device_config`) | Diagnóstico do tablet | Comandos em PROJECT_CONTEXT; o usuário executa |
| Busca web | Especificações e documentação | Usar antes de afirmar fatos que mudam |
