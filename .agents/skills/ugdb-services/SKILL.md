---
name: ugdb-services
description: Add or change an UltimateGDBot service. Use when editing ultimategdbot.service or registering a service in UltimateGDBotExtension.
---

# UltimateGDBot services

```java
@RdiService
public final class FooService {

    private static final Logger LOGGER = Loggers.getLogger(FooService.class);

    private final BarService bar;

    @RdiFactory
    public FooService(BarService bar) {
        this.bar = bar;
    }
}
```

- `@RdiService` on the class and `@RdiFactory` on the constructor.
- The class is `final`. Fields are `final`.
- Logger: `reactor.util.Loggers.getLogger`, not `LoggerFactory`.
- Async work returns `Mono<T>` or `Flux<T>`. A pure computation with no I/O may return a plain value.
- A nullable parameter uses `org.jspecify.annotations.Nullable`. Do not use `Optional` as a parameter type. `reactor.util.annotation.Nullable` is deprecated.

`@RdiService` classes are discovered. A type that cannot wear that annotation (`GDClient`, `ApplicationInfo`) is registered by hand as a `ServiceDescriptor` in `UltimateGDBotExtension.provideExtraServices()`, with `externalStaticFactory`.

## Background loop

```java
private final Sinks.Many<Event> sink = Sinks.many().unicast().onBackpressureBuffer();

public FooService(/* deps */) {
    run();
}

private void run() {
    sink.asFlux()
            .flatMap(event -> process(event)
                    .onErrorResume(e -> Mono.fromRunnable(() -> LOGGER.error("...", e))))
            .subscribe();
}
```

Do not use `Thread`, `ExecutorService`, or `CompletableFuture`.
