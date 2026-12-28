# BuildBuddy AI

Minecraft **1.21.1 + NeoForge 21.1.x** companion mod, designed for **Create 6.0.10**.

## Implemented in this milestone

- Press **B** to open the in-game BuildBuddy window.
- Six GUI sections: Chat, Builds, Trains, Factories, Materials, and Settings.
- Chat requests travel from the Minecraft client to the integrated/dedicated server.
- The server calls the TitusSMP Cloudflare Worker and returns the AI response to the player.
- The Cloudflare API key is read only by the server process; it is not shipped in the client mod.
- The AI is instructed to propose plans, not pretend it has changed the world.

## Configure the server-side AI connection

The deployed Worker URL is:

`https://buildbuddy-ai.titusf2014.workers.dev`

Set these environment variables on the Minecraft server before starting it:

- `BUILDBUDDY_WORKER_URL=https://buildbuddy-ai.titusf2014.workers.dev`
- `BUILDBUDDY_API_KEY=<the same secret configured on the Cloudflare Worker>`

For a Windows PowerShell server session:

```powershell
$env:BUILDBUDDY_WORKER_URL = "https://buildbuddy-ai.titusf2014.workers.dev"
$env:BUILDBUDDY_API_KEY = "YOUR_WORKER_SECRET"
java -Xms4G -Xmx6G -jar neoforge-server.jar nogui
```

For Linux:

```bash
export BUILDBUDDY_WORKER_URL="https://buildbuddy-ai.titusf2014.workers.dev"
export BUILDBUDDY_API_KEY="YOUR_WORKER_SECRET"
java -Xms4G -Xmx6G -jar neoforge-server.jar nogui
```

Configure the Worker secret once from the Cloudflare Worker directory:

```bash
npx wrangler secret put BUILDBUDDY_API_KEY
```

Use the same value for the Minecraft server environment variable. Never put the secret in Git, the mod JAR, or a client-side config. Single-player worlds run an integrated server, so the key must be present in the environment of the Minecraft launcher process too.

## Requirements

- Minecraft Java Edition 1.21.1
- NeoForge 21.1.x
- Create 6.0.10 for Minecraft 1.21.1
- Java 21

## Build

The GitHub Actions workflow builds with Java 21 and Gradle 8.14. Download the JAR from the successful run's **Artifacts** section. The output is in `build/libs/`.

## Roadmap / not yet implemented

This repository is an active prototype, not yet a finished autonomous builder. The GUI's Builds, Trains, Factories, and Materials pages are currently project entry points. Automatic block placement, preview/approval execution, a persistent helper NPC, following/staying behavior, Create machine control, and actual train/track construction still need their world-interaction systems and safety/permission checks. Do not assume that an AI chat response has built anything.
