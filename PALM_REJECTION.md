# Rejeição de palma

## Lenovo TB311FU
Nas quatro coletas, caneta capacitiva e mão chegaram como dedo com pressão 1. A orientação e o máximo de touchMajor não separam bem as duas. A área de contato pode chegar a cerca de 11,8 px nos dois casos. A palma também produz muitos contatos pequenos. A hipótese de supressão de toques antes do app continua em investigação. Ver medições e tentativas descartadas em [PROJECT_CONTEXT.md](PROJECT_CONTEXT.md).

## Regras que estão no código
1. PadView trata a alça do Apoio antes do motor. Quando o primeiro toque começa perto da alça, o arraste consome a sequência até esse ponteiro sair. Um contato que entra no canto protegido perde o traço inteiro e permanece ignorado até levantar.
2. Para dedo, o maior touchMajor deve alcançar 62% de 11,3 px (7,006 px). Caneta e borracha nativas são confirmadas diretamente. Um contato identificado pelo sistema como palma fica excluído.
3. Entre confirmados concorrentes, a caneta nativa tem prioridade. Para destros, vence o menor x + y. Para canhotos, o menor −x + y. Contato com pelo menos 700 ms e deslocamento máximo de até 15 px perde prioridade diante de um móvel.
4. O perdedor fica oculto. Se o vencedor for descartado enquanto o perdedor ainda estiver ativo, o motor libera o perdedor. Não recupera um traço que já terminou.
5. Em escrita normal, movimento menor que 6 px só passa na vizinhança de um dos últimos 30 traços aceitos (caixa expandida em 80 px em cada direção). Borracha e Diagnóstico pulam esta regra. Cancelamentos do sistema descartam o contato.

## Como interpretar o teste
Em **Testar escrita**, os riscos azuis representam amostras entregues à PadView para contatos iniciados na faixa. Grafite representa a escrita, que ainda pode desaparecer ao levantar. A decisão final está em **Aceitos**. O contador mede inícios de contato, sem identificação física da ponta. Um único risco pode gerar mais de um contato. Um dedo ou a palma dentro da faixa também conta.

- **Apoio** inclui a alça e a área protegida. **Palma** inclui a competição entre contatos e a classificação do sistema.
- **Fracos** ficaram abaixo do limiar. **Pontos isolados** falharam na vizinhança. **Cancelados** incluem cancelamento do Android ou uma sequência interrompida pelo próximo início.
- **Sem registro**, se aparecer, indica que o motor não tinha o contato ao terminar. Nenhum motivo é inferido para uma tentativa que não gerou um início dentro da faixa.

## Regressão
Use o pacote privado fora do Git. Na base `f46533f`, o primeiro replay mantém 41/41 só caneta, 6/25 só palma e 23/84 mistos. O segundo mantém 107. A coleta mista e a segunda não rotulam a ponta individualmente. Inspecione as imagens de escrita e pontos, além das contagens.

Os scripts históricos são aproximações. A primeira coleta não traz actionIndex e o replay marca como perdido um contato ocultado mesmo se voltar depois. O segundo replay trata ACTION_CANCEL, mas não interpreta FLAG_CANCELED sozinho. Nenhum dos dois reproduz a interface do Apoio. O CSV do Diagnóstico filtra o Apoio, registra a marca de palma antes de resolve e desliga a regra de ponto isolado. Não use esse CSV como referência completa da escrita normal.
