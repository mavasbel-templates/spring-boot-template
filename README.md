# spring-boot-template

Hardened Spring Boot template: Java 25, Spring Boot 4.2.1, Maven Wrapper, layered hexagonal packages `domain` / `ports` / `services` / `controllers` / `persistence` / `adapters` / `composition`, four test tiers, 100 % line and branch e2e coverage, 100 % PIT mutation score over business and adapter layers, Apache-2.0.

## Screenshots


### Eclipse

![Spring Boot application running in Eclipse](docs/images/java_springboot_eclipse.png)

### VS Code

![Spring Boot application running in VS Code](docs/images/java_springboot_vscode.png)

## Architecture

![Class diagram: spring-boot-template API and persistence](docs/design/2026-12-21-07-41-spring-boot-template.drawio.svg)

The class diagram shows the inbound adapters, `GreetUseCase`/`GreetService`, `PersistencePort`, `SpringDataPersistenceAdapter`, `GreetingSpringDataRepository`, `GreetingEntity` and `GreetingRecord` with their realization and association relationships. `GreetService` also depends on `LocalePort`, `SecretsPort` and `ClockPort`; those support ports are listed as fields and omitted from the class diagram for readability.

- `src/main/java/com/mavasbel/template/domain/`: pure domain code with no Spring, JPA or adapter imports.
  - `models/GreetingRecord`: domain record shared by services and persistence ports.
  - `errors/`: `TemplateException`, `BadInputError`, `MissingError`.
  - `algorithms/`, `datastructures/`, `threading/`: `MergeSort`, `QuickSort`, `Node`, `Queue`, `Stack`, `RunnableCallableExecutor`.
- `src/main/java/com/mavasbel/template/ports/`: interfaces abstracting every boundary.
  - `inbound/GreetUseCase`: inbound service contract.
  - `outbound/`: `LocalePort`, `SecretsPort`, `ClockPort`, `PersistencePort`.
- `src/main/java/com/mavasbel/template/services/`: use-case implementations; `GreetService` implements `GreetUseCase` and depends only on outbound ports and domain models.
- `src/main/java/com/mavasbel/template/controllers/`: inbound adapters.
  - `web/`: `GreetingController`, validation DTOs, exception mapper and `GreetingNotFound`.
  - `cli/`: `GreetingCli` maps errors to exit codes; `ApplicationResult` carries CLI results.
- `src/main/java/com/mavasbel/template/persistence/`: JPA/ORM persistence implementations; `jpa/GreetingEntity`, `GreetingSpringDataRepository`, `SpringDataPersistenceAdapter` (Spring Data JPA behind `PersistencePort`) and `JpaPersistenceAdapter` (direct Hibernate/JPA).
- `src/main/java/com/mavasbel/template/adapters/`: remaining outbound implementations: `locale/ResourceLocaleAdapter` (`en`/`es` bundles), `secrets/EnvSecretsAdapter` (deny by default), `time/SystemClockAdapter`.
- `src/main/java/com/mavasbel/template/composition/`: the only wiring root; `TemplateConfiguration` wires interfaces to implementations, `Application` runs the CLI, `SpringBootTemplateApplication` is the CLI entry point, `ApiApplication` is the HTTP API entry point.

Interfaces live in `ports/` and `domain/` contains no framework imports. `services` depends on ports and domain only; `controllers`, `persistence` and `adapters` implement or call ports; `composition` is the only wiring root.

## Quick start

Prerequisites:

- JDK 25 and a POSIX shell for `./mvnw`.
- Docker optional (examples use `eclipse-temurin:25-jdk`).
- No Gradle: this template uses Maven only (`pom.xml`, `mvnw`).

Run on the host:

```bash
SECRETS_ALLOWED_PATHS=GREETING_WORD GREETING_WORD=Hello \
  ./mvnw -B -q spring-boot:run -Dspring-boot.run.arguments="en Ada"
```

