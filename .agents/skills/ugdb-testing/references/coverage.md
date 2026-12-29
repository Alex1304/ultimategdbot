# Coverage snapshot

This is the map copied from the old Claude testing notes. It is not a live inventory. Open the test sources before claiming a service is covered or blocked.

- `GDUserService.generateAlphanumericToken` — covered, pure static method.
- `GDUserService.stringToUser` — covered, `GDRouter` double.
- `GDUserService.buildProfile` — blocked, uses `GatewayDiscordClient`.
- `BlacklistService` cache read — covered, reflection on the private constructor.
- `BlacklistService.addToBlacklist` / `removeFromBlacklist` — blocked, `BlacklistDao` is `final` and needs MongoDB.
- `GDLevelService.compactEmbed` — covered, Mockito `EmojiService` plus a `GDRouter` double.
- `GDLevelService.interactiveSearch` / `sendTimelyInfo` / `detailedEmbed` — blocked, need `InteractionContext`.
- `EmojiService` — blocked, factory needs `GatewayDiscordClient`.
- `InteractionLogService` — blocked, `InteractionLogDao` needs MongoDB.
- `GDCommandCooldown` — blocked, `ConfigContainer` has no test constructor.
- `OutputPaginator` — blocked, needs `InteractionContext`.
- `DatabaseService` — blocked, needs a live MongoDB.
- `PrivilegeFactory` — blocked, needs `ApplicationInfo`.
- `ExternalServices` — blocked, needs `GatewayDiscordClient` and `ConfigContainer`.
- `DefaultTranslator` — blocked, needs `ConfigContainer`. `getLocale()` is trivial.
