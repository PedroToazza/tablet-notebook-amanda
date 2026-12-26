# Contexto do projeto

Marcas: **[C]** confirmado (dado, código ou relato), **[H]** hipótese, **[P]** decisão pendente, **[NR]** não recuperável.

## 1. Objetivo e público
- [C] Substituir cadernos físicos em estudos universitários: importar material de professores, resolver exercícios, escrever sobre PDF, organizar disciplinas.
- [C] Aparelho: Lenovo Tab TB311FU ("Lenovo Tab 10"), Android SDK 36, tela 1920×1200, caneta de toque de terceiros. Quem usa é destro.
- [C] Experiência: bem simples e fácil; cores não chamativas, mas não preto e branco. Escolhido: verde suave e creme, barra no topo.
- [C] Quer rejeição de palma "quase 100%", como a nativa, justamente porque o tablet não a oferece para essa caneta.
- [C] Em 26/12, o usuário confirmou que deseja escrever com a mão apoiada sem depender de luva. Priorizar a retomada de traços com a mão já encostada.
- [C] Inspirações: Goodnotes, Notability, Notewise, Samsung Notes, Flexcil, Noteshelf, Nebo.
- Repositório: https://github.com/PedroToazza/tablet-notebook-amanda (público).

## 2. Origem dos requisitos
O usuário enviou um prompt longo no início e **disse que não o conferiu**. Trate a seção 3 como intenção aprovada em linhas gerais, mas confirme detalhes caros antes de construir. [NR] O texto literal não está no repositório; se o usuário o tiver, pode salvá-lo como `docs/PROMPT_ORIGINAL.md`.

## 3. Requisitos funcionais (do prompt)
**Escrita:** canetas esferográfica, tinteiro, lápis, técnica, pincel; marca-texto transparente; borracha tradicional, por traço, parcial e só de marca-texto; cores, favoritas, conta-gotas; espessura e opacidade; desfazer, refazer, histórico; suavização e estabilização; pressão e inclinação se o hardware der; laço (mover, copiar, redimensionar, rotacionar, recolorir, agrupar, duplicar); texto, imagens, adesivos; setas, retas, reconhecimento de formas; régua e ferramentas de matemática/física; laser temporário. Traços vetoriais, nítidos no zoom.

**Cadernos:** criar, renomear, excluir, duplicar; capas; tamanhos e orientação; papel branco, pautado, quadriculado, pontilhado, milimetrado, Cornell, partitura, escuro, modelos próprios e importados; páginas (criar, duplicar, inserir, excluir, arrastar, miniaturas, numeração, favoritos); rolagem vertical contínua e horizontal; zoom e zoom de escrita; tela cheia e concentração; abas; avaliar lousa infinita. Sem limite artificial.

**PDF (central):** importar do armazenamento, por compartilhamento e downloads; escrever, destacar, comentar, texto, imagens; inserir, duplicar, reordenar, excluir, rotacionar, combinar, dividir, extrair páginas; busca de texto, sumário, links, marcadores; retomar última página; miniaturas; exportar PDF anotado, páginas selecionadas ou imagens; compartilhar. Original intacto e anotações separadas; preservar texto pesquisável e vetores na exportação quando possível; renderização sob demanda e cache.

**Biblioteca:** pastas, subpastas, disciplinas, semestres, etiquetas, favoritos, recentes, busca global, ordenação, seleção múltipla, mover, duplicar, arquivar, lixeira, progresso de leitura, lista/grade, fixados, histórico.

**Estudo:** tela dividida, dois documentos, copiar trechos, links entre nota e material, flashcards com revisão espaçada e ocultação de respostas, tarefas, Pomodoro, áudio de aula sincronizado, OCR, busca em manuscrito, escrita para texto, matemática, digitalização com correção de perspectiva, imagens como páginas, resumos, apresentação. Só soluções gratuitas; nunca atrasar escrita, palma e PDF.

**Palma:** usar TOOL_TYPE, cancelamento, histórico e ponteiros; motor separado com níveis (caneta, palma, dedo, indeterminado); calibração guiada com perfis (salvar, redefinir, exportar, importar); modos (automático, só caneta ativa, capacitiva, destro, canhoto, dedo, desligado), sensibilidade, zona de exclusão, bloqueio de gestos, modo navegação; ML local só se os dados mostrarem ganho.

