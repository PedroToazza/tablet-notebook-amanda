# Testes no Lenovo

Atualize com `amanda-notebook.apk` da [última release assinada](https://github.com/PedroToazza/tablet-notebook-amanda/releases/latest). Se aparecer um pedido de desinstalação, pare. Desinstalar apaga os dados do app.

## Teste curto da escrita
1. Abra **⋯ → Testar escrita**. Confira que o botão mostra **Apoio desligado**. A tela de teste é temporária. Não use “Limpar página”.
2. Com a mão fora da tela, faça dez riscos de 1 a 2 cm dentro da faixa azul-clara, separados. Levante a ponta entre eles.
3. Anote **Inícios na faixa**, **Aceitos** e os motivos com valor acima de zero. Observe se o azul para antes do fim de algum risco. Toque em **Zerar teste**.
4. Repita apoiando só uma parte da mão abaixo da faixa. Mantenha a mão parada e levante só a ponta. Anote os números e zere.
5. Repita com a palma inteira abaixo da faixa. Anote os números mesmo que sejam zero.
6. Para testar a transição, comece um risco sem a mão, apoie a palma no meio e complete o movimento. Sem tirar a mão, levante só a ponta e faça outro risco. Compare o azul e o grafite depois de levantar.
7. Se necessário, ligue o Apoio. Posicione o canto verde sob a palma, sem cobrir a faixa. Solte a bolinha, zere e repita. Trocar o Apoio ou girar reinicia a medição. Anote o resultado antes de mudar.
8. Volte e confira que as notas e o Apoio da página continuam como estavam. Repita na outra orientação quando possível.

Para relatar, envie versão, orientação e os números de cada série. Não é necessário enviar escrita pessoal nem CSV. A faixa conta contatos iniciados nela, inclusive a mão se encostar ali. Veja [como interpretar](PALM_REJECTION.md).

## Página normal nas duas orientações
- Confira se todos os botões estão acessíveis. Teste caneta, marca-texto e borracha em marcas de teste. Desfaça e refaça.
- Ative Apoio, mova a bolinha, solte e escreva fora do verde. Gire e ajuste o canto na outra orientação. Ao voltar, confira os dois ajustes.
- Use ▲ e ▼, feche e reabra. Confira a escrita e a posição do Apoio. A posição da rolagem não é persistida.

## Investigação adicional
Se a ponta não iniciar na faixa, compare com “Local do ponteiro” do Android e desligue essa opção ao terminar. Não ligue o filtro experimental do Android. O menu **Diagnóstico** antigo é separado, muda a regra dos pontos e grava amostras só enquanto está ligado. Use **Exportar CSV** apenas para investigação local. A tela **Testar escrita** não exporta nem altera o log.

Se for realmente necessária uma coleta bruta, use o Prompt de Comando fora do repositório. Com Depuração USB habilitada e o computador autorizado, execute um comando por linha.

```bat
cd /d "%USERPROFILE%\Downloads\platform-tools-latest-windows\platform-tools"
adb devices
adb shell getevent -lp > capacidades.txt
adb shell dumpsys input > input.txt
adb shell getevent -lt > brutos.txt
```

A lista deve mostrar o tablet como `device`. Use nomes de arquivo novos para preservar gravações anteriores. Durante a última captura, repita uma série contando as tentativas, pressione Ctrl+C e desligue a Depuração USB. Mantenha os arquivos em local privado.
