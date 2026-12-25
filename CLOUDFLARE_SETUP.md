# R2 e assinatura
GitHub > Settings > Secrets and variables > Actions.
- Secrets: KEYSTORE_BASE64, KEYSTORE_PASSWORD, R2_ACCOUNT_ID, R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY, R2_BUCKET
- Variable: R2_PUBLIC_URL (domínio público do bucket, sem barra no final)

Use um bucket só para distribuição (público), nunca o de backups. Token R2: Object Read & Write apenas nesse bucket.
Publicar: Actions > APK > Run workflow > marcar "Publicar no R2" (o botão exige o workflow na `main`).
O plano gratuito tem limites de armazenamento e operações; confira os preços atuais do R2.
