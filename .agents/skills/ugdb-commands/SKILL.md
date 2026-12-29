---
name: ugdb-commands
description: Add or change an UltimateGDBot slash command. Use when editing ultimategdbot.command, or when the user asks for a new Discord command.
---

# UltimateGDBot commands

Commands live in `app/src/main/java/ultimategdbot/command/`. Botrino discovers `@RdiService` listeners. There is no manual registration list.

If the user did not give the command name, the description, the options, or the services to inject, ask for those. Do not invent them. A subcommand list is required only when the command has subcommands.

## Simple command

`@RdiService`, `@ChatInputCommand`, `public final class`, implements one listener. Class name is the PascalCase command name plus `Command`.

```java
@RdiService
@ChatInputCommand(name = "foo", description = "Does foo.")
public final class FooCommand implements ChatInputInteractionListener {

    private final ChatInputCommandGrammar<Options> grammar = ChatInputCommandGrammar.of(Options.class);

    @RdiFactory
    public FooCommand(/* deps */) { }
}
```

`run` returns `Publisher<?>`.

Chat input starts with `ctx.event().deferReply()`, then `grammar.resolve(ctx.event())`. Send with `ctx.event().createFollowup(...)`, not `reply`.

A user command defers ephemeral: `ctx.event().deferReply().withEphemeral(true)`.

## Subcommands

The outer class has `@ChatInputCommand` and no `@RdiService`. It does not implement the listener. Each subcommand is a `@RdiService public static final class` with its own `@RdiFactory` constructor.

## Options

A `private record` inside the command. Each component is annotated with `@ChatInputCommandGrammar.Option` (`type`, `name`, `description`, `required`). Override `options()` with `grammar.toOptions()`.

An optional numeric or boolean option uses the boxed type.

## Errors, cooldown, i18n

- User-facing failure: `InteractionFailedException`.
- Transient failure the user can retry: `RetryableInteractionException`.
- Do not throw a generic `RuntimeException` for a user error.

A command that calls the GD API through JDash always has a cooldown: inject `GDCommandCooldown` and override `cooldown()` with `commandCooldown.get()`. A command that does not call the GD API may still have one. That depends on the command. Do not add a cooldown by default, and do not treat its absence as a rule.

User-facing text goes through `ctx.translate(Strings.GD, "key")` or `ctx.translate(Strings.GENERAL, "key")`. No hardcoded user-facing strings. Add new keys to `app/src/main/resources/GDStrings.properties` or `GeneralStrings.properties`.

## Components inside a command

- Custom ids come from `UUID.randomUUID().toString()`.
- Wait with `ctx.awaitButtonClick(id)` or `ctx.awaitSelectMenuItems(id)`.
- Apply `.timeout(ctx.getAwaitComponentTimeout())` on that await.
- On success and on timeout, delete the followup: `.then(ctx.event().deleteFollowup(messageId)).onErrorResume(Interactions.deleteFollowupAndPropagate(ctx, messageId))`. `messageId` is a `Snowflake`.

## Documentation

A user-facing command that is added, removed, or renamed updates the feature list in `README.md`. There is no per-command page. New string keys still go in the properties files above. The self-hosting wiki named in `ultimategdbot` is outside this repo.
