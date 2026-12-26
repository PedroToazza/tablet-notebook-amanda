# Status (26/12/2026)

## Versão
- `dev` em `f46533f` + commit desta documentação. Actions run 6 verde; release `v0.1.6` publicada [C].
- [P] Não há relato de que a v0.1.6 foi instalada ou testada.
- `main` só tem o commit inicial.

## Próxima tarefa (exata)
1. Pedir ao usuário que instale a última release e valide, na vertical **e** na horizontal: botões todos visíveis; ligar **Apoio**, arrastar a bolinha e escrever; girar e conferir texto e ajuste; borracha, desfazer, ▲ ▼; fechar e reabrir.
2. Corrigir o que falhar e ajustar a área de apoio conforme o retorno (disse que ficou boa, "talvez ajustar").
3. Só então iniciar **cadernos com várias páginas e papel pautado/quadriculado** (fase 3 do ROADMAP). Antes de gravar o novo formato, migrar `pagina.txt` como primeira página.

O último pedido de funcionalidade foi: ajustar o apoio, fazer tudo funcionar nas duas orientações e "daí partimos para as funcionalidades". Depois veio só esta migração.

## Concluído (compila e passa no CI; validação no tablet varia)
| Item | Validado pelo usuário? |
|---|---|
| Instalação por APK e release automática | Sim |
| Diagnóstico e exportação CSV | Sim |
| Caneta, salvamento e desfazer (v0.1.2) | Sim ("o que não falei funciona"), exceto palma, borracha e marca-texto com mão apoiada |
| Rejeição por posição | Parcial: funciona muitas vezes |
| Área de apoio | "Ficou boa" na versão por porcentagem |
| Canto arrastável, barra em linhas, três ferramentas, menu ⋯ (v0.1.6) | Não |
| Rotação e ▲ ▼ | Não confirmado |
| Redução de atraso (cache e predição) | Sem retorno |

## Parcial
- Escrita: um tipo de caneta, marca-texto, borracha por traço, 4 cores, 3 espessuras. Sem pressão, zoom livre, laço ou formas.
- Página única, sem biblioteca, PDF, calibração, perfis, modos, sensibilidade, backup, latência/FPS, JSON, menu de desenvolvedor completo.
- Canhoto implementado e só testado em unidade.

## Bugs e limitações conhecidos
1. **Caneta não detectada com a mão apoiada** (principal). O toque não chega ao Android. [C pelo "Local do ponteiro"; causa no controlador é H]. Sem solução no app.
2. Raro: toque chega e não risca, ao reposicionar a mão. Não isolado nos registros [H: toque curto e fraco].
3. Toque forte e isolado da palma é aceito (6 de 25 na coleta só-palma).
4. Ponto isolado longe da escrita é descartado de propósito (inclui o primeiro ponto de uma página vazia).
5. Horizontal mostra bem menos página (ampliação 1,6×); rolagem só por botões.
6. O log só grava com **Diagnóstico** ligado, e esse modo muda a regra de ponto solto.

### Achados em leitura do código (não reproduzidos no tablet)
- Cada traço confirmado invalida o cache: aloca bitmap de tela cheia e redesenha todos os traços.
- `save()` monta o texto de todos os traços na thread de UI; `load()` é síncrono.
- Com borracha ativa, todos os traços são redesenhados a cada quadro; o teste da borracha olha pontos, não segmentos.
- Alça do apoio (raio 48 px) pode capturar um toque de escrita ou da mão.
- Falha ao salvar ou carregar é silenciosa; formato sem versão.

## O que já foi tentado sem resolver o bug principal
Regra por área; regra por posição; liberar bloqueios; limiar 0,75→0,62; tela cheia e exclusão de gestos; área de apoio; filtro de palma do Android (piorou e foi desfeito). Sugerido e **sem resultado relatado**: meia grossa com furos como luva de teste, depois luva de desenho.

## Testes e ferramentas
- CI: `testDebugUnitTest lintDebug assembleDebug` (verde).
- Dados reais fora do repositório, no pacote `amanda-dados-privados.zip` entregue ao usuário (ver `LEIA-ME.md` dele). Linha de base em `f46533f`: coleta 1 mantém 41/41 traços só-caneta, 6/25 só-palma, 23/84 no misto; coleta 2 mantém 107 contatos.
- A coleta 2 não tem rótulo por traço: comparar imagens.

## Ambiente do usuário
- Repositório em `%USERPROFILE%\tablet-notebook-amanda`. A cópia local ficou na `main`: rodar `git fetch origin`, `git switch dev`, `git pull`.
- As entregas anteriores eram arquivos `.bundle` porque o assistente não tinha acesso de escrita. O Codex com o git do usuário pode dispensar isso.
- Pode ter sobrado um clone em `C:\Windows\System32` [H].
- `adb` em `%USERPROFILE%\Downloads\platform-tools-latest-windows\platform-tools`.
- Lembrar de desligar "Depuração USB" e "Local do ponteiro" se não estiverem em uso.
- O usuário guarda `assinatura-SECRETA.txt`. Perder a chave impede atualizar sem desinstalar. Não pedir nem commitar.

## Documentos antigos desatualizados
- `TESTING.md`: cita o botão "Teste", removido.
- `PALM_REJECTION.md`: cita 75% (vigente 62%) e regras anteriores.
- `ARCHITECTURE.md`: descreve a fase 1.
- `CHANGELOG.md`: numeração 0.x fora de ordem e diferente das releases `v0.1.N`.

## Não recuperável
Transcrição integral das conversas e saídas antigas de ferramentas; marca e modelo da caneta; se o teste da meia foi feito; quantos toques foram de fato feitos na gravação bruta com mão apoiada; estado atual do tablet e do PC.
