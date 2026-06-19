# Dependency Graph

## Reading the graph

An arrow `A → B` means module **A directly depends on module B**. Only Gradle project dependencies are shown; external libraries such as Compose, Hilt, Room, and Coroutines are documented separately.

## Production project graph

```mermaid
flowchart TD
    app[":app"]
    home[":feature:home"]
    articles[":feature:articles"]
    bookmarks[":feature:bookmarks"]
    settings[":feature:settings"]
    domain[":domain"]
    common[":core:common"]
    model[":core:model"]
    design[":core:designsystem"]
    ui[":core:ui"]
    network[":core:network"]
    database[":core:database"]
    datastore[":core:datastore"]
    testing[":core:testing"]

    app --> common & database & datastore & design & network & domain
    app --> home & articles & bookmarks & settings

    home --> design
    articles --> common & database & design & network & domain
    bookmarks --> database & design & domain
    settings --> datastore & design & domain

    domain --> common & model
    database --> model
    datastore --> model
    ui --> design
    testing --> domain & model
```

## Direct dependency table

| Module | Direct project dependencies | Why |
|---|---|---|
| `:app` | `:core:common`, `:core:database`, `:core:datastore`, `:core:designsystem`, `:core:network`, `:domain`, all four feature modules | Composes navigation, theme, infrastructure, and Hilt bindings. |
| `:feature:home` | `:core:designsystem` | Renders shared components and emits navigation intents. |
| `:feature:articles` | `:core:common`, `:core:database`, `:core:designsystem`, `:core:network`, `:domain` | Owns article repository orchestration and list/details presentation. |
| `:feature:bookmarks` | `:core:database`, `:core:designsystem`, `:domain` | Owns bookmark repository behavior and presentation. |
| `:feature:settings` | `:core:datastore`, `:core:designsystem`, `:domain` | Owns settings repository behavior and presentation. |
| `:domain` | `:core:common`, `:core:model` | Defines contracts/use cases with shared result and model types. |
| `:core:common` | none | Lowest-level result and dispatcher contracts. |
| `:core:model` | none | Lowest-level immutable models. |
| `:core:network` | none | Self-contained fake API and DTO layer. |
| `:core:database` | `:core:model` | Maps Room projections to shared models. |
| `:core:datastore` | `:core:model` | Exposes persisted preferences as `UserSettings`. |
| `:core:designsystem` | none | Self-contained Material 3 theme/components. |
| `:core:ui` | `:core:designsystem` | Cross-feature UI extension boundary. |
| `:core:testing` | `:core:model`, `:domain` | Implements reusable repository fakes and fixtures. |

`build-logic` is an included build rather than an application module. It consumes the root version catalog and supplies convention plugins to module build scripts.

## Test-only edges

Production dependencies remain acyclic. Test configurations add these important edges:

```text
:domain tests            → :core:testing
:feature:articles tests  → :core:testing
:feature:bookmarks tests → :core:testing
:feature:settings tests  → :core:testing
```

`:core:testing` depends on `:domain` so its fakes can implement repository interfaces. The reverse edges exist only in consumer test configurations and do not change production runtime direction.

Android test dependencies are external test libraries, not project edges. Room and DataStore tests remain inside their owning core modules.

## External dependency ownership

| Technology | Owning modules |
|---|---|
| Compose / Material 3 | `:app`, `:core:designsystem`, `:core:ui`, feature UI modules |
| Navigation Compose | `:app`, feature navigation packages |
| Hilt / KSP | `:app`, `:domain` constructor generation, stateful feature modules |
| Room | `:app` composition, `:core:database` implementation |
| Preferences DataStore | `:app` composition, `:core:datastore` implementation |
| Coroutines / Flow | common/domain/data/presentation modules as required |
| JUnit / Turbine / coroutine test | `:core:testing` and owning test source sets |

## Enforced isolation

The following edges intentionally do not exist:

- `:feature:bookmarks → :feature:articles`
- `:feature:settings → :app`
- `:domain → any Android or feature module`
- `:core:* → any feature module`

Cross-feature navigation and dependency bindings are resolved in `:app`, keeping sibling features independently understandable.

## Layer summary

```text
:app (composition root)
  ↓
feature modules (vertical slices)
  ↓
:domain (contracts and use cases)
  ↓
low-level core language modules

feature data implementations also select only the core infrastructure they own.
```

This is intentionally more precise than a strict linear stack: repository implementations must depend both on domain contracts and the infrastructure they adapt.
