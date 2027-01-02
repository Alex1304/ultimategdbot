# Docker

The published image is `ghcr.io/alex1304/ultimategdbot`. Use the `:latest` tag unless you pin a version. Config files are not copied into the image.

## Mount

The image sets `BOTRINO_MOUNT=/data` and `VOLUME /data`. Bind-mount a host directory that already contains `config.json`, `logback.xml`, and optionally `jvmArgs.txt` onto `/data`. The launcher reads those files from the mount and keeps the jlinked modules under the image's Java home.

Set `mongodb.connection_string` in `config.json` to `mongodb://mongo:27017`. Do not run a host MongoDB for this path; Compose starts MongoDB on the same network as the bot.

## Compose

Copy `docker-compose.template.yml` from this repository to `docker-compose.yml` in the directory where you run Compose. Edit the host path mounted at `/data` so it points at your config directory.

```sh
docker compose up
```

Compose pulls the published image. It starts official MongoDB with no authentication and no published ports, plus the bot in the foreground with `--batch-mode`. Do not run the bot with `--detached` under Compose.

The zip path still uses a MongoDB server you install yourself, as described in [Self-hosting-guide](Self-hosting-guide.md).
