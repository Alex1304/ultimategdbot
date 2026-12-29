---
name: ugdb-reactive
description: Project Reactor rules for UltimateGDBot. Use when writing or changing any Java in this repo that returns or consumes Mono or Flux.
---

# UltimateGDBot reactive style

## Never block

Do not call `.block()`, `.blockFirst()`, `.blockLast()`, or another blocking API inside the `app` module.

## Defer side effects

```java
Mono.defer(() -> {
    var result = expensiveComputation();
    return Mono.just(result);
})
```

## Tuples

```java
import static reactor.function.TupleUtils.function;

Mono.zip(monoA, monoB)
        .map(function((a, b) -> combine(a, b)));
```

## Absent values and errors

Fail when a required value is missing:

```java
.switchIfEmpty(Mono.error(new InteractionFailedException(
        ctx.translate(Strings.GD, "error_key"))))
```

Translate a library exception at the service or command boundary:

```java
.onErrorMap(GDClientException.class, e -> new InteractionFailedException(
        ctx.translate(Strings.GD, "error_gd_unavailable")))
```

Use `.onErrorResume()` only when recovery is real. Otherwise use `.onErrorMap()`.

```java
.retryWhen(Retry.indefinitely().filter(RetryableInteractionException.class::isInstance))
.retryWhen(Retry.backoff(5, Duration.ofSeconds(2)).filter(SomeException.class::isInstance))
```

## Logging

Log in `.doOnError()` or in `.onErrorResume()` through `Mono.fromRunnable()`. Do not log from a `.map()` lambda.

```java
.onErrorResume(e -> Mono.fromRunnable(() -> LOGGER.error("Failed to process", e)))
```
