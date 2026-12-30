# Teste de carteiras em WebView (Android), por níveis

Cole o externalToken no fim da URL e toque em Carregar.
Cada mudança de chave só vale depois de tocar em Carregar.

## Níveis (um ajuste a mais por vez)

| Nível | Ajuste |
|---|---|
| 0 | Mesma tela, tudo desmarcado |
| 1 | + Payment Request |
| 2 | + user agent |
| 3 | + Popup WebView |
| 4 | + cookies de terceiros |
| 5 | Custom Tab (desmarque o resto) |

## Anotar em cada nível

Sucesso é a folha do Google Pay abrir. A página usa produção: confirmar o pagamento pode gerar cobrança real.

| Nível | Botão no iframe | Abriu o pagamento | Google Pay | Erro exibido |
|---|---|---|---|---|

Anote também a versão do WebView e do Google Play services (Google Pay pede 25.18.30+ e WebView 137+).

## Limite do teste
O Google exige publicar o registro do app (Google Pay & Wallet Console) para o Google Pay funcionar em WebView.
Este app de teste não está registrado: um erro do Google com tudo ligado pode ser por isso, e não por configuração do WebView.

Guia: https://developers.google.com/pay/api/android/guides/recipes/using-android-webview