Expected success output contains a greeting with the configured word, the name and a date, printed by `GreetingCli`; errors print `error: <message>` to stderr and exit with code 2 or 3.

Run in the pinned JDK 25 container:

```bash
docker run --rm -v "$PWD":/workspace -w /workspace eclipse-temurin:25-jdk \
  ./mvnw -B -q spring-boot:run \
  -Dspring-boot.run.arguments="es Ada" \
  -Dspring-boot.run.environmentVariables.GREETING_WORD=Hola \
  -Dspring-boot.run.environmentVariables.SECRETS_ALLOWED_PATHS=GREETING_WORD
```

## HTTP API

Run the API (default port 8080):

```bash
SECRETS_ALLOWED_PATHS=GREETING_WORD GREETING_WORD=Hello \
  ./mvnw -B -q spring-boot:run -Dspring-boot.run.main-class=com.mavasbel.template.composition.ApiApplication
```

| Method | Path | Behavior |
|---|---|---|
| `POST` | `/api/greetings` | Body `{"name":"Ada","locale":"en"}`; `locale` defaults to `en` when absent or blank; returns `201` with `{id, locale, name, greeting}`. |
| `GET` | `/api/greetings/{id}` | Returns the stored record, or `404` `{"error":"error.not_found"}`. |
| `GET` | `/api/greetings` | Lists stored records ordered by id. |
| `GET` | `/api/greetings/health` | Returns `ok`. |

Invalid input maps to `400` with `{"error":"error.config_invalid"}`; missing or denied configuration maps to `503` with `{"error":"error.missing_config"}`.

## IDE import and run

### Eclipse

1. File → Import → Maven → Existing Maven Projects.
2. Select the repository root containing `pom.xml` and finish the import.
3. Use an installed JDK 25 for the workspace/project (Window → Preferences → Java → Installed JREs).
4. Run `SpringBootTemplateApplication` as a Java Application with environment variables `SECRETS_ALLOWED_PATHS=GREETING_WORD` and `GREETING_WORD=Hello` and program arguments `en Ada`.
5. Alternatively run `./mvnw -B -q spring-boot:run -Dspring-boot.run.arguments="en Ada"` in the terminal.

The restored Eclipse screenshot above shows the application running in Eclipse.

### VS Code

1. Install the Extension Pack for Java.
2. Open the repository root; let Maven import the project from `pom.xml`.
3. Select a JDK 25 runtime for the workspace (Java: Configure Java Runtime).
4. Run `SpringBootTemplateApplication` from the Run and Debug panel with `SECRETS_ALLOWED_PATHS=GREETING_WORD`, `GREETING_WORD=Hello` and arguments `en Ada`.
5. Alternatively use the same `./mvnw spring-boot:run` command in the integrated terminal.

The restored VS Code screenshot above shows the application running in VS Code.

## Configuration

Values come from the runtime environment; `.env.example` lists names only.

| Name | Required | Meaning |
|---|---|---|
| `SECRETS_ALLOWED_PATHS` | When reading any secret | Comma-separated allow-list of environment names; empty or unset denies every secret. |
| `GREETING_WORD` | When greeting | Secret word inserted into the greeting; must be allowed by `SECRETS_ALLOWED_PATHS` and non-blank. |

Persistence uses `PersistencePort` in `ports/outbound/` with `SpringDataPersistenceAdapter` and `GreetingSpringDataRepository` in `persistence/jpa/` (Spring Data JPA/Hibernate ORM; H2 in-memory datasource configured in `application.properties`, schema created by Flyway migration `src/main/resources/db/migration/V1__initial.sql`, Hibernate validates it on startup). `JpaPersistenceAdapter` remains a direct Hibernate/JPA adapter behind the same port. Domain, ports and services contain no JPA or Spring imports; tests use `InMemoryPersistenceAdapter` for component/unit flows and real Hibernate/H2 in live/e2e tiers. No database configuration name is required.

