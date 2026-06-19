## Summary

Describe the problem and the outcome of this change.

## Modules changed

- [ ] `:app`
- [ ] `:domain`
- [ ] `:core:*`
- [ ] `:feature:home`
- [ ] `:feature:articles`
- [ ] `:feature:bookmarks`
- [ ] `:feature:settings`
- [ ] Build logic / CI / documentation

## Architecture impact

Describe new or removed dependencies, public contracts, navigation wiring, persistence changes, or state-flow changes. Write “None” when there is no architecture impact.

## Verification

List the commands and manual checks completed.

```text
./gradlew test :app:lintDebug :app:assembleDebug
```

## Screenshots

Add before/after images for visible UI changes, or write “Not applicable.”

## Checklist

- [ ] I preserved feature isolation and dependency direction.
- [ ] I added or updated tests for changed behavior.
- [ ] I ran the relevant focused tests.
- [ ] I ran the repository unit, lint, and build verification.
- [ ] I ran connected tests when Room, DataStore, or Compose behavior changed.
- [ ] I updated documentation and dependency diagrams where needed.
- [ ] I did not commit secrets, credentials, signing files, or local configuration.
- [ ] My change follows the Code of Conduct and contribution guidelines.
