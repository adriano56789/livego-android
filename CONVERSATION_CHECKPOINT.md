## Objective
- Aplicar 7 remediações de threat-model ao `livego.backend` (Kotlin), deployar no VPS e manter o estado dos repositórios limpo.

## Requirements
- JWTs: tokens de sessão não expiram (regra do dono); tokens de mídia (`stream:play`) mantêm TTL curto (90s).
- Atualizações de saldo no MongoDB devem ser atômicas (evitar corrida em diamantes/presentes/saques).
- Uploads de mídia exigem validação de magic bytes; erros globais não vazam detalhes internos.
- Middleware de admin para operações sensíveis.
- Padrão de erro: HTTP 200 com `{success:false, error, data:null}` (mantido).

## Decisions
- Backend fonte: `../livego.backend` (VPS: `/app/livego-backend-kotlin`, SEM `.git` — deploy por tarball).
- VPS: `2.25.192.154`, SSH key `~/.ssh/bolt_mongo` (root), fuso UTC.
- Deploy do backend: `./gradlew shadowJar` + `node scripts/deploy-vps-jar.cjs`
  (sobe fonte + `dist-jar/livego-backend.jar`, rebuild do serviço `backend` no compose principal, porta 3000, container `app-backend`).
- SRS: imagem `livego-srs:local` buildada de `docker/srs-runtime` + bind de `srs/trunk`; fix de SSRC (`getpid()*1000003`) já compilado no VPS.
- Tokens de sessão sem `exp` são ignorados pelo verify; `Jwt.decode()` NUNCA pode ser usado para decidir autenticação.

## Work State
### Completed
- **Commit `9aba3822` (livego-android)**: keystore só via env vars, tarefa `clean`, `.gitignore` com `*.tmp`, doc `srs-unity/SRS_WEBRTC_URLS.md`. Push para `origin/main`.
- **Análise do VPS (somente leitura)**: fonte do backend idêntica ao HEAD local (753 arquivos `.kt`); jar em execução = `dist-jar/livego-backend.jar` (md5 confere, contém `rtcRoom`/`sfu.livego.lat`/`turnCredentialsEndpoint`); SRS 8.0.3 com fix de SSRC (binário de 19/12 04:24); rotas WHIP/WHEP OK; logs sem erros; recursos OK.
- **Script `deploy-vps-jar.cjs` corrigido**: aponta para compose principal (`docker compose build/up backend`), container `app-backend`, porta 3000, smoke test `/api/pandablue/status`, backup do jar em `/root/jar-backup/` ANTES do overwrite. `node --check` OK.
- **7 remediações aplicadas e compiladas** (`compileKotlin` + `shadowJar` BUILD SUCCESSFUL):
  1. JWT: removido fallback `?: Jwt.decode(rawToken)` em `AuthRoutes /refresh` (aceitava token forjado sem assinatura → takeover). TTLs já corretos em `Jwt.kt`.
  2. Atomicidade: saque em `WalletRoutes` virou `updateOne` condicional (`earnings >= amount` + `$inc`) com aborte se `matchedCount == 0`.
  3. Atomicidade: presente em `LiveSocketHandlers` — débito condicionado a `diamonds >= totalValue`; saldo insuficiente → evento `gift_failed`, sem crédito ao host e sem `live_gift_received`.
  4. Admin: novo `protectAdmin()` em `Auth.kt`; intercept em `Application.kt` para `/api/admin/*` (auth; `withdraw`/`withdrawal-method` exigem papel admin; OPTIONS isento); `POST /api/wallet/gifts/sync-all` exige admin.
  5. Magic bytes: `hasValidMagicBytes()` em `FileUpload.kt` aplicado em `UploadRoutes.isImage` e `ImageUploadRoutes.contentTypeIs` (jpeg/png/gif/webp/bmp/mp4; `image/*` sem regra é rejeitado).
  6. `ErrorHandler` não expõe mais `err.message` ao cliente (log mantido).
  7. Logging auditado: nenhum valor de token/senha/segredo em logs (só presença/contagens).

### Active
- (nada em execução — deploy concluído e verificado)

### Incidência (resolvida)
- O `tar` do deploy sobrescreveu `.env` e `docker-compose.yml` da VPS (versões locais de dev): backend entrou em crash loop apontando Mongo para `127.0.0.1`.
- **Recuperado** com backups do próprio VPS: `.env` de `/root/backups/livego-srs-canonical-20261218/` e compose de `/root/docker-compose.yml.bak-2354.yml`. Subido só com `docker compose up -d --no-deps backend` (mesmo container, 11 containers = nada criado).
- **Causa raiz corrigida** no `deploy-vps-jar.cjs`: backup pré-extract + `--exclude` de `.env` e `docker-compose.yml`.

### Blocked
- (none)

## Next Move
1. Push dos commits pendentes: `livego-android` (já em origin/main) e `../livego.backend` (main à frente de origin/master — verificar remote).
2. Testar no app: login, presente com saldo baixo (espera `gift_failed`), saque e upload de avatar.
3. Pendências conhecidas: `wallet/user/data/{id}` sem auth, backups acumulados no VPS, `deploy-vps.cjs` antigo obsoleto.

## Relevant Files
- `../livego.backend/src/main/kotlin/livego/routes/AuthRoutes.kt`: `/refresh` (JWT).
- `../livego.backend/src/main/kotlin/livego/middleware/Auth.kt`: `protect()` + novo `protectAdmin()`.
- `../livego.backend/src/main/kotlin/livego/middleware/ErrorHandler.kt`: erro global.
- `../livego.backend/src/main/kotlin/livego/Application.kt`: intercepts de auth (`/api/api`, `/api/admin`).
- `../livego.backend/src/main/kotlin/livego/routes/WalletRoutes.kt`: saque atômico + sync-all admin.
- `../livego.backend/src/main/kotlin/livego/socket/LiveSocketHandlers.kt`: guard de saldo em `send_gift`.
- `../livego.backend/src/main/kotlin/livego/utils/FileUpload.kt`: magic bytes.
- `../livego.backend/scripts/deploy-vps-jar.cjs`: script de deploy corrigido.

## Important Context
- Workspace: `C:\Users\adria\OneDrive\Documentos\Área de Trabalho\livego-android`.
- Backend: `../livego.backend` (commits locais à frente de `origin/master` — verificar push).
- VPS sem git: comparar versões por hash de arquivos (`tar` + `Get-FileHash`).
- Pendências conhecidas (não bloqueantes): `wallet/user/data/{id}` sem auth (app não usa; web pode), rotas `sync/{userId}` e `validate` sem auth, jars/backups acumulados no VPS, `deploy-vps.cjs` antigo (porta 3001) obsoleto.