Run (Maven only): `SECRETS_ALLOWED_PATHS=GREETING_WORD GREETING_WORD=Hello ./mvnw -B -q spring-boot:run -Dspring-boot.run.arguments="en Ada"`.

Example environment block:

```bash
export SECRETS_ALLOWED_PATHS=GREETING_WORD
export GREETING_WORD=Hello
./mvnw -B -q spring-boot:run -Dspring-boot.run.arguments="en Ada"
```

## Error contract

Errors are printed to stderr with the prefix `error: `. Messages use the requested locale when its bundle exists, otherwise English.

| Exit | Key | Message (en / es) | Trigger |
|---|---|---|---|
| 0 | — | Greeting: `{greeting}, {name}! ({date})` | Valid locale and name with configured secret. |
| 2 | `error.config_invalid` | `invalid configuration: {name}` / `configuración no válida: {name}` | Wrong argument count (`ARGS`), blank or null name (`name`), unknown locale (`LOCALE`). |
| 3 | `error.missing_config` | `missing configuration: {name}` / `falta la configuración: {name}` | `GREETING_WORD` not allowed by `SECRETS_ALLOWED_PATHS`, absent, or blank. |

Examples:

```bash
# Exit 2: unknown locale
SECRETS_ALLOWED_PATHS=GREETING_WORD GREETING_WORD=Hello \
  ./mvnw -B -q spring-boot:run -Dspring-boot.run.arguments="fr Ada"

# Exit 2: missing or extra CLI arguments
SECRETS_ALLOWED_PATHS=GREETING_WORD GREETING_WORD=Hello \
  ./mvnw -B -q spring-boot:run -Dspring-boot.run.arguments="en"

# Exit 3: secret not allow-listed or absent
./mvnw -B -q spring-boot:run -Dspring-boot.run.arguments="en Ada"
```

## Persistence contract and data model

`PersistencePort` defines `save(locale, name, greeting)` returning the new id, `findById(id)` returning `Optional<GreetingRecord>`, and `findAll()` returning `List<GreetingRecord>`. `GreetingRecord` is the port-level record shared by the use case and adapters.

`SpringDataPersistenceAdapter` implements the port through Spring Data JPA repository `GreetingSpringDataRepository` and maps `GreetingRecord` to `GreetingEntity`; JPA/Hibernate, H2 and Flyway stay inside `persistence/jpa/` and `src/main/resources/db/migration/`. `InMemoryPersistenceAdapter` in test support is the fake used by unit and component tests. The live tier exercises the real Hibernate/H2 adapter, including a closed-factory dependency failure; the e2e tier exercises the Spring composition root with H2 persistence, Flyway schema migration and the REST controller.


To replace H2 or JPA with another database/ORM, add or replace an adapter implementing `PersistencePort` in `persistence/` (or `adapters/` for a non-JPA store), wire it in `composition/TemplateConfiguration`, and keep `domain/`, `ports/` and `GreetingRecord` unchanged.

## Greeting flow

![Sequence diagram: create greeting through Spring Data JPA](docs/design/2026-12-21-07-41-spring-boot-template-sequence-create-greeting.drawio.svg)

1. `SpringBootTemplateApplication` starts `Application`, which runs `GreetingCli` with the CLI arguments and injected ports. `ApiApplication` starts the servlet container and exposes `GreetingController`.
2. For `POST /api/greetings`, `GreetingController` validates the request body and calls `GreetUseCase.greetAndSave(locale, name)`.
3. `GreetService` validates the name, requires the allow-listed `GREETING_WORD` secret, renders the localized template, reads the clock and calls `PersistencePort.save(locale, name, greeting)`.
4. `SpringDataPersistenceAdapter` saves a `GreetingEntity` through `GreetingSpringDataRepository` (Spring Data JPA/Hibernate on H2, schema managed by Flyway), returns the generated id, then loads the stored record through `PersistencePort.findById(id)`.
5. `GreetingController` returns `201 Created` with `{id, locale, name, greeting}`. Invalid payloads return `400` with `error.config_invalid`; missing or denied configuration raises `MissingError` and returns `503` with `error.missing_config`.
6. On the CLI path, success prints the greeting; invalid input exits `2` (`BadInputError`) and missing or denied configuration exits `3` (`MissingError`).

