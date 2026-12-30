# TickingServer

Fabric mod for Minecraft **26.2** that stops slow clients (e.g. large resource-pack
downloads) from being disconnected by vanilla's ~30 s timeouts. Server-side required;
installing on the client is optional (unmodded clients work).

Ported in spirit from TimeOutOut (MIT, Copyright (c) 2021 Potatoboy — see `LICENSE`)
and TimeOutOut (Continued), but written fresh for 26.2 because the Continued mod
changes the 15 s keep-alive *interval* (Trap 1 in `plan.md`) and sends no heartbeat
while a keep-alive is pending (Trap 2), so the client's own read timeout still fires.

## Install

Drop `build/libs/TickingServer-1.0.0+26.2.jar` into the server's `mods/` folder.
Requires Fabric Loader ≥ 0.20.0, Minecraft ~26.2, Java ≥ 25. No Fabric API needed.

## Config

`config/tickingserver.json`, created with defaults on first run:

```json
{
  "keepAliveTimeoutSeconds": 120,
  "readTimeoutSeconds": 120,
  "loginTimeoutSeconds": 120
}
```

Each value is clamped to 30–600 (warning logged). Hot-reloaded: a watcher thread
checks the file every 2 s and swaps in new values without a restart; invalid JSON
keeps the last good config. Keep-alive/login changes apply immediately; read-timeout
changes apply to new connections (Netty handlers are per-channel).

## How it works (verified against 26.2 bytecode)

- **Keep-alive:** at the head of `ServerCommonPacketListenerImpl.keepConnectionAlive`,
  while a keep-alive is pending and younger than `keepAliveTimeoutSeconds`, send a
  `ClientboundPingPacket` heartbeat every 15 s and cancel vanilla (which would
  otherwise kick at 15 s). `handlePong` is a no-op in vanilla, so pings are safe.
  Past the timeout, vanilla runs and disconnects as usual.
- **Read timeout:** the `30` passed to `ReadTimeoutHandler` in both
  `Connection$1` (client) and `ServerConnectionListener$1` (server) is replaced.
- **Login timeout:** the `600` ticks in `ServerLoginPacketListenerImpl.tick` becomes
  `loginTimeoutSeconds × 20`.

The keep-alive decision lives in plain `KeepAliveLogic` (no Minecraft imports) and is unit-tested.

## Supported versions

Minecraft **26.2** only (this release). Other versions are not listed because they
have not been boot-tested yet. Server-side required, client optional (unmodded
clients work; installing the jar on the client also extends its read timeout).

> Disclosure: the code in this repository was written with AI assistance.

## Build

```bash
./gradlew test build   # needs Java 25+; gradle.properties caps heap at 1.4 GB, no daemon
```

## Test report

| Case | Result |
|---|---|
| Unit: under/at/over timeout, ping every 15 s, suppress between pings, clamping, bad JSON | Pass (6 tests) |
| Dedicated server boots on port 25566 with mod, mixins apply, default config written | Pass |
| Config edited while running (keepAlive 60→61) | Pass — reloaded live, no restart |
| Client delayed 45 s / 90 s during pack load (test client mod) | **Not run** — needs a client; follow-up |
| Client delayed 150 s kicked; killed client removed cleanly | **Not run** — needs a client; follow-up |
| Normal join + 10 min play | **Not run** by agent — needs a client; follow-up |
| Real server + real resource pack (user's own machine) | ✅ User-reported working (Dec 2026) |

Notes: `genSources` failed in this environment (corrupt decompile cache zip), so
26.2 targets were verified with `javap` on the Loom-cached `minecraft-merged.jar`
instead. A proxy/host (Velocity, BungeeCord, hosting panel, etc.) in front of the server may have
its own timeouts this mod cannot change. Also check your pack is under the client's
maximum server-pack size — oversized packs fail regardless of timeouts.
