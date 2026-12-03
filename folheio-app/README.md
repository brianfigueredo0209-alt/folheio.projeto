# Folheio — Aplicativo Android

Aplicativo do Folheio feito em Kotlin com Jetpack Compose. Tem login, cadastro,
tela inicial com busca, detalhes do livro, publicação, chat, perfil e assinatura Premium.

## Integração com a API

O app usa a [Folheio API](https://github.com/lfernandonassau/NBF202602008) (Spring Boot):

| Ação no app | Rota da API |
|---|---|
| Abrir o app (lista de livros) | `GET /books` |
| Publicar um livro | `POST /books` |

- O cliente HTTP (Retrofit) fica em `app/src/main/java/com/exemplo/aplicativo/api/ApiService.kt`.
- A sincronização fica em `data/BookStore.kt` (`sincronizarComApi` e `enviarParaApi`).
- Os livros da API aparecem no topo da tela inicial; os livros de exemplo continuam aparecendo.
- Se a API estiver fora do ar, a tela inicial mostra um aviso. Tocar nele tenta carregar de novo.
  Livros publicados nesse período ficam só no app.
- Favoritos, chat, perfil e Premium ainda são locais, pois a API ainda não tem essas rotas.

## Executar

1. Suba a API (no repositório da API): `docker compose up -d` e `.\mvnw.cmd spring-boot:run`.
2. Abra a pasta `folheio-app` no Android Studio e rode no emulador.

O emulador acessa a API em `http://10.0.2.2:8080` (o `localhost` do computador).
Para um celular físico na mesma rede Wi-Fi, gere o app com o IP do computador:

```powershell
.\gradlew.bat :app:assembleDebug -PfolheioApiUrl=http://192.168.1.10:8080
```