**Diagnóstico e desenvolvedor:** ponteiros, área, pressão, velocidade, classificação, confiança, motivo, cancelados, latência, frequência, exportar CSV/JSON; testes de escrita, palma, multitoque, latência, render, PDF, salvamento, recuperação, zoom, memória, FPS, logs, versão, hardware; documento de demonstração.

## 4. Requisitos não funcionais
Offline e sem conta; baixa latência, 60 FPS; RAM e bateria em aparelho de entrada; salvamento automático, gravação atômica, formato versionado, migrações, backup/restauração/exportação; nunca apagar cadernos em falha ou atualização; bibliotecas livres com licença verificada; módulos separados (escrita, render, palma, documentos, PDF, banco, biblioteca, sync, backup, diagnóstico, UI); testes unitários, integração, instrumentados e regressão de palma; instalação simples por APK. Documentos pedidos: README, instruções do agente, .gitignore, ROADMAP, ARCHITECTURE, TESTING, PALM_REJECTION, CLOUDFLARE_SETUP, CHANGELOG, Actions.

## 5. Arquitetura atual [C]
Um módulo `app`, sem bibliotecas em execução (só JUnit em teste). Kotlin 2.0.21, AGP 8.7.3, Gradle 8.9, compileSdk 35, minSdk 26, targetSdk 34 (evita edge-to-edge obrigatório), Java 17, `applicationId com.amanda.notebook`.

| Arquivo | Papel |
|---|---|
| `MainActivity.kt` | Barra, menu ⋯, exportação CSV (seletor de arquivos), tela cheia imersiva |
| `PadView.kt` | Toque, área de apoio, desenho, predição, cache, desfazer, salvamento, log; `Theme`, `Tool`, `Stroke` |
| `PalmRejectionEngine.kt` | Classificação, Kotlin puro |
| `FlowLayout.kt` | Barra que quebra em linhas |
| `WritingTest.kt` e `WritingTestCounters.kt` | Tela temporária e contagem por ID dos contatos iniciados na faixa, antes do Apoio |
| `PalmRejectionEngineTest.kt` e `WritingTestCountersTest.kt` | 11 testes unitários |

- Coordenadas: a página tem 1200 unidades de largura; `zoom = larguraDaView/1200`; rolagem vertical em `offset`. O motor de palma recebe **pixels de tela**.
- Salvamento: `filesDir/pagina.txt`, `AtomicFile`, uma linha por traço `cor;largura;x,y x,y ...`, sem versão. Uma única página.
- Preferências: SharedPreferences `app` (`right`, `guard`, `gxP/gyP`, `gxL/gyL`). Cor, ferramenta, espessura, rolagem e desfazer não persistem.
- **Testar escrita** usa outra PadView, sem ler ou gravar a página. Os ajustes temporários de Apoio não são salvos. O motor devolve o motivo da decisão mantendo a API booleana para os replays. O antigo **Diagnóstico** continua separado.

### Regra de palma vigente
1. Guardas de `PadView`: contato que toca a área de apoio é ignorado por inteiro; a alça da área captura o arraste.
2. Contato precisa atingir `0,62 × 11,3 px` de área para valer.
3. Entre simultâneos, vence o de menor `x+y` (destro) ou `-x+y` (canhoto); stylus nativa vence sempre. Contato parado há mais de 700 ms (deslocamento ≤15 px) não vence um em movimento.
4. Quem perde fica oculto. Se ainda estiver em contato quando o vencedor for descartado, pode voltar.
5. Ponto sem movimento (<6 px) só vale a até 80 px das caixas dos últimos 30 traços. Desligado na borracha e no Diagnóstico.
6. Cancelamento do Android (`FLAG_CANCELED`, `ACTION_CANCEL`) descarta.

Os limiares são em pixels e calibrados só neste tablet.

