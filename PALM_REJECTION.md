# Rejeição de palma

## Dados do Lenovo TB311FU (Android SDK 36)
Caneta e mão chegam como dedo. Pressão sempre 1, orientação 0. A área satura em ~11,8 px nos dois casos.
Área grande não identifica a palma neste aparelho.

## Regras
1. Contato que nunca atinge 75% da área da caneta (11,3 px) é descartado ao levantar.
2. Entre contatos simultâneos, vence o mais acima e à esquerda (destro) ou à direita (canhoto).
3. Contato parado há mais de 0,7 s não vence um em movimento.

## Replay da coleta inicial
Só caneta: 41 de 41 traços mantidos. Só palma: 20 de 25 descartados. Ambos: 59 de 84 descartados, palavras preservadas na inspeção visual.
As regras foram criadas com estes mesmos dados; falta validar com nova coleta.

## Limites
Um toque isolado e forte da mão é indistinguível da caneta.

## Segunda coleta (0.2)
Nenhum traço de escrita registrado foi descartado na inspeção visual. Passavam pontos soltos da mão.
Regra nova: toque sem movimento só vale perto de escrita recente.
Relato "a caneta não escreve ao voltar": não explicado pelo registro. Verificar com "Local do ponteiro" do Android.

## Correção 0.4
Um contato só continua bloqueando outros se a marca dele for aceita. A área de apoio ignora toques iniciados na parte de baixo da tela.

## Filtro de palma do Android (TB311FU)
Ativado via device_config, ficou instável (resolução 0, contadores negativos, muitos cancelamentos). Não usar.
