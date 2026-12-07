# Upply

App Android que ajuda quem está começando a montar o currículo no formato **STAR**
(Situação, Tarefa, Ação, Resultado), com uma IA que dá nota, reescreve experiências
e calcula a compatibilidade com vagas reais.

Projeto final da disciplina de Desenvolvimento Mobile — IFSP Hortolândia.

| Pasta | O que é |
|---|---|
| `mobile/` | App Android (Kotlin, Jetpack Compose, Material 3, Navigation Compose) |
| `server/` | Servidor Spring Boot (Java 21, Maven) com Postgres do Supabase |

O app fala **somente** com o servidor. Tudo roda localmente: o servidor no PC e o app no
emulador ou num celular na mesma rede Wi-Fi.

## Pré-requisitos

- JDK 21
- Android Studio (com o Android SDK 36)
- Um projeto no [Supabase](https://supabase.com)
- Uma chave da API da [OpenAI](https://platform.openai.com)

## 1. Servidor

1. Copie `server/.env.example` para `server/.env` (o `.env` fica fora do Git).
2. No Supabase, abra **Project Settings → Database → Connection string → JDBC** e preencha:
   - `DB_URL`: a URL JDBC do **Session pooler**, sem usuário e senha
     (`jdbc:postgresql://aws-0-<região>.pooler.supabase.com:5432/postgres?sslmode=require`).
     A conexão direta (`db.<id do projeto>.supabase.co`) só funciona em redes com IPv6.
   - `DB_USER`: `postgres.<id do projeto>`.
   - `DB_PASSWORD`: a senha do banco (se não souber, use **Reset database password**).
3. Suba o servidor:

   ```powershell
   cd server
   .\mvnw.cmd spring-boot:run
   ```

   O `.env` é lido da pasta em que o servidor é iniciado. Rode sempre de dentro de
   `server/` (no IntelliJ, configure o *Working directory* como `server`).
   Na primeira execução, o Flyway cria as tabelas no schema `public`.
4. Confira em <http://localhost:8080/actuator/health>: a resposta deve ser `{"status":"UP"}`, com o banco em `components.db`.

Os erros da API seguem o formato `ProblemDetail` (RFC 7807), com a mensagem em português
no campo `detail`.

## 2. Login com Google

O app entra com a conta Google. O servidor troca o token do Google no Supabase Auth e
valida o JWT do Supabase em todas as rotas, exceto `/actuator/health` e `/auth/google`.

1. No [Google Cloud Console](https://console.cloud.google.com), configure a tela de
   consentimento OAuth (tipo *Externo*, com o seu e-mail como usuário de teste) e crie dois
   IDs de cliente OAuth:
   - **Aplicativo da Web**: guarde o *Client ID* e o *Client secret*.
   - **Android**: pacote `br.com.curriculostar.app` e o SHA-1 da sua chave de debug
     (`keytool -J-Duser.language=en -list -v -keystore %USERPROFILE%\.android\debug.keystore -storepass android`).
2. No Supabase, em **Authentication → Sign In / Providers → Google**, ative o provedor e cole
   o *Client ID* e o *Client secret* do cliente Web. Em **Authentication → JWT**, use
   `604800` (1 semana) como validade do access token.
3. No `server/.env`, preencha `SUPABASE_URL` (`https://<id do projeto>.supabase.co`) e
   `SUPABASE_PUBLISHABLE_KEY` (Project Settings → API Keys).
4. No `mobile/local.properties`, informe o Client ID **Web** (não é segredo, mas fica fora do Git):

   ```properties
   google.webClientId=<client id web>.apps.googleusercontent.com
   ```

O login precisa de um Google Play Services atualizado. Emuladores antigos (ex.: Android 10
sem atualizações) não funcionam; use um celular ou um emulador recente com Google Play.

## 3. IA (OpenAI)

A melhoria das experiências no formato STAR, a análise ATS e a compatibilidade com vagas
usam a API da OpenAI, com o modelo **GPT-6 Luna**. Cada pessoa que roda o servidor usa a
própria chave; cada análise custa uma fração de centavo.

1. Entre em [platform.openai.com](https://platform.openai.com) e, em **Settings → Billing**,
   adicione créditos (a API é pré-paga e separada da assinatura do ChatGPT). Deixe a recarga
   automática desligada.
2. Em **Settings → Limits**, defina um limite mensal de gasto (por exemplo, US$ 5).
3. Em **API keys → Create new secret key**, crie a chave e copie na hora (ela só aparece uma vez).
4. No `server/.env`, preencha `AI_API_KEY` com a chave. `AI_BASE_URL` e `AI_MODEL` já vêm
   com o endereço da OpenAI e o `gpt-6-luna`.

A chave nunca vai para o Git nem para os logs. Sem `AI_API_KEY`, o servidor sobe e o resto do
app funciona; só as funções de IA avisam "A IA não está configurada neste servidor.".

## 4. Busca de vagas (JSearch)

A busca de vagas usa a [JSearch](https://rapidapi.com/letscrape-6bRBa3QguO5/api/jsearch), pela
RapidAPI, com vagas do Brasil publicadas no último mês.

1. Crie uma conta na [RapidAPI](https://rapidapi.com) e assine o plano gratuito (Basic) da JSearch.
2. Copie a sua chave (`X-RapidAPI-Key`), que aparece nos exemplos de chamada da página da JSearch.
3. No `server/.env`, preencha `JSEARCH_API_KEY` com a chave.

Sem a chave, ou com a JSearch fora do ar, o app mostra as vagas já gravadas com o aviso de
desatualizado.

## 5. App

Abra a pasta `mobile/` no Android Studio e rode no emulador ou no celular.

- **Emulador:** funciona sem configuração. O app acessa o PC por `http://10.0.2.2:8080/`.
- **Celular:** o celular precisa estar na mesma rede Wi-Fi do PC. Crie ou edite
  `mobile/local.properties` (fora do Git) com o IP do PC:

  ```properties
  server.url=http://192.168.0.10:8080/
  ```

  Para descobrir o IP do PC, rode `ipconfig` e procure o "Endereço IPv4" do Wi-Fi. O
  Firewall do Windows precisa permitir conexões na porta 8080.
- **Celular pelo cabo USB:** sem depender da rede, rode `adb reverse tcp:8080 tcp:8080` e use
  `server.url=http://localhost:8080/`.

O app só aceita HTTP sem criptografia para o emulador, `localhost` e o endereço configurado
em `server.url`.

Para rodar os testes pela linha de comando:

```powershell
cd mobile
.\gradlew.bat testDebugUnitTest
```

> Clone o projeto num caminho sem acento (ex.: `C:\dev\curriculo-star`). No Windows, o
> Android Gradle Plugin e o executor de testes do Android não funcionam em caminhos com acento.
