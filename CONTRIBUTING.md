# Contributing to India Utils

Thanks for helping! This project wants to be the place where Indian developers stop rewriting
the same GSTIN regex. Every contribution counts: code, tests, docs, examples, issue triage.

- [Ground rules](#ground-rules)
- [Set up](#set-up)
- [Run the tests](#run-the-tests)
- [How to add a validator](#how-to-add-a-validator)
- [Commit style](#commit-style)
- [Pull requests](#pull-requests)

## Ground rules

1. **Format only, offline.** Validators check structure and check digits. They never call an external API.
2. **No personal data.** Never commit a real person's PAN, Aadhaar, mobile number, etc. Use made-up
   values, or the public registrations of large listed companies (cite the source in the `note`).
3. **Same behaviour in both languages.** Behaviour is defined by [`data/test-vectors.json`](data/test-vectors.json).
   Both test suites run it, so add a test vector first, then make both implementations pass.
4. **No runtime dependencies** in `js/` or `java/core`.
5. Be kind. See the [Code of Conduct](CODE_OF_CONDUCT.md).

## Set up

You need **Node.js 20+** (see `.nvmrc`) and **JDK 17+**. You do *not* need Maven: use the wrapper `./mvnw`.

```bash
git clone https://github.com/<you>/india-utils.git
cd india-utils

# TypeScript
cd js && npm ci && cd ..

# Java (first run downloads Maven)
cd java && ./mvnw -q verify && cd ..
```

You can work on just one side. If you only know TypeScript (or only Java), open a PR for that
side and say so in the description. Someone can pair with you on the other half.

## Run the tests

| | TypeScript (`js/`) | Java (`java/`) |
| --- | --- | --- |
| Tests | `npm test` | `./mvnw test` |
| Coverage | `npm run coverage` | `./mvnw verify` → `*/target/site/jacoco/index.html` |
| Lint / format check | `npm run lint && npm run format:check` | `./mvnw spotless:check` |
| Auto-format | `npm run format` | `./mvnw spotless:apply` |
| Type check | `npm run typecheck` | (compiler) |
| Everything CI runs | `npm run lint && npm run typecheck && npm run coverage && npm run build` | `./mvnw verify` |

Coverage gates: JS ≥ 95% lines / 90% branches (Vitest), Java ≥ 95% lines / 90% branches (JaCoCo).

## How to add a validator

We'll use a made-up "TAN" validator as the example.

### 1. Write the test vectors first

Add a new key under `validators` in `data/test-vectors.json`:

```json
"tan": [
  { "input": "MUMA12345B", "valid": true },
  { "input": "", "valid": false, "reason": "EMPTY" },
  { "input": "MUMA1234B", "valid": false, "reason": "INVALID_LENGTH" },
  { "input": "MUM112345B", "valid": false, "reason": "INVALID_FORMAT" }
]
```

Cover at least: valid examples (including lower case and surrounding whitespace if accepted),
`EMPTY`, wrong length, every distinct reason code, and boundary characters. Reuse existing reason
codes where they fit. A new code must be added to the TS type, the Java `ValidationReason` enum
and the README table.

If the validator needs reference data, add it to `data/states.json` (or a new file in `data/`)
and run `npm run generate` in `js/`.

### 2. TypeScript

1. Create `js/src/validators/tan.ts` exporting `validateTan`, `isValidTan` and a `TanReason` type.
   Copy the shape of `pan.ts`.
2. Export it from `js/src/index.ts`.
3. Register it in the `validators` map in `js/test/vectors.test.ts`. A test fails until you do.
4. Add edge-case tests that don't fit the shared vectors (for example `INVALID_TYPE`) to `js/test/validators.test.ts`.

### 3. Java

1. Create `java/core/src/main/java/com/techbelievers/indiautils/Tan.java` with `validate` and
   `isValid`. Copy the shape of `Pan.java`.
2. Register it in `VALIDATORS` in `SharedVectorsTest.java`. Again, a test fails until you do.
3. *(Optional)* Add a `@ValidTan` annotation to the Spring Boot starter. Follow `ValidPan` and add it to
   `IndiaConstraintValidators`, `ContributorValidationMessages.properties` and `SharedVectorsAnnotationTest`.

### 4. Docs

Add a section with a TS and a Java example to `README.md` and a line to `CHANGELOG.md` under
`## [Unreleased]`.

## Commit style

We use [Conventional Commits](https://www.conventionalcommits.org/). The type decides the next version:

```
feat(js): add TAN validator            → minor
fix(java): accept lower-case IFSC      → patch
feat!: rename reason INVALID_PAN       → major (breaking)
docs: add Spring Boot example
test(data): add GSTIN vectors for Ladakh
chore(deps): bump vitest
ci: cache Maven repository
```

Scopes: `js`, `java`, `spring`, `data`, `docs`, `ci`, `deps`. Keep the subject in the imperative and under 72 characters.

## Pull requests

- One topic per PR. Link the issue (`Closes #12`).
- Fill in the PR template checklist. CI must be green: both suites, lint, format and coverage.
- If you changed behaviour, the test vectors must change too.
- Maintainers squash-merge, and the PR title becomes the commit message, so make it a Conventional Commit.

First PR? Welcome! 🎉 Comment on an issue to claim it, and ask anything in the issue or a draft PR.

## Branch protection

`main` is protected by the ruleset in [`.github/rulesets/protect-main.json`](.github/rulesets/protect-main.json):
no force pushes or deletion, changes land through pull requests (squash merge), review threads must be
resolved, and the **CI passed** check must be green. To change it, edit the JSON and re-import it under
*Settings → Rules → Rulesets*.
