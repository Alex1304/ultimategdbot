---
name: ultimategdbot
description: Navigate UltimateGDBot, its modules, build, and runtime. Use when working anywhere in this repo, before compiling, testing, or choosing a package.
---

# UltimateGDBot

Discord bot for Geometry Dash. Maven multi-module project. The compiler release is Java 17 (`java.version` in the parent POM). I/O is Project Reactor.

## Modules

- `app/` — business logic, commands, services, database entities. Package root: `ultimategdbot`.
- `launcher/` — CLI that starts the bot as a subprocess.
- `delivery/` — jlink image and distribution zips.

## Build

```bash
mvn clean package
mvn clean package -Djlink.jdk="/path/to/jdk"
mvn test -pl app
mvn generate-sources
```

`./release.sh <release-version> <next-snapshot-version>` sets the version, builds, deploys, and bumps the next snapshot. Do not run it unless asked.

## Stack

- Botrino for Discord4J, RDI, slash commands, and lifecycle. Inject `GatewayDiscordClient`. Call interaction methods on `ctx.event()`.
- JDash for the Geometry Dash API (`jdash-events`, `jdash-graphics`).
- MongoDB through Immutables Criteria. Generated sources land in `target/generated-sources/`. Do not edit `Immutable*`, `*Criteria`, or `*Repository`.
- i18n: `Strings.GENERAL` (`GeneralStrings`) and `Strings.GD` (`GDStrings`). English is the default bundle. Translations: cs, de, es, fr, it, ko, pl, pt, ru, tr. Crowdin uses `crowdin.yml`.

JDash and Botrino are separate repositories. Do not modify them unless the user asks. A Discord4J checkout is not part of this bot. Do not explore it unless the user asks.

## Packages under `app/src/main/java/ultimategdbot/`

- `command/` — slash commands. Follow `ugdb-commands`.
- `component/` — Components V2 visuals. Follow `ugdb-components`.
- `service/` — business logic. Follow `ugdb-services`.
- `database/` — MongoDB entities and DAOs. Follow `ugdb-database`.
- `config/` — `UltimateGDBotConfig` and `MongoDBConfig`.
- `event/` — GD event polling, channel subscriptions, crosspost queue.
- `framework/` — `UltimateGDBotExtension`, login, error handler.
- `util/` — static helpers. Follow `ugdb-util`.
- `exception/` — domain exceptions.

Reactor rules that apply to every Java file are in `ugdb-reactive`. Tests are in `ugdb-testing`.

## Runtime

1. `Launcher.java` starts the bot subprocess with the module classpath.
2. `Main.java` sets `Locale.ENGLISH`, configures Reactor error hooks, and calls `Botrino.run()`.
3. `UltimateGDBotExtension` registers services that cannot be scanned and joins the runtime.
4. `GDEventService` polls the GD API. Events go through `GDEventSubscriber` to subscribed channels. Crossposts use `CrosspostQueue`.

## Configuration

The template is `app/src/main/external-resources/config.json`, with `${placeholder}` secrets.

- `bot.token`
- `mongodb` — connection string and database name
- `ultimategdbot.gd.client` — GD API credentials, cache TTL, rate limits
- `ultimategdbot.gd.events` — polling interval, channel ids, crosspost flag

## Documentation

User documentation in this repo is `README.md`: the feature list, the about section, and the link to self-hosting. Update the feature list when a user-facing capability is added, removed, or renamed. Do not add a command reference, a `docs/` directory, or Javadoc. This repository does not keep them.

Self-hosting is the GitHub wiki page [Self-hosting guide](https://github.com/Alex1304/ultimategdbot/wiki/Self-hosting-guide). The file is `Self-hosting-guide.md` in the `ultimategdbot.wiki` repository, not in this one. It describes prerequisites, `config.json`, announcement channels, the GDPS `host`, and how to launch. Do not copy it into this repo. A change that makes that page wrong is reported, not edited here, unless the user asked to edit the wiki.
