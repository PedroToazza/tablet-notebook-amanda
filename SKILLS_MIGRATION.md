# Modos de trabalho no Codex

Adaptações locais em `.agents/skills/`. Cada uma contém `SKILL.md` e metadados de interface. A fonte da migração foi a descrição do uso com Claude. Os plugins originais não estavam no ZIP. Não foi preciso instalar plugins globais.

| Skill | Uso no projeto |
|---|---|
| [caveman](.agents/skills/caveman/SKILL.md) | Respostas breves em português. Preservar precisão, segurança e instruções completas. Respeitar “normal mode” e “stop caveman”. |
| [brainstorming](.agents/skills/brainstorming/SKILL.md) | Confirmar o desenho de funcionalidades novas, como cadernos e PDF, com uma pergunta relevante de cada vez. Pular em ajustes pequenos ou execução direta. |
| [systematic-debugging](.agents/skills/systematic-debugging/SKILL.md) | Localizar a falha entre a entrega do evento, o Apoio, o motor e a gravação. Reproduzir antes de ajustar. |
| [verification-before-completion](.agents/skills/verification-before-completion/SKILL.md) | Distinguir teste local, CI, release e confirmação no Lenovo. Conferir dados privados e contexto. |

As duas primeiras reproduzem os modos usados antes. As duas últimas aplicam os princípios recomendados para depuração e verificação. Os quatro arquivos passaram no validador de skills do Codex.

## Continuidade
Para poupar contexto, começar por AGENTS.md e PROJECT_STATUS.md. Ler decisões, histórico e registros detalhados sob demanda. Registrar a decisão e a próxima evidência necessária, sem transcrições. Se o agente não carregar skills automaticamente, os links acima permitem a leitura direta.

## Opcionais
Planejamento, execução em etapas e TDD são úteis em mudanças grandes. Não foi definido um mínimo obrigatório de cobertura de 80%. Design, acessibilidade e geração de PDFs de teste ficam para as etapas correspondentes. As ferramentas de PDF para agentes não são dependências do app.

## Ferramentas
- JDK 17, Gradle 8.9 e SDK 35 para a verificação local e CI. Não há Wrapper.
- Kotlin 2.0.21, Python 3 e Pillow para os replays no pacote privado. Rodar fora do Git e inspecionar as três imagens.
- ADB opcional para diagnóstico. Ver TESTING.md. A publicação por push em dev gera uma release pública quando a assinatura está disponível.
