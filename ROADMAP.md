# Roadmap

Uma etapa só termina com: CI verde, APK na release, roteiro de teste enviado e **confirmação do usuário no tablet** nas duas orientações.

| # | Etapa | Depende de | Pronto quando |
|---|---|---|---|
| 1 | Diagnóstico do hardware | — | **Concluída** |
| 2 | Fechar escrita e apoio (atual) | 1 | Comparar 10 riscos sem mão, com apoio parcial e com palma inteira. Validar a retomada sem luva, Apoio, barra e persistência nas duas orientações. Ver TESTING.md |
| 3 | Cadernos | 2 | Criar, abrir, renomear, excluir; várias páginas; inserir, duplicar, excluir, reordenar; miniaturas; papel branco, pautado, quadriculado, pontilhado; dados antigos migrados; salvamento sobrevive a fechar à força |
| 4 | PDF | 3 | Importar e receber por compartilhamento; anotar sem alterar o original; navegar; retomar página; exportar PDF anotado; PDF grande sem travar |
| 5 | Biblioteca e segurança dos dados | 3 | Pastas/disciplinas, busca, favoritos, lixeira; backup e restauração testados de ida e volta |
| 6 | Ferramentas avançadas | 3–5 | Cada uma usável sozinha: laço, formas e réguas, tela dividida, flashcards, OCR, áudio |
| 7 | Cloudflare | 5 + autorização | Backup/sync privado sem segredo no APK; app segue funcionando offline |
| 8 | Refinamento | todas | Regressão, desempenho medido, revisão de segurança, design definitivo discutido com o usuário |

## Prioridade dentro das etapas
1. Nunca perder anotações. 2. Fluidez. 3. Palma. 4. PDF. 5. Organização.

## Melhorias técnicas pendentes
- Gradle Wrapper para padronizar a instalação futura. Já é possível compilar com Gradle 8.9 local.
- Cache incremental e salvamento fora da thread de UI (antes de páginas longas).
- Formato de página versionado; avaliar Room para metadados.
- Zoom e rolagem sem conflito com a palma; modo navegação.
- Persistir cor, ferramenta e espessura.
- Calibração com perfis e sensibilidade; limiares proporcionais à densidade da tela.
- Menu de desenvolvedor com latência e FPS; arquivo de demonstração.
- Avaliar AndroidX Ink, predição e front buffer (verificar versões estáveis na hora).
- PR `dev` → `main` quando houver versão estável.

## Decisões pendentes
Escolher Compose ou Views na biblioteca, avaliar a biblioteca de PDF e exportação e decidir sobre lousa infinita. Se a entrega de toques limitar a escrita, discutir alternativas com o usuário. A solução desejada dispensa luvas.
