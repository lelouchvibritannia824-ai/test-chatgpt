# Universal Phone — original client-side Fabric prototype

This is a clean-room starter project. It does **not** contain HandyPhone code, assets, or decompiled classes.

## What this prototype provides
- A client-only Fabric mod for Minecraft 1.21.11 / Java 21.
- `/phone` opens a simple phone screen.
- A WebSocket client connects to an independent backend, so the Minecraft server does not need the mod.
- Direct text messaging by account name through the backend.
- Backend registration/login is intentionally minimal for local testing only.

## Important limits
This is a working prototype architecture, **not** a finished replacement for HandyPhone:
- Voice/video calls need WebRTC media transport (and usually a TURN server). This starter only includes a signaling-ready backend shape; it does not transmit call media.
- Photos, contact sync, moderation, secure account recovery, and production-grade authentication are not implemented.
- Both players need this client mod and accounts on the same backend.
- A public hosted backend is not included. Run your own backend or deploy it somewhere you control.

## Build the mod
Install Java 21 and Gradle 8.14+.
From this directory:
```sh
gradle build
```
The mod JAR will be in `mod/build/libs/`.

The Gradle build uses Fabric Loom and downloads dependencies on first build.

## Run the backend
Install Node.js 20+:
```sh
cd backend
npm install
npm start
```
By default it listens on `ws://localhost:8787`.

## Configure the mod
Edit `mod/src/main/java/dev/universalphone/PhoneClient.java` and change `DEFAULT_SERVER`.
For remote use, use a `wss://` URL behind HTTPS/TLS. Do not expose a plain `ws://` server to the public internet.

## Local test
1. Start the backend.
2. Build and install the mod in two separate Minecraft clients.
3. Set both clients to the same backend URL.
4. Join any Minecraft server (or singleplayer).
5. Run `/phone connect alice password123` and `/phone connect bob password123`.
6. Use `/phone send bob hello` from Alice.
7. Use `/phone inbox` to view messages.

This prototype is deliberately small so it can be audited and extended without modifying another author's proprietary mod.
