# spring-boot-template

Hardened Spring Boot template: Java 25, Spring Boot 4.2.1, Maven Wrapper, hexagonal `core` / `ports` / `adapters` / `composition`, four test tiers, 100 % line and branch e2e coverage, 100 % PIT mutation score over `core` and `adapters`, Apache-2.0.

## Architecture

- `src/main/java/com/mavasbel/template/core/`: pure domain code with no Spring or adapter imports: `GreetUseCase`, `errors`, algorithms `MergeSort` and `QuickSort`, collections `Node`, `Queue`, `Stack`, and `RunnableCallableExecutor`.
- `src/main/java/com/mavasbel/template/ports/`: `LocalePort`, `SecretsPort`, `ClockPort`, `PersistencePort` (`save`, `findById`, `GreetingRecord`).
- `src/main/java/com/mavasbel/template/adapters/`: `ResourceLocaleAdapter` (`en`/`es` bundles), `EnvSecretsAdapter` (deny by default), `SystemClockAdapter`, `JpaPersistenceAdapter` (Hibernate/JPA ORM behind `PersistencePort`, H2 in-memory runtime).
- `src/main/java/com/mavasbel/template/composition/`: `TemplateConfiguration` wires beans, `GreetingCli` maps errors to exit codes, `Application` starts the Spring context and runs the CLI.
- `src/main/java/com/mavasbel/template/SpringBootTemplateApplication.java`: JVM entry point.

## Configuration

Values come from the runtime environment; `.env.example` lists names only.

| Name | Required | Meaning |
|---|---|---|
| `SECRETS_ALLOWED_PATHS` | When reading any secret | Comma-separated allow-list of environment names; empty or unset denies every secret. |
| `GREETING_WORD` | When greeting | Secret word inserted into the greeting; must be allowed by `SECRETS_ALLOWED_PATHS` and non-blank. |

Persistence uses the `PersistencePort` in `ports/` with `JpaPersistenceAdapter` in `adapters/` (Hibernate ORM via Spring Boot JPA auto-configuration; H2 in-memory datasource configured in `application.properties`). Core and ports contain no JPA or Spring imports; tests use `InMemoryPersistenceAdapter` for unit/component and real Hibernate/H2 in live/e2e tiers. No database configuration name is required.

Run (Maven only): `SECRETS_ALLOWED_PATHS=GREETING_WORD GREETING_WORD=Hello ./mvnw -B -q spring-boot:run -Dspring-boot.run.arguments="en Ada"`.

## Error contract

Errors are printed to stderr with the prefix `error: `. Messages use the requested locale when its bundle exists, otherwise English.

| Exit | Key | Message (en / es) | Trigger |
|---|---|---|---|
| 0 | — | Greeting: `{greeting}, {name}! ({date})` | Valid locale and name with configured secret. |
| 2 | `error.config_invalid` | `invalid configuration: {name}` / `configuración no válida: {name}` | Wrong argument count (`ARGS`), blank or null name (`name`), unknown locale (`LOCALE`). |
| 3 | `error.missing_config` | `missing configuration: {name}` / `falta la configuración: {name}` | `GREETING_WORD` not allowed by `SECRETS_ALLOWED_PATHS`, absent, or blank. |

## Test tiers

Each tier runs with `eclipse-temurin:25-jdk`; one command per tier:

| Tier | Command | Scope |
|---|---|---|
| Unit | `./mvnw -B test` | Per-behaviour positive and negative tests, ArchUnit layering rules, in-memory persistence fake. |
| Component | `./mvnw -B test -Dtest.groups=component` | Use case through `GreetingCli` with fake port implementations. |
| Live | `./mvnw -B test -Dtest.groups=live` | Real resource bundles, process environment adapter, system clock, real Hibernate/H2 ORM adapter positive and closed-factory negative. |
| E2E | `./mvnw -B test -Dtest.groups=e2e -Djacoco.exec.file=target/jacoco-e2e.exec` then `./mvnw -B jacoco:report@e2e-report jacoco:check@e2e-check -Djacoco.exec.file=target/jacoco-e2e.exec` | Real Spring composition root (including JPA/H2 persistence through `GreetUseCase`) plus pure core use cases; positive/negative scenarios; 100 % line and branch coverage over main source (JVM entry point class excluded). |

## Quality gates

- Format: `./mvnw -B spotless:check` (and `./mvnw -B spotless:apply` to fix).
- Static analysis: `./mvnw -B spotbugs:check`.
- Architecture and secrets: `bash scripts/check_arch.sh && bash scripts/check_secrets.sh`.
- Mutation (unit + component killing tests, `core` and `adapters` targets): `./mvnw -B org.pitest:pitest-maven:mutationCoverage`, threshold 100 % killed+timeout, no survivors, no uncovered mutations.
- Scenario granularity and import policy: `bash scripts/check_granularity.sh` (`missing: 0`, `violations: 0`); also enforces Maven-only build (`pom.xml` + executable `mvnw`, no Gradle files) and rejects relative imports in Java/TS/Python source.
- Build system: Maven only (`pom.xml`, Maven Wrapper `./mvnw`); do not add Gradle files. All source imports are package-qualified (`com.mavasbel.template...`); relative imports are rejected by the gate.

## CI

`.github/workflows/ci.yml` runs on `ubuntu-26.04` with Temurin 25 and `actions/checkout@v7.0.1`, executing format, static analysis, architecture/secrets, all four tiers, e2e coverage, mutation, and granularity/import/Maven-only checks via `./mvnw` only.

## License

Apache License 2.0; see [LICENSE](LICENSE).
