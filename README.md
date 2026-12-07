# Currículo Star

App Android que ajuda quem está começando a montar o currículo no formato **STAR**
(Situação, Tarefa, Ação, Resultado), com uma IA local que dá nota, reescreve experiências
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

## 3. IA local (Ollama)

A melhoria das experiências no formato STAR usa uma IA que roda no próprio PC, pelo
[Ollama](https://ollama.com), com o modelo **Qwen3 8B** (cerca de 5 GB; funciona bem numa
GPU com 8 GB ou mais).

1. Instale o Ollama ([ollama.com/download](https://ollama.com/download) ou
   `winget install --id Ollama.Ollama -e`). Ele fica rodando em segundo plano em
   `http://localhost:11434`.
2. Baixe o modelo:

   ```powershell
   ollama pull qwen3:8b
   ```

3. Confira: `ollama run qwen3:8b "Responda só: ok"`.

Se o Ollama estiver em outro endereço, ajuste `OLLAMA_URL` no `server/.env`. Com o Ollama
fechado, o app continua funcionando e a melhoria termina com o aviso "A IA local não está
respondendo".

## 4. App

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
