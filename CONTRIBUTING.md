# Contributing to ModularHub

Thank you for helping improve ModularHub. This repository is both an Android architecture showcase and a learning resource, so clarity and dependency discipline matter as much as feature behavior.

## Before contributing

- Read the [Code of Conduct](CODE_OF_CONDUCT.md).
- Review [Architecture](docs/ARCHITECTURE.md) and [Modularization](docs/MODULARIZATION.md).
- Search existing issues before opening a new one.
- Use a GitHub issue for non-trivial changes so the boundary and teaching value can be discussed first.
- Report security concerns privately according to [SECURITY.md](SECURITY.md).

## Development setup

You need:

- Android Studio with Android SDK 36.1;
- JDK 21;
- an API 24+ emulator/device for app execution;
- Git.

Verify the checkout:

```bash
./gradlew test :app:lintDebug :app:assembleDebug
```

See [Testing](docs/TESTING.md) for focused and connected test commands.

## Making a change

1. Fork the repository and create a focused branch from `main`.
2. Keep the change scoped to one concern.
3. Preserve the module dependency rules.
4. Add or update tests at the cheapest reliable layer.
5. Update documentation when behavior, commands, or dependencies change.
6. Run the relevant focused tests, then the full local verification command.
7. Open a pull request using the provided template.

## Architecture expectations

- Do not add feature-to-feature project dependencies.
- Keep cross-feature navigation composition in `:app`.
- Keep Android framework types out of `:domain` and Kotlin core modules.
- Access Room, DataStore, and API services through repository implementations.
- Expose immutable ViewModel state through `StateFlow`.
- Keep Screen composables stateless where practical; Route composables own collection/wiring.
- Put reusable visual primitives in the design system only when ownership is genuinely shared.
- Add external versions to the version catalog and repeated build policy to convention plugins.

If a new module is proposed, explain which ownership, dependency, reuse, testing, or build-isolation problem it solves.

## Code style

- Follow the official Kotlin coding conventions.
- Prefer clear names and small intention-revealing functions over comments that restate code.
- Preserve structured concurrency and rethrow `CancellationException`.
- Avoid introducing abstraction without a concrete boundary or second consumer.
- Keep public APIs minimal.
- Use `./gradlew :app:lintDebug` before submitting.

## Testing expectations

| Change | Expected coverage |
|---|---|
| Use case or pure transformation | JVM unit test |
| Repository orchestration | JVM test with fakes/test DAO as appropriate |
| ViewModel state behavior | JVM coroutine/Turbine test |
| Room query or schema behavior | Instrumentation Room test |
| DataStore behavior | Instrumentation DataStore test |
| Compose rendering or event contract | Compose UI test |
| Build/dependency change | Full unit, lint, and assemble verification |

Avoid asserting private implementation details. Test observable state, output, persistence, or events.

## Commit and pull-request guidance

Use concise imperative commit messages. Conventional Commit prefixes are welcome:

```text
feat(articles): add cached freshness state
fix(bookmarks): preserve cancellation during removal
docs(testing): document migration test command
```

A pull request should:

- explain the problem and architectural effect;
- identify changed modules;
- include test evidence;
- include screenshots for visible UI changes;
- update dependency/documentation diagrams when necessary;
- remain small enough to review with confidence.

## Documentation changes

Documentation is part of the product. Commands must be runnable, diagrams must match Gradle dependencies, and future ideas must not be described as implemented behavior.

## License

By contributing, you agree that your contribution will be licensed under the repository's [Apache License 2.0](LICENSE).
