# brekquater-kotlin-spring-boot-template

A ready-to-use Kotlin Spring Boot 4 REST API with Swagger UI and built-in API design feedback.

It includes Spring MVC, OpenAPI documentation with Swagger UI, and the [Brekquater API starter](https://starter.brekquater.com/api/), which shows API design warnings and a maturity score inside Swagger UI while you develop. The sample API is small on purpose, so you can copy its shape. The panel lists two notes on it, neither of which changes the score: it documents no rate limit ([BQ-SEC-009](https://starter.brekquater.com/api/rules/BQ-SEC-009)) and accepts no `Idempotency-Key` ([BQ-DES-026](https://starter.brekquater.com/api/rules/BQ-DES-026)).

## Use the template

1. Click **Use this template** on GitHub, then **Create a new repository**.
2. In your copy, rename the package `com.brekquater.template`, the class `TemplateApplication`, and the `artifactId`, `name` and `description` in `pom.xml`.
3. Replace the `notes` package with your own API, and the placeholder title and contact in `api/ApiDocumentation.kt`.

## Make it yours

1. Delete the `notes` package and its tests.
2. Delete `api/PublicOperations` when you add authentication; it marks every operation as public.
3. Rename the package, `TemplateApplication`, and the `artifactId`, `name` and `description` in `pom.xml`.
4. Replace the title and contact in `api/ApiDocumentation`, and rewrite this README.
5. Replace or delete `LICENSE` and the `SPDX-License-Identifier` headers. Your service does not have to be Apache-2.0.
6. In `.github/workflows/ci.yml`, keep only the Java version you deploy with.
7. Keep `ModularityTests`, `OpenApiDocumentTest` and `api/ProblemResponses`.

## Run it

You need a JDK 17 or later. Maven comes from the wrapper, and Maven downloads Kotlin.

```bash
./mvnw spring-boot:run
```

Open `http://localhost:8080/swagger-ui.html` and click **API maturity** under the title. The panel shows in the `local` profile, which `spring-boot:run` turns on; in your IDE, add `local` to the active profiles. The packaged application starts without a profile, so the panel is off in a deployed service. With starter `0.4.0` and earlier, a profile called `dev` shows it too: if you deploy with that name, set `brekquater.api.panel.mode: disabled`.

The sample API:

| Method and path | What it does |
|---|---|
| `GET /notes?page=0&size=20` | Lists notes, one page at a time, as `{"items": [...]}` |
| `GET /notes/{id}` | Finds one note |
| `POST /notes` | Adds a note |
| `DELETE /notes/{id}` | Deletes a note |

Input is validated with Bean Validation (`@Valid`, `@NotBlank`, `@Min`, `@Max`), and every error, including Spring's own, is an RFC 9457 problem detail (`application/problem+json`). `api/ProblemResponses` documents that body once, so a controller states only an error's code and meaning.

## Build and test

```bash
./mvnw verify
```

This runs the tests, writes the JaCoCo coverage report and checks the API's design with the [Brekquater Maven plugin](https://starter.brekquater.com/api/maven-plugin). `OpenApiDocumentTest` saves the OpenAPI document that the plugin checks. The build fails when a change adds a finding that counts towards the score, not for `INFO` notes or low test coverage, and prints each finding with its fix. CI runs the same command, so it gives the same verdict as your machine.

After it, the panel also shows line and branch coverage and the test results, because the starter reads the files your build writes.

To leave a rule out for one operation, add [`x-brekquater-ignore`](https://starter.brekquater.com/api/configuration) to it; the build and the panel both respect it. To turn a rule off for the whole API, list it in the plugin's [`disabledRules`](https://starter.brekquater.com/api/maven-plugin) in `pom.xml`, and in `brekquater.api.rules.disabled` for the panel.

To see known vulnerabilities in the panel too, run [OSV-Scanner](https://google.github.io/osv-scanner/) and write its JSON report to `target/osv-scanner.json`. See [build reports](https://starter.brekquater.com/api/reports/).

## Make the build fail on blocker findings

Uncomment `brekquater.api.strict: true` in `src/main/resources/application.yml`. The application then refuses to start while any blocker finding exists, so a `@SpringBootTest` fails in CI. See the [configuration reference](https://starter.brekquater.com/api/configuration/).

## Before you deploy

- The sample API has **no authentication**. `PublicOperations` marks every operation as public on purpose. When you add Spring Security, delete that class and declare a security scheme instead; see rule [BQ-SEC-001](https://starter.brekquater.com/api/rules/BQ-SEC-001).
- The notes are kept in memory, so they vanish on restart. Replace `NoteStore` with a database.

## Licence

Apache-2.0. See [LICENSE](LICENSE).
