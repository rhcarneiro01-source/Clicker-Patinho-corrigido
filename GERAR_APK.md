# Gerar o APK

## Opção 1 — GitHub Actions

1. Crie um repositório no GitHub.
2. Envie todo o conteúdo desta pasta.
3. Abra a aba **Actions**.
4. Escolha **Build Android APK**.
5. Clique em **Run workflow**.
6. Quando finalizar, abra a execução e baixe o artefato **Patinho-Clicker-Pro-APK**.
7. Dentro do ZIP estará o arquivo `app-debug.apk`.

## Opção 2 — Android Studio

1. Abra esta pasta no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Acesse **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. O arquivo será gerado em:

`app/build/outputs/apk/debug/app-debug.apk`

## APK para a Play Store

A Play Store recomenda Android App Bundle. Para gerar:

1. Acesse **Build > Generate Signed Bundle / APK**.
2. Selecione **Android App Bundle**.
3. Crie ou selecione uma chave de assinatura.
4. Escolha a variante `release`.
5. Gere o arquivo `.aab`.
