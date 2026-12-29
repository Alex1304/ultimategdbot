---
name: ugdb-testing
description: Unit-test an UltimateGDBot service with JUnit 5, StepVerifier, and a GDRouter double. Use when adding or changing a test under app/src/test, or when asked to cover a service.
---

# UltimateGDBot tests

Tests cover the service layer. Do not mock `GatewayDiscordClient` or `InteractionContext`. There is no test suite for the Discord command layer.

Run `mvn test -pl app`. Tests live in `app/src/test/java/`. The `app` module is `open`, so JUnit can reflect into it. The test classpath has JUnit 5, `reactor-test`, `mockito-core`, and `mockito-junit-jupiter`.

A snapshot of what was covered when these notes were written is in [references/coverage.md](references/coverage.md). Recheck the test sources before trusting a row.

## GDRouter

`GDRouter` is `Mono<String> send(GDRequest request)`. Route on the URI. Fail on anything unexpected.

```java
GDRouter router = request -> switch (request.getUri()) {
    case GDRequests.GET_GJ_USERS_20 -> Mono.just(searchUsersResponse);
    case GDRequests.GET_GJ_USER_INFO_20 -> Mono.just(getUserProfileResponse);
    default -> Mono.error(new RuntimeException("Unexpected request: " + request.getUri()));
};
GDClient gdClient = GDClient.create().withRouter(router);
```

Copy response strings from `<jdash>/client/src/test/resources/*.txt` (`searchUsers`, `getUserProfile`, `findLevelById`, `browseLevels`, `downloadLevel`, `getDailyLevelInfo`, `getWeeklyDemonInfo`, `getSongInfo`). Strip trailing whitespace. Do not fetch them from the live GD API.

## Constructing the service

Call the constructor. Pass `null` only for a dependency the method under test does not touch. A `null` that is actually called is a `NullPointerException`.

```java
service = new GDUserService(null, null, null, gdClient, null);
```

If the factory needs Mongo or Discord but the method under test uses only in-memory state, call the private constructor by reflection. Pass `null` for parameters that method does not use.

```java
var constructor = BlacklistService.class.getDeclaredConstructor(BlacklistDao.class, Set.class);
constructor.setAccessible(true);
var service = (BlacklistService) constructor.newInstance(null, new HashSet<>(Set.of(123L)));
```

A `final` collaborator such as `EmojiService` is a Mockito mock. Mockito 5 mocks final classes without extra configuration.

```java
@ExtendWith(MockitoExtension.class)
class GDLevelServiceTest {
    @Mock EmojiService emojiService;

    @BeforeEach
    void setUp() {
        when(emojiService.get(anyString())).thenAnswer(inv -> "[" + inv.getArgument(0) + "]");
    }
}
```

Some Discord4J spec types (`EmbedCreateSpec.footer()`, `author()`) return classes the test module cannot access. Assert with `spec.toString()` instead of calling those accessors.

## Translator and StepVerifier

```java
private final Translator translator = Translator.to(Locale.ENGLISH);
```

The bundles are on the test classpath through the main resources.

```java
StepVerifier.create(service.someMethod(translator, "input"))
        .assertNext(result -> assertEquals("expected", result.field()))
        .verifyComplete();

StepVerifier.create(service.someMethod(translator, "bad"))
        .expectError(InteractionFailedException.class)
        .verify();
```

Name tests `methodName_scenario_expectedOutcome`.
