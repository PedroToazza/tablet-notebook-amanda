---
name: systematic-debugging
description: Investigar falhas de escrita, palma e multitoque do Amanda Notebook no Lenovo TB311FU com coleta, reprodução e teste de regressão.
---

Consulte TESTING.md e PALM_REJECTION.md. Identifique a versão, orientação, ferramenta, Apoio, mão e ordem em que os contatos começam. Diferencie “nunca apareceu”, “sumiu ao soltar” e “foi apagado depois”.

Siga o evento desde a entrega à PadView até a alça, a região do Apoio, o motor, o cancelamento, a confirmação e o desenho. Confira a cobertura do gravador na versão analisada. Um CSV filtrado não comprova ausência de toque físico. Compare com uma referência sem palma. Nunca confunda número de contatos com número de letras.

Teste uma hipótese por vez. Reproduza primeiro com dados sintéticos ou com as coletas locais fora do Git. Para mudanças nas regras, cubra o caso em Kotlin puro, rode os dois replays e inspecione as imagens, incluindo letras pequenas e pontos. Registre a evidência, a limitação e o teste seguinte sem incluir escrita pessoal.