## Test tiers

Each tier runs with `eclipse-temurin:25-jdk`; one command per tier:

| Tier | Command | Scope |
|---|---|---|
| Unit | `./mvnw -B test` | Per-behaviour positive and negative tests, ArchUnit layering rules, in-memory persistence fake. |
| Component | `./mvnw -B test -Dtest.groups=component` | Use case through `GreetingCli` with fake port implementations. |
| Live | `./mvnw -B test -Dtest.groups=live` | Real resource bundles, process environment adapter, system clock, real Hibernate/H2 ORM adapter positive and closed-factory negative. |
| E2E | `./mvnw -B test -Dtest.groups=e2e -Djacoco.exec.file=target/jacoco-e2e.exec` then `./mvnw -B jacoco:report@e2e-report jacoco:check@e2e-check -Djacoco.exec.file=target/jacoco-e2e.exec` | Real Spring composition root (including Spring Data JPA/Flyway/H2 persistence, REST controller, exception mapper and `GreetUseCase`) plus pure core use cases; positive/negative scenarios; 100 % line and branch coverage over main source (JVM entry point classes excluded). |

Examples with Docker:

```bash
docker run --rm -v "$PWD":/workspace -w /workspace eclipse-temurin:25-jdk ./mvnw -B test
docker run --rm -v "$PWD":/workspace -w /workspace eclipse-temurin:25-jdk ./mvnw -B test -Dtest.groups=component
docker run --rm -v "$PWD":/workspace -w /workspace eclipse-temurin:25-jdk ./mvnw -B test -Dtest.groups=live
docker run --rm -v "$PWD":/workspace -w /workspace eclipse-temurin:25-jdk ./mvnw -B test -Dtest.groups=e2e -Djacoco.exec.file=target/jacoco-e2e.exec
docker run --rm -v "$PWD":/workspace -w /workspace eclipse-temurin:25-jdk ./mvnw -B jacoco:report@e2e-report jacoco:check@e2e-check -Djacoco.exec.file=target/jacoco-e2e.exec
```

## Quality gates


- Format: `./mvnw -B spotless:check` (and `./mvnw -B spotless:apply` to fix).
- Static analysis: `./mvnw -B spotbugs:check`.
- Architecture and secrets: `bash scripts/check_arch.sh && bash scripts/check_secrets.sh`.
- Mutation (unit + component killing tests over `domain` algorithms/errors/datastructures/threading, `services`, `controllers/web`, `persistence` and `adapters` targets): `./mvnw -B org.pitest:pitest-maven:mutationCoverage`, threshold 100 % killed+timeout, no survivors, no uncovered mutations.
- Scenario granularity and import policy: `bash scripts/check_granularity.sh` (`missing: 0`, `violations: 0`); also enforces Maven-only build (`pom.xml` + executable `mvnw`, no Gradle files) and rejects relative imports in Java/TS/Python source.
- Build system: Maven only (`pom.xml`, Maven Wrapper `./mvnw`); do not add Gradle files. All source imports are package-qualified (`com.mavasbel.template...`); relative imports are rejected by the gate.

Mutation command in Docker:

```bash
docker run --rm -v "$PWD":/workspace -w /workspace eclipse-temurin:25-jdk \
  ./mvnw -B org.pitest:pitest-maven:mutationCoverage
```

## Build and run flow


The build is Maven-only through `./mvnw`. Use JDK 25 directly or the `eclipse-temurin:25-jdk` image so the compiler and test runtime match CI. Configuration comes from environment variables; `SECRETS_ALLOWED_PATHS` gates access to `GREETING_WORD`.

