## Objective
- Apply 7 threat-model remediations to `livego.backend` Kotlin source (JWT hardening, MongoDB atomicity for wallet/gift operations, admin middleware, magic-byte validation, global error handling, immutable logging) and deploy to VPS.

## Requirements
- JWTs: Session tokens non-expiring per owner requirement; media tokens (`stream:play`) keep short TTL (90s).
- MongoDB wallet balance updates must be atomic to prevent race conditions during concurrent diamond/gift processing.
- Media uploads require magic-byte validation and global error annotations.
- Admin role middleware for sensitive operations.
- Error handling standard: HTTP 200 with `{success:false, error, data:null}` format.
- No code changes committed yet; modifications pending.

## Decisions
- Backend source located in sibling directory `../livego.backend`.
- VPS deployment target: `2.25.192.154`.
- Deployment command: `git pull && docker compose down && docker compose up -d --build app-backend-kotlin`.
- Session tokens require non-expiring validation per owner rules; `stream:play` scoped tokens retain 90s expiration.

## Work State
### Completed
- STRIDE threat-model analysis identifying 7 high-risk vulnerabilities and remediation patterns.
- Confirmed backend source structure and target files across `Jwt.kt`, `Application.kt`, `FfmpegWorker.kt`, `WalletRoutes.kt`, `LiveSocketHandlers.kt`, `Auth.kt`, `ErrorHandler.kt`, `docker-compose.yml`.
- Reviewed `ErrorHandler.kt` (HTTP 200 with `{success:false, error, data:null}`) and `FfmpegWorker.kt` (upload handling).
- Explored `Jwt.kt`, `Application.kt`, `WalletRoutes.kt`, `Auth.kt`, `LiveSocketHandlers.kt`, `ErrorHandler.kt` to understand current implementations.

### Active
- Preparing code modifications for JWT logic, admin middleware, magic-byte checking, and atomic wallet updates.

### Blocked
- (none)

## Next Move
1. Apply JWT validation/generation hardening in `../livego.backend/src/main/kotlin/livego/utils/Jwt.kt` (session tokens ignore `exp`; media tokens preserve 90s `exp`).
2. Add admin middleware in `Application.kt` and install global error handling.
3. Implement magic-byte validation in `FfmpegWorker.kt` for media uploads.
4. Refactor wallet operations in `WalletRoutes.kt` and `LiveSocketHandlers.kt` for MongoDB atomicity.
5. Rebuild Docker image, test locally, and deploy to VPS (`2.25.192.154`).

## Relevant Files
- `../livego.backend/src/main/kotlin/livego/Application.kt`: Entry point, middleware configuration, and admin route mounting.
- `../livego.backend/src/main/kotlin/livego/utils/Jwt.kt`: JWT generation and validation logic.
- `../livego.backend/src/main/kotlin/livego/worker/FfmpegWorker.kt`: Media processing and upload endpoint needing magic-byte verification.
- `../livego.backend/src/main/kotlin/livego/routes/WalletRoutes.kt`: Wallet/balance operations (withdraw, gifts, sync) needing atomic updates.
- `../livego.backend/src/main/kotlin/livego/socket/LiveSocketHandlers.kt`: Real-time gift/diamond processing logic using `$inc`.
- `../livego.backend/src/main/kotlin/livego/middleware/Auth.kt`: Bearer authentication middleware (`protect()`).
- `../livego.backend/src/main/kotlin/livego/middleware/ErrorHandler.kt`: Global exception handling logic.
- `../livego.backend/docker-compose.yml`: Container orchestration and deployment setup.

## Important Context
- Workspace root: `C:\Users\adria\OneDrive\Documentos\Área de Trabalho\livego-android`.
- Backend source root: sibling directory `../livego.backend`.
- Git status shows only config/deploy file changes (`.env.example`, `docker-compose.vps-kotlin.yml`, `scripts/deploy-vps-jar.cjs`), no source code modifications yet.