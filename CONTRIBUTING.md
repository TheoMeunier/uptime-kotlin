# Contributing

Thank you for considering contributing to **Uptime Kotlin**
Contributions of all kinds are welcome and greatly appreciated.

This document provides guidelines to help you contribute effectively.

---

## Code of Conduct

By participating in this project, you agree to abide by the
[Code of Conduct](CODE_OF_CONDUCT.md).

Please be respectful and constructive in all interactions.

---

## How Can I Contribute?

You can contribute in many ways, including:

- Reporting bugs
- Suggesting new features or improvements
- Improving documentation
- Fixing bugs
- Adding new features
- Reviewing pull requests
- Translating the interface, or correcting an existing translation

---

## Reporting Security Vulnerabilities 🔒

**Do not open a public issue for a security problem.** Follow [SECURITY.md](SECURITY.md) to report it
privately.

---

## Reporting Bugs 🐛

Before opening a bug report:

- Check if the issue has already been reported
- Make sure you are using the latest version
- Use the **Bug Report** issue template

Please include as much information as possible:

- Steps to reproduce the issue
- Expected behavior
- Actual behavior
- Logs, screenshots, or error messages if applicable
- Your environment (OS, browser, Docker version, etc.)

---

## Suggesting Features ✨

Feature requests are welcome!

When submitting a feature request, please:

- Clearly describe the problem you are trying to solve
- Explain your proposed solution
- Mention any alternative solutions you have considered

Use the **Feature Request** issue template when available.

---

## Development Setup 🛠️

### Prerequisites

- Node.js (LTS)
- Java 25
- Docker & Docker Compose
- PostgreSQL

### Local Development

1. Fork the repository
2. Clone your fork
   ```bash
   git clone https://github.com/your-username/uptime-kotlin.git
   ```
3. Create a new branch
   ```bash
   git checkout -b my-feature-branch
   ```
4. Follow the instructions in the README to start the project locally

### Coding standards

Pull requests must pass the same checks as the CI:

- **Backend (Kotlin)**: formatted and linted with [ktlint](https://pinterest.github.io/ktlint/), configured by
  `.editorconfig`. Run `./gradlew ktlintCheck` (or `./gradlew ktlintFormat` to fix most issues).
- **Frontend (TypeScript/React)**: formatted with Prettier and linted with ESLint. In `apps/app`, run
  `npm run format:check` and `npm run lint`.
- Write code, comments, commit messages and pull request descriptions in English.
- Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/)
  (`feat(scope): …`, `fix(scope): …`, `refactor(scope): …`, `chore(deps): …`).
- Never commit secrets (tokens, passwords, private keys), even for testing.

### Architecture

The backend is organised by feature. The full rationale is in
[ADR 0001](docs/adr/0001-feature-based-architecture.md); the short version:

| Module | Package | What goes there |
|---|---|---|
| `libs/platform` | `fr.tmenier.platform` | Technical helpers with no business word: HTTP client, JSON, clock and date formatting, crypto, web errors |
| `libs/databases` | `fr.tmenier.databases.<feature>` | Stored data: entities, repositories, mappers, DTOs, enums and contents (`model`) |
| `libs/core` | `fr.tmenier.core.<feature>` | Business logic shared by the API and the worker: services, policies, jobs, probe checks, notification channels |
| `backend/api` | `fr.tmenier.api.<feature>` | HTTP layer only: resources, actions, requests, responses, API-only services |
| `backend/worker` | `fr.tmenier.worker` | Worker startup only |

Dependencies go one way: `api`/`worker` → `core` → `databases` → `platform`.

Where does a new file go?

- It describes stored data (entity, repository, enum stored in a column) → `databases.<feature>`.
- It holds business logic the worker needs too → `core.<feature>`.
- It is only used by the API → `api.<feature>`.
- It contains no business word → `platform`.

Rules to keep in mind:

- Say `probe` in the code, never `monitor` (the UI may still say "monitor").
- A resource never touches a repository or an entity: Resource → Action → Service/Repository.
- Do not create `ObjectMapper()`, `HttpClient.newBuilder()` or call `Instant.now()` outside `platform`: inject them.
- Never read an injected field in a default parameter value of a CDI bean (`now: Instant = clock.instant()`);
  Kotlin evaluates it on the Quarkus proxy, where the field is null.
- One public class per file. Fixed suffixes (`Entity`, `Repository`, `Mapper`, `Service`, `Policy`, `Action`,
  `Resource`, `Request`, `Response`, `Job`, `Exception`), no `Enum` suffix, CRUD verbs `List`/`Show`/`Create`/`Update`/`Delete`.

These rules are checked by ArchUnit tests, run with `./gradlew architectureTest` (also part of `./gradlew check`).
Known violations are frozen in `backend/api/src/test/resources/archunit_store`; that store may only shrink, so do
not add entries to it to make a new violation pass.

### Tests policy

- **New functionality must come with automated tests.** A pull request that adds a feature or changes
  behaviour should add or update tests covering it (unit tests, `@QuarkusTest` resource tests or
  Playwright end-to-end tests, whichever fits).
- **Bug fixes should come with a regression test** that fails without the fix, when practical.
- Security fixes must include a test proving the issue is closed (e.g. a viewer account cannot read
  a secret, a request without the right permission is rejected).
- The whole test suite (`./gradlew test`) runs in CI on every pull request and must pass before merging.

### Backend tests

The deployment tests (`backend/api/src/test/kotlin/fr/tmenier/api/deployments`) start the API with real background jobs,
so they run against a dedicated database instead of the dev one. Create it once in the PostgreSQL of `compose.yaml`:

```bash
docker exec -it uptime_kotlin_database createdb -U uptime-kotlin uptime-kotlin-test
./gradlew test
```

Point `UPTIME_TEST_JDBC_URL` at another JDBC URL to use a different database.

### Frontend end-to-end tests

The frontend has [Playwright](https://playwright.dev/) end-to-end tests (`apps/app/e2e`). They run
against the full stack (nginx, backend, Vite); see [`apps/app/e2e/README.md`](apps/app/e2e/README.md)
for the setup, then run `npm run test:e2e` in `apps/app`.

---

## Translations 🌍

The interface lives in `apps/app/src/lang/`. `en.ts` is the reference: every other locale is
typed `typeof en`, so a missing or extra key is a compile error rather than a string that
silently falls back at runtime.

### Correcting an existing translation

`fr.ts`, `de.ts` and `es.ts` were not written by native speakers. Corrections are welcome and
do not need an issue first — open a pull request against the file. Domain vocabulary is where
they are most likely wrong: _probe_, _retry_, _heartbeat_, _degraded_, _uptime_.

### Adding a language

1. Copy `en.ts` to `<code>.ts` (ISO 639-1: `it.ts`, `pt.ts`, `nl.ts`…) and translate the values.
   Keep every key, and keep the `{{placeholders}}` exactly as they appear in `en.ts`.
2. Keep the `_one` / `_other` suffixes on plural keys. If your language has more plural forms
   than English, add the ones it needs — i18next uses the CLDR categories (`_zero`, `_two`,
   `_few`, `_many`).
3. Register it in `i18n.ts`: add the import, the entry in `resources`, the code in
   `SUPPORTED_LANGUAGES`, and the matching Zod locale in `ZOD_LOCALES` (Zod ships its own
   locales; without that entry, form validation messages stay English).
4. Add the language's own name to `layout.language.<code>` in **every** locale file — it is
   always written in that language (`Italiano`, not `Italian`).
5. Run `npm run build` in `apps/app`. TypeScript will list anything missing.

The selector picks it up automatically: it is rendered from `SUPPORTED_LANGUAGES`.

### What is not supported yet

Right-to-left languages. The layout uses physical CSS properties (`ml-auto`, `text-left`,
`right-4`), so Arabic or Hebrew need a pass over the whole style layer first, not just a
language file.

### Where the choice is stored

In `localStorage`, per browser — not on the user account. First visit falls back to the
browser language, then to English. Users change it in **Profile → Preferences**, and on the
login, setup and public status pages, which have no profile to reach.