## 6. Medições do tablet [C]
- Caneta chega como dedo (`toolType=1`); pressão sempre 1,0; orientação 0; amostras a cada ~8 ms; até 5 contatos observados.
- `touchMajor` máximo ~11,8 px para caneta **e** para palma. Na coleta 1, traços de caneta chegaram a pelo menos 11,1–11,5; contatos de palma eram muitas vezes pequenos (mediana ~3,3).
- Separação útil é a posição: a mão fica abaixo e à direita da ponta.
- Driver `himax-touchscreen`: 10 slots; X 0–11999, Y 0–19199; TOUCH_MAJOR, WIDTH_MAJOR e PRESSURE 0–200; resolução 0. Pressão bruta sempre 200 no toque (inútil). Área bruta da caneta 87–104 em toques curtos; palma forte 7–91, quase sempre 15–40. A tela não mostra a palma como área grande.
- Fabricante (PSREF, https://psref.lenovo.com/Product/LenovoTablets/Lenovo_Tab): aceita só caneta passiva; 60 Hz.
- **Com a mão apoiada, muitas vezes a caneta não aparece nem no "Local do ponteiro" do Android** (relato). [H] O controlador da tela suprime os toques. Nenhum ajuste no app recupera toque não entregue.
- Em 26/12, sem mão, todos os riscos saíram. Com a mão inteira apoiada, nenhum saiu. Com apoio parcial a escrita começou e depois parou. [C por relato] Versão e orientação não confirmadas. A ausência de registros no CSV antigo não localiza a falha, pois o Apoio é processado antes do log.
- Filtro de palma do Android (`UnwantedInteractionBlocker`): vem desligado. Ligado com `device_config put input_native_boot palm_rejection_enabled 1`: resolução 0, muitos cancelamentos (16 contra 3), contador de dedos negativo. Foi desfeito e o tablet reiniciado. Não usar.
- "Escrita à mão com stylus" (opção de desenvolvedor) não afeta: a caneta não é stylus para o sistema.

## 7. Decisões e justificativas
| Decisão | Motivo |
|---|---|
| Kotlin + View própria, sem Compose/Ink/Room por ora | Acesso direto a MotionEvent e build enxuto para validar o hardware. **[P]** Reavaliar em cadernos/PDF |
| Motor de palma puro | Testável e reproduzível com dados gravados |
| Posição em vez de área | Área satura igual |
| Cache em bitmap + predição linear própria | Menos atraso sem dependência. Biblioteca de predição/front buffer fica como opção |
| GitHub Releases | APK direto no tablet, sem login; usuário preferiu a R2 |
| Keystore em secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, alias `amanda`) | Atualizar sem desinstalar |
| `fullSensor`, tela imersiva, exclusão de gestos | Girar sempre e evitar que a mão acione gestos |

## 8. Alternativas descartadas
- Razão de área > 2× a caneta: nunca dispara.
- Ignorar marca iniciada 400 px abaixo da última em <2 s: apagou uma letra real.
- Baixar de 700 ms para 200 ms o limite de "parado": apagou um "o" pequeno.
- Palma permanente ao perder: um toque parado bloqueava a caneta.
- Área de apoio por porcentagem fixa: trocada por canto arrastável.
- Roteiro "Teste 1–6" no app: cumpriu o papel e foi removido.
- Filtro do Android, root, arquivo .idc: instável ou exige root.
- Pressão/orientação: constantes. ML sobre área: sem sinal para aprender. [H] ML sobre trajetória e posição não foi tentado.
- R2 como canal: adiado.

## 9. Integrações e infraestrutura
- GitHub Actions `.github/workflows/build.yml`: push em `main`/`dev`, PR ou manual; testes, lint, APK, artefato e release (se houver secret de assinatura e não for PR). Secrets configurados [C, pois há releases]. O botão manual exige o workflow na `main`.
- Cloudflare R2: o usuário já tem infraestrutura. Plano futuro: Worker intermediando, bucket privado para dados separado do de distribuição, sem chaves no APK, sync incremental com checksum e conflitos, só Wi-Fi opcional, manifesto `latest.json`. D1 a avaliar. Detalhes de conta: [NR].
- `CLOUDFLARE_SETUP.md` hoje trata só de assinatura.
