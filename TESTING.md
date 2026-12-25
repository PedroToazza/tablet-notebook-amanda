# Testes no tablet

## Pelo app
Botão "Teste": siga os passos 1 a 6 exibidos na tela, depois "Exportar CSV".
No passo 5, conte quantos dos 20 toques viraram ponto ou círculo.

## Pelo PC (dados brutos da tela)
1. Baixe o "SDK Platform-Tools" para Windows (site developer.android.com) e extraia em C:\platform-tools.
2. No tablet, ligue "Depuração USB" nas opções do desenvolvedor, conecte o cabo e autorize.
3. No Prompt:
       cd /d C:\platform-tools
       adb devices
       adb shell getevent -lp > capacidades.txt
       adb shell dumpsys input > input.txt
       adb shell getevent -lt > brutos.txt
4. Com o último comando rodando: apoie a mão, toque a caneta 20 vezes, depois Ctrl+C.
5. Desligue a depuração USB ao terminar.
