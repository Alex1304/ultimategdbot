# Docker

The `delivery` module has two Maven profiles:

* `zip` (active by default) — `mvn package` still builds a zip under `delivery/target/`.
* `docker` — `mvn package -Pdocker` links the runtime inside `debian:stable-slim` and tags a local image `ultimategdbot-delivery:<version>`. Config files are not copied into the image.

Use `-Pzip,docker` when you want both artifacts from one build.

## Mount

The image sets `BOTRINO_MOUNT=/data` and `VOLUME /data`. Bind-mount a host directory that already contains `config.json`, `logback.xml`, and optionally `jvmArgs.txt` onto `/data`. The launcher reads those files from the mount and keeps the jlinked modules under the image's Java home.

For Compose, that host directory is `/var/botrino/ultimategdbot-dev`.

Set `mongodb.connection_string` in `config.json` to `mongodb://mongo:27017`. Do not run a host MongoDB for this path; Compose starts MongoDB on the same network as the bot.

## Compose

From the repository root, after building the image:

```sh
docker compose up
```

The Compose file starts official MongoDB with no authentication and no published ports, plus the bot image in the foreground with `--batch-mode`. Do not run the bot with `--detached` under Compose.

The zip path still uses a MongoDB server you install yourself, as described in [Self-hosting-guide](Self-hosting-guide.md).
