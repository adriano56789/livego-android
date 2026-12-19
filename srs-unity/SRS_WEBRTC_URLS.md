# SRS Unity e WebRTC — URLs do SFU

Este arquivo registra as URLs de WebRTC usadas pela sala de transmissão, pela sala PK e pela sala de voz, com base na documentação do SRS.

## Documentação consultada no SRS

- WHIP (publicar): `http(s)://host:1985/rtc/v1/whip/?app=<app>&stream=<stream>`
- WHEP (reproduzir): `http(s)://host:1985/rtc/v1/whep/?app=<app>&stream=<stream>`
- WebRTC sobre TCP (quando UDP não funciona): `SRS_RTC_SERVER_PROTOCOL=tcp`
- TURN: o SRS não usa TURN; a mídia passa pelo UDP 8000 ou pelo TCP 8000.
- `candidate` precisa ser o IP público do servidor. Se estiver errado, a conexão cai.
- Se estiver atrás de proxy, use `?eip=<ip:porta>` na URL para forçar o candidato.

Fonte: `https://ossrs.io/lts/en-us/docs/v5/doc/webrtc` e `conf/full.conf` do SRS.

## URLs ativas

| Sala | Publicar (WHIP) | Reproduzir (WHEP) |
|---|---|---|
| Sala de transmissão | `https://sfu.livego.lat/rtc/v1/whip/?app=live&stream=<streamId>` | `https://sfu.livego.lat/rtc/v1/whep/?app=live&stream=<streamId>` |
| Sala PK | idem, com o streamId da sala PK | idem |
| Sala de voz | idem (áudio, sem vídeo) | idem |

O host público é `sfu.livego.lat`, termina SSL no Nginx, que repassa para o SRS na porta 1985.
O host interno do container é `srs`; não use `webrtc://` no Unity.

## O que o backend devolve

- `POST /api/api/stream/rtc-room` com `{ "userId": "...", "streamId": "..." }` devolve:
  - `whip` e `whep` (URLs WHIP/WHEP daquela sala)
  - `iceServers` com STUN público + TURN com credencial temporária
  - `turnCredentialsEndpoint` para pedir nova credencial TURN
- `POST /api/api/stream/urls` devolve `urls.whip` e `urls.whep` para a stream.
- O `Streamer` e o `LiveCard` passam a guardar `whipUrl` e `whepUrl`.

## Unity (srs-unity)

Os três samples (`SrsPublisher`, `SrsStreamer`, `SrsPlayer`) agora usam:

- publicar: `https://sfu.livego.lat/rtc/v1/whip/?app=live&stream=livestream`
- reproduzir: `https://sfu.livego.lat/rtc/v1/whep/?app=live&stream=livestream`

E aceitam TURN manual (`turnUrl`, `turnUsername`, `turnCredential`). Se ficar vazio,
o Unity usa só STUN público. O backend não chama TURN automaticamente no Unity;
a obtenção de credencial TURN continua via `/api/api/turn/credentials`.

## Correção no SRS: SSRC duplicado

`SrsRtcSSRCGenerator::generate_ssrc()` semeava o contador com
`getpid() * 10000 + getpid() * 100 + getpid()`. Com esse semente, os SSRCs
gerados para as faixas do source podiam cair na mesma faixa do contador, e o
segundo publicador ou o player falhava com `5029 RtcSsrcDuplicated`.

Agora o semente é `getpid() * 1000003`, então o contador começa muito acima
dos SSRCs do source e nunca se repete dentro do processo.

Para aplicar, precisa recompilar o SRS e trocar a imagem/processo. O VPS usa a
imagem `ossrs/srs:5`, então o ajuste exige uma imagem própria do SRS.

## TURN

O Coturn já está no stack (`coturn/docker/coturn/turnserver.conf`, porta 3478).
As credenciais temporárias são HMAC-SHA1 com o `static-auth-secret`, válidas
por 5 minutos. O Unity precisa receber essas credenciais para usar TURN;
só STUN público não passa em redes com UDP bloqueado.