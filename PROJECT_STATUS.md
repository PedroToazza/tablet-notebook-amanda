# Status do Amanda Notebook · 26/12/2026

## Retomar aqui
- Fase 2. A prioridade é voltar a escrever com a palma inteira apoiada, **sem depender de luva**. Cadernos e PDF aguardam.
- Base pública da migração em `dev` com a v0.1.6 (`f46533f`, CI 6 verde). O bundle `c161adb` acrescentou somente os cinco documentos. A versão seguinte inclui **⋯ → Testar escrita**. Conferir a tag efetiva em [Releases](https://github.com/PedroToazza/tablet-notebook-amanda/releases) e o commit em [Actions](https://github.com/PedroToazza/tablet-notebook-amanda/actions/workflows/build.yml?query=branch%3Adev). `main` permanece no commit inicial.
- Relato do usuário em 26/12, versão instalada e orientação não confirmadas. Sem a mão, todos os riscos saíram. **Com a mão inteira apoiada, nenhum risco sai. Com apoio parcial, começa e depois para.** Ao apoiar durante a linha, pode seguir por um trecho e falhar ao levantar só a ponta e voltar a encostá-la. O trecho escrito fica. Não interpretar como atraso inicial.
- A causa segue aberta. Houve relato anterior de falta de sinal também no “Local do ponteiro”. Isso não prova que o controlador suprimiu cada tentativa. A alça do Apoio captura a sequência inteira, e entrar na região protegida descarta o traço inteiro. O CSV antigo não vê esses casos.

## Próxima tarefa
1. Seguir [o teste curto](TESTING.md) no Lenovo. Com Apoio desligado, comparar dez riscos sem mão, com apoio parcial e com a palma inteira. Em cada série registrar **Inícios na faixa**, **Aceitos**, motivos e interrupções. Repetir com Apoio se houver diferença. Anotar orientação e versão.
2. Se faltarem inícios, comparar o mesmo gesto com “Local do ponteiro” e conferir se a ponta começa dentro da faixa. Se houver azul sem grafite, investigar o motivo contado no app. Se a linha azul parar, conferir se o contato termina ou se faltam movimentos. Não reduzir limiares às cegas.
3. Validar barra, Apoio, rotação, ferramentas, rolagem e persistência em ambas as orientações. Só depois iniciar cadernos, migrando `pagina.txt` como primeira página.

## Evidência
- A tela de teste usa uma PadView temporária, com as regras da caneta normal. Conta antes do Apoio e mostra decisões finais. Não grava a página, preferências de teste ou CSV. **Ainda sem validação física da nova tela.**
- Localmente, JDK 17, Gradle 8.9 e SDK 35. Passaram 11 testes JUnit (6 do motor e 5 de contagem e motivos), lint e montagem do APK. Um teste separado em Robolectric simulou os dois formatos de tela, mão mantida, reutilização da ponta, cancelamento, Apoio e preservação do arquivo e das preferências. Simulação fora do projeto, sem nova dependência no app.
- As três imagens dos replays antigos ficaram idênticas às da base, com inspeção visual. Coleta 1 manteve 41/41 só caneta, 6/25 só palma, 23/84 mistos. Coleta 2 manteve 107 contatos, sem rótulos individuais. Ver [limitações](PALM_REJECTION.md).
- Instalação, exportação CSV, salvamento simples e desfazer já tinham retorno positivo. A versão antiga do Apoio por porcentagem agradou. Falta confirmar o canto arrastável, ambas as orientações, canhoto, borracha e marca-texto com mão apoiada e fluidez.

## Pendências técnicas
- Página única. Sem biblioteca, PDF, backup, perfis, zoom livre ou calibração. A horizontal amplia a página e mostra menos conteúdo. Rolagem por botões.
- Pontos isolados longe da escrita são descartados. A memória de proximidade usa pixels e não acompanha rolagem, limpeza ou desfazer. Toques fortes da mão podem passar.
- Cache recriado a cada operação, borracha por amostras, serialização na thread da interface, leitura síncrona e falhas de arquivo silenciosas. Formato sem versão.
- Faltam o modelo exato da caneta, registros sincronizados de cada tentativa falha e a transcrição original do Claude. Não repetir o filtro de palma do Android, que piorou os cancelamentos.

## Ambiente
Checkout em `%USERPROFILE%\tablet-notebook-amanda`, branch `dev`. Há outra cópia antiga em System32, sem uso. Os arquivos privados e o ambiente portátil ficam fora do Git. Não instalar o APK local sobre o do Releases. Usar o APK assinado da release para atualizar sem apagar notas.
