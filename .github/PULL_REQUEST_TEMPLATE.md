## What & why

<!-- What does this PR change, and why? Link the issue: "Closes #123" -->

## Scope

- [ ] TypeScript (`js/`)
- [ ] Java core (`java/core`)
- [ ] Spring Boot starter (`java/spring-boot-starter`)
- [ ] Shared data / test vectors (`data/`)
- [ ] Docs / CI only

## Checklist

- [ ] The PR title is a [Conventional Commit](https://www.conventionalcommits.org/) (e.g. `feat(js): add TAN validator`)
- [ ] Behaviour changes are covered in `data/test-vectors.json`, and both implementations pass them
      (or I've noted below which side still needs doing)
- [ ] `npm run lint && npm run typecheck && npm run coverage` passes in `js/`
- [ ] `./mvnw verify` passes in `java/`
- [ ] README and `CHANGELOG.md` (`## [Unreleased]`) are updated if users will notice the change
- [ ] No real personal data in tests or docs

## Notes for reviewers

<!-- Anything tricky, follow-ups, or "Java side still needs doing". -->
