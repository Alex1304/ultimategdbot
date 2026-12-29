---
name: ugdb-util
description: Add a shared static helper in UltimateGDBot. Use when editing ultimategdbot.util, or when a pure function is needed by more than one command or service.
---

# UltimateGDBot util

`ultimategdbot.util` holds reusable static helpers: formatting, interaction rows, and other pure functions. There is no fixed class shape beyond the rules below.

- Only `static` methods, plus a private constructor. Nothing is instantiated.
- No `@RdiService` and no `@RdiFactory`. These classes are not in the container.
- A helper that returns `Mono` or `Flux` belongs here when more than one command or service needs it.

`ComponentsV2Composer` and `Interactions` live in this package. Their contracts are in `ugdb-components`.