## Adding a feature

1. Define the capability in the domain: add or extend the use-case contract in `ports/inbound/` and its implementation in `services/`, using only existing or new outbound port interfaces.
2. Add outbound port interfaces and their abstraction types to `ports/outbound/`. Keep Spring, JPA and external SDK types out of `domain/`, `ports/` and `services/`.
3. Implement the adapter in `adapters/` or `persistence/` and wire it in `composition/TemplateConfiguration`.
4. Add locale messages to `src/main/resources/locales/en.json` and `es.json` when user-facing text or errors are added.
5. Add positive and negative tests in `unit`, `component` (fakes at ports), `live` (real adapter) and `e2e` (real composition root). Tag scenarios consistently so `scripts/check_granularity.sh` can verify granularity.
6. Run format, static analysis, architecture, secrets, all tiers, e2e coverage, mutation and granularity gates before committing.

## Use recommendations

- Use this template for a standalone JVM CLI/service starter that needs strict hexagonal boundaries, a JPA/H2 baseline and enforced quality gates.
- Use the included REST inbound adapter (`ApiApplication`, `GreetingController`) as the HTTP baseline; add new endpoints in `controllers/web/` and keep business rules in `services/` and `ports/`.
- Keep secrets in the runtime environment. Prefer an explicit `SECRETS_ALLOWED_PATHS` allow-list and never commit secret values; `.env.example` names only.
- Keep `domain/`, `ports/` and `services/` framework-neutral and replace infrastructure by swapping adapters behind ports.
- Run mutation testing after every behavior change; kill surviving mutants with tests or document equivalent mutants with a proven reason.
- Keep all imports package-qualified and the build Maven-only; both rules are enforced by gates.
- Run the e2e tier last after the lower tiers are green, and verify 100 % line and branch e2e coverage.

## Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| Exit 3 with `missing configuration: GREETING_WORD` | Secret absent, blank, or not allow-listed | Export both `SECRETS_ALLOWED_PATHS=GREETING_WORD` and a non-blank `GREETING_WORD` |
| Exit 2 with `invalid configuration: LOCALE` | Unknown locale or custom bundle missing | Use `en` or `es`; add the locale bundle and adapter if extending locales |
| Exit 2 with `invalid configuration: ARGS` or `name` | Wrong argument count or blank name | Pass exactly `locale name` with a non-blank name |
| Unsupported class version or JDK mismatch | Host JDK is not 25 | Select JDK 25 or run with `eclipse-temurin:25-jdk` Docker image |
| `./mvnw: Permission denied` | Wrapper not executable after copy | Restore executable bit or invoke via `bash mvnw`; commit the executable bit |
| JPA/H2 startup failure | Invalid datasource URL or Hibernate mapping in `application.properties`/entity | Check the stack trace, keep H2/JPA configuration and `GreetingEntity` aligned, rerun live/e2e tiers |
| `spotless:check` fails | Formatting drift | Run `./mvnw -B spotless:apply` and rerun checks |
| `spotbugs:check` fails | New static-analysis finding | Fix the finding; only add a documented exclusion for a proven false positive |
| PIT survivor or no-coverage mutant | Behavior not exercised by unit/component tests | Add a killing test or document an equivalent mutant with proof |
| Granularity/import gate fails | Missing tier scenario, Gradle file, or relative import | Add tagged positive/negative scenarios, remove Gradle files, use package-qualified imports |

## CI

`.github/workflows/ci.yml` runs on `ubuntu-26.04` with Temurin 25 and `actions/checkout@v7.0.1`, executing format, static analysis, architecture/secrets, all four tiers, e2e coverage, mutation, granularity/import/Maven-only, and README asset/link checks via `./mvnw` only.

## License

Apache License 2.0; see [LICENSE](LICENSE).
