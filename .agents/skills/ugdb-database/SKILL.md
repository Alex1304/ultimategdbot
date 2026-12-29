---
name: ugdb-database
description: Add or change an UltimateGDBot MongoDB entity and its DAO. Use when editing ultimategdbot.database, or when the user asks for a new stored document.
---

# UltimateGDBot database

Entities and DAOs live in `app/src/main/java/ultimategdbot/database/`.

If the user did not give the entity name, the fields, or the queries, ask for those. Do not invent them.

## Entity

An interface with all of these annotations. `Blacklist` is the reference.

```java
@Value.Immutable
@Criteria
@Criteria.Repository(facets = { ReactorReadable.class, ReactorWritable.class })
@JsonSerialize(as = ImmutableFoo.class)
@JsonDeserialize(as = ImmutableFoo.class)
public interface Foo {

    @Criteria.Id
    @JsonProperty("_id")
    long id();
}
```

- Nullable fields return `Optional<T>`. Do not put `@Nullable` on an entity method.
- No setters, constructors, or default methods on the interface.

Do not edit `Immutable*`, `*Criteria`, or `*Repository`. Change the interface and run `mvn generate-sources`.

Build and copy with the generated builder:

```java
ImmutableFoo.builder().fieldA(x).fieldB(y).build();
ImmutableFoo.copyOf(existing).withFieldA(newValue);
```

## DAO

```java
@RdiService
public final class FooDao {

    private final FooRepository repository;

    @RdiFactory
    public FooDao(DatabaseService db) {
        this.repository = new FooRepository(db.getBackend());
    }
}
```

- Static-import the criteria: `import static ultimategdbot.database.FooCriteria.foo;`.
- Queries return `Mono<Foo>`, `Flux<Foo>`, or `Mono<WriteResult>`. Never block.
- One document: `.oneOrNone()`, not `.one()`. A collection uses `.fetch()`.
- Save with `.upsert()`. Delete with `repository.delete(criteria)`.
- Partial update: `repository.update(criteria).set(...).execute()`.

`@RdiService` is enough for injection. The Mongo collection name defaults to the lowercase class name. Check that this is the intended collection before shipping.
