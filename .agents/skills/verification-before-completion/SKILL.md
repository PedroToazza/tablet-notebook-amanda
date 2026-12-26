---
name: verification-before-completion
description: Conferir uma mudança do Amanda Notebook antes de declarar correção, build, entrega ou validação no tablet.
---

Confira o diff e a branch. Garanta que a seleção para commit exclua dados pessoais, gravações, dumps, credenciais e APKs. Para o app, execute os testes pertinentes e, se disponível, o build e lint descritos em AGENTS.md. Verifique os resultados reais e as falhas que restarem.

Em alterações de palma, compare as gravações e confira visualmente a escrita. Para rotação e persistência, separe o que os testes cobrem do que requer o Lenovo. Ao relatar uma entrega, distinga código local, CI, release assinada e validação física. Confirme a versão de cada evidência. Um APK local pode ter outra assinatura.

Atualize PROJECT_STATUS.md com resultado, pendência e próximo teste. Atualize decisões e critérios nos demais arquivos apenas se mudarem. A publicação exige autorização do usuário.
