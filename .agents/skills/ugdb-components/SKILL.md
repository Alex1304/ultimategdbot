---
name: ugdb-components
description: Build UltimateGDBot Discord Components V2 messages. Use when editing ultimategdbot.component or ComponentsV2Composer, or when a command should render a component message.
---

# UltimateGDBot components

New command output uses Discord Components V2, not embeds. The types live in `ultimategdbot.component`. The composer is `ultimategdbot.util.ComponentsV2Composer`, not a Botrino class.

## CustomMessageComponent

```java
public record FooComponent(InteractionContext ctx /*, other data */) implements CustomMessageComponent {

    @Override
    public TopLevelMessageComponent defineComponent() {
        return Container.of(/* TextDisplay, Section, Separator, Thumbnail */);
    }

    @Override
    public Flux<? extends MessageCreateFields.File> provideFiles() {
        return Flux.fromIterable(/* files, or omit this method */);
    }
}
```

Use a record unless the component holds mutable state. `defineComponent()` returns a `TopLevelMessageComponent`, usually a `Container` of `ICanBeUsedInContainerComponent` (`TextDisplay`, `Section`, `Separator`, `Thumbnail`). Override `provideFiles()` only when the layout references an attachment such as `attachment://foo.png`. The default is `Flux.empty()`.

`CustomMessageComponent` is a functional interface. The only abstract method is `defineComponent()`. A lambda that returns a `TopLevelMessageComponent` is a component with no files. `ActionRow` is a `TopLevelMessageComponent`, so buttons and select menus are passed that way.

## composeMessage

`ComponentsV2Composer.composeMessage` takes one or more `CustomMessageComponent` values and returns `Mono<MessageCreateSpec>`. `GDLevelService.interactiveSearch` is the reference:

```java
ComponentsV2Composer.composeMessage(
        new FooComponent(ctx, data),
        () -> ActionRow.of(Button.primary(buttonId, "Click me")),
        () -> Interactions.paginationButtons(ctx, state))
```

`Interactions.paginationButtons(Translator, MessagePaginator.State)` builds the row. `InteractionContext` is a `Translator`, so the context is a valid first argument. The same class has `paginationAndConfirmButtons` and `confirmButtons`.

Pass the resulting spec to `ctx.event().createFollowup(...)`.
