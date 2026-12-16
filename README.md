# DemoQA Automation Framework

[![QA Automation CI](https://github.com/pavleStojanovic2806/demoqa-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/pavleStojanovic2806/demoqa-automation-framework/actions/workflows/ci.yml)

A Java-based QA automation framework developed for the FE & BE QA Automation Assignment. It provides independently executable UI and REST API tests for DemoQA, with reusable components, explicit validations, test data management, cleanup, reporting and continuous integration.

## 1. Scope and test coverage

Applications under test:

- [Web Tables](https://demoqa.com/webtables)
- [Upload & Download](https://demoqa.com/upload-download)
- [Account and Book Store API (Swagger)](https://demoqa.com/swagger/)

The scenarios were selected after manual exploration of the UI and API documentation, including required fields, input boundaries, search behavior, file handling, authentication and collection state transitions.

| Suite | Test invocations |
| --- | ---: |
| Frontend | 16 |
| Backend | 4 |
| **Total** | **20** |

Counts include individual DataProvider invocations and one UI infrastructure smoke test.

### Frontend scenarios

| Class | Coverage | Invocations |
| --- | --- | ---: |
| `UiInfrastructureSmokeTest` | Browser initialization and opening DemoQA | 1 |
| `WebTablesTest` | Add valid employee; reject missing first name; reject invalid email; edit; delete; search existing employee; search non-existing employee | 7 |
| `WebTablesDataDrivenTest` | Minimum/maximum age (0/99); minimum/maximum salary (0/9,999,999,999); missing department; email without domain | 6 |
| `UploadDownloadTest` | Upload TXT file and verify displayed filename; download JPEG and verify file existence, non-empty content and JPEG signature | 2 |

The UI tests cover positive and negative scenarios, boundary value analysis and equivalence partitioning. Rejected records are checked for absence from the table, alongside relevant field validation. Search, edit and delete tests exercise additional table behavior beyond the minimum assignment scope.

### Backend scenarios

The positive `BookCollectionFlowTest` covers the complete lifecycle:

| Step | HTTP request | Expected status / validation |
| --- | --- | --- |
| Create user | `POST /Account/v1/User` | 201; user ID, username and empty collection |
| Authenticate | `POST /Account/v1/GenerateToken` | 200; success status and non-empty token |
| Retrieve books | `GET /BookStore/v1/Books` | 200; select two distinct ISBNs |
| Add book | `POST /BookStore/v1/Books` | 201 |
| Verify addition | `GET /Account/v1/User/{userId}` | 200; collection contains the added ISBN |
| Replace book | `PUT /BookStore/v1/Books/{isbn}` | 200 |
| Verify replacement | `GET /Account/v1/User/{userId}` | 200; replacement ISBN present, original removed |
| Remove book | `DELETE /BookStore/v1/Book` | 204 |
| Verify removal | `GET /Account/v1/User/{userId}` | 200; collection empty |
| Cleanup | `DELETE /Account/v1/User/{userId}` | 204 |

`ApiNegativeTest` covers three independent negative scenarios:

| Scenario | Expected behavior |
| --- | --- |
| Registration with invalid password | HTTP 400, error code `1300`, password-related message |
| Authentication of unknown user | HTTP 200, application status `Failed`, null token and authorization failure message |
| Request with invalid token | HTTP 401, error code `1200`, unauthorized message |

The unknown-user case deliberately expects HTTP 200 because DemoQA communicates the authentication failure in the response body. Both transport-level and application-level outcomes are validated.

## 2. Technology stack

| Technology | Version / role |
| --- | --- |
| Java | 21 |
| Maven | Build, dependency and profile management |
| Selenium WebDriver | 4.35.0 — UI automation |
| TestNG | 7.11.0 — test execution, lifecycle, DataProviders and listeners |
| REST Assured | 5.5.6 — REST API automation |
| Jackson | 2.19.2 — JSON serialization |
| Maven Surefire | 3.5.4 — TestNG suite execution and reports |
| SLF4J / Logback | 2.0.17 / 1.5.21 — centralized logging |
| Allure TestNG / Maven plugin / report generator | 2.29.1 / 2.15.2 / 2.29.0 |
| Git / GitHub Actions | Version control and CI |

## 3. Architecture

Frontend and backend are separate test layers in one Maven project. Shared configuration and execution logging are independent of both layers.

```text
.github/workflows/
  ci.yml
src/test/
  java/com/demoqa/
    config/
      ConfigManager.java
    frontend/
      core/        # BaseUiTest, DriverFactory, BasePage, ElementActions
      data/        # EmployeeFactory, EmployeeDataProvider
      models/      # Employee, EmployeeField
      pages/       # WebTablesPage, UploadDownloadPage
      tests/       # UI smoke, functional and data-driven tests
    backend/
      core/        # ApiSpecifications, ApiLoggingFilter
      clients/     # AccountClient, BookStoreClient
      data/        # ApiTestData
      models/      # UserCredentials
      tests/       # BookCollectionFlowTest, ApiNegativeTest
    listeners/     # TestExecutionListener
  resources/
    config.properties
    logback-test.xml
    allure.properties
    files/test-upload.txt
    suites/
      testng-fe.xml
      testng-be.xml
      testng-all.xml
pom.xml
.gitignore
README.md
```

### Frontend design

- `DriverFactory` creates Chrome, Firefox or Edge drivers, configures headless mode, downloads and timeouts, and manages the driver lifecycle using `ThreadLocal`.
- `BaseUiTest` manages per-test setup and teardown through TestNG lifecycle annotations.
- `BasePage` and `ElementActions` centralize reusable Selenium operations, including clicking, typing, reading values and waiting for elements.
- `WebTablesPage` and `UploadDownloadPage` encapsulate page locators and interactions using Page Object Model (POM).
- Tests contain scenarios and assertions rather than low-level browser interactions.
- Explicit waits are used for element readiness and relevant state changes; implicit waits are disabled.

### Backend design

- `ApiSpecifications` centralizes the base URL, JSON request configuration and reusable expected-status response specifications.
- `AccountClient` and `BookStoreClient` encapsulate endpoint paths, request construction and authentication.
- `ApiLoggingFilter` records HTTP methods, endpoint paths, response status and duration.
- `ApiTestData` generates user credentials; `UserCredentials` represents the request data.
- Test classes orchestrate scenarios and verify HTTP responses and business state.

### Shared design

`ConfigManager` loads properties and permits JVM system-property overrides. `TestExecutionListener` records test lifecycle events and configuration failures. The design favors separation of concerns, single responsibility, encapsulation, composition and reuse over unnecessary abstraction. Browser implementations are accessed through the common `WebDriver` interface.

## 4. Prerequisites

- JDK 21, with `JAVA_HOME` configured appropriately.
- Apache Maven 3.9.x, or an IDE with bundled Maven (e.g. IntelliJ IDEA).
- A supported browser for UI tests: Chrome (default), Firefox or Edge.
- Internet access to DemoQA and Maven repositories; Selenium Manager may need access to browser driver distribution servers.
- Git and repository access when cloning from GitHub.

No local application server, database or existing DemoQA account is required. API users are generated by the tests. Selenium Manager handles driver discovery and provisioning when required.

## 5. Getting started

Clone the repository (authenticate if access is restricted):

```bash
git clone https://github.com/pavleStojanovic2806/demoqa-automation-framework.git
cd demoqa-automation-framework
```

Verify the environment:

```bash
java -version
mvn -version
```

Execute commands from the repository root.

## 6. Running tests

| Scope | Command | Expected invocations |
| --- | --- | ---: |
| All tests (default) | `mvn clean test` | 20 |
| Frontend only | `mvn clean test -Pfe` | 16 |
| Backend only | `mvn clean test -Pbe` | 4 |

Use one profile at a time. To execute both layers, use the default suite without selecting either profile; both profiles set the same suite property and are not intended to be combined.

In IntelliJ IDEA, reload the Maven project, select the `fe` or `be` profile in the Maven tool window and run `Lifecycle > clean`, then `Lifecycle > test`. Deselect both profiles to run the entire suite. Custom commands can also be entered through Execute Maven Goal (omit the leading `mvn`).

The Maven/TestNG XML suites are the recommended entry point because they register the shared execution listener. Direct IDE execution of a single Java test may not activate that listener.

## 7. Configuration and cross-browser execution

Default configuration (`src/test/resources/config.properties`):

```properties
base.url=https://demoqa.com
browser=chrome
headless=true
explicit.wait.seconds=10
page.load.timeout.seconds=30
download.directory=target/downloads
```

System properties take precedence over file values. For example:

```bash
mvn clean test -Pfe -Dbrowser=chrome
mvn clean test -Pfe -Dbrowser=firefox
mvn clean test -Pfe -Dbrowser=edge
mvn clean test -Pfe -Dbrowser=firefox -Dheadless=false
mvn clean test -Pfe -Dexplicit.wait.seconds=20
```

Browser-specific options configure automatic downloads into the shared download directory. Backend tests do not require a browser.

## 8. Test data and cleanup

- UI employee models, factories and TestNG DataProviders separate test data from test logic. Boundary values and invalid inputs are supplied through reusable datasets.
- API usernames use UUID-based values to reduce collisions with other executions. Authentication tokens and user IDs are obtained dynamically from responses.
- Each UI test receives its own browser session, which is closed during teardown. Web Tables scenarios are isolated through fresh sessions rather than relying on a shared sequence of test methods.
- Download tests remove stale files before downloading, wait for completion and remove generated files during cleanup, including known temporary download variants.
- API tests delete created test users in `@AfterMethod(alwaysRun = true)` when a user ID and valid token are available. Cleanup responses are validated and logged.

The positive book lifecycle remains one test because its operations intentionally depend on the state created by the preceding steps.

## 9. Logging and reporting

| Output | Location / access |
| --- | --- |
| Execution logs | Console and `target/logs/automation.log` |
| Surefire reports | `target/surefire-reports/` |
| Raw Allure results | `target/allure-results/` |
| Allure HTML report | `mvn allure:report` (normally `target/site/allure-maven-plugin/`) |
| Interactive Allure report | `mvn allure:serve` |

Example:

```bash
mvn clean test
mvn allure:serve
```

Alternatively, run `allure:report` to generate the report without starting the local report server. In IntelliJ IDEA, the goals are available under Maven > Plugins > allure. Do not run `clean` between test execution and report generation, as it removes the results.

SLF4J/Logback records WebDriver initialization and shutdown, test lifecycle, configuration failures, HTTP request/response metadata and cleanup operations. HTTP bodies, authorization headers and tokens are intentionally excluded from custom API logging. Standard assertion messages and generated reports may still contain response values; review them before sharing externally.

## 10. Continuous integration

The GitHub Actions workflow is defined in [`.github/workflows/ci.yml`](.github/workflows/ci.yml). It runs automatically on push and pull request events and supports manual execution through `workflow_dispatch`.

Two independent jobs run on Ubuntu 24.04 with Temurin JDK 21 and Maven dependency caching:

- **Frontend Tests:** `mvn -B clean test -Pfe -Dbrowser=chrome -Dheadless=true`
- **Backend Tests:** `mvn -B clean test -Pbe`

Surefire reports, raw Allure results and logs are uploaded as separate `frontend-test-results` and `backend-test-results` artifacts, including when a preceding test step fails, if files are available. Retention is seven days. Download artifacts from the relevant run in the repository's [Actions tab](https://github.com/pavleStojanovic2806/demoqa-automation-framework/actions).

The workflow implements continuous integration for the test framework. No deployment stage is included because DemoQA is externally hosted and this project does not deliver an application for deployment.

## 11. Assignment requirements traceability

| Requirement | Implementation |
| --- | --- |
| Valid and invalid Web Tables records, data/error validation | `WebTablesTest`, `WebTablesDataDrivenTest` |
| At least two positive and two negative FE scenarios | Functional and data-driven UI tests |
| File upload and download validation | `UploadDownloadTest`, `UploadDownloadPage` |
| POM, reusable wrappers, waits and driver management | Frontend `pages` and `core` packages |
| Complete API book collection flow | `BookCollectionFlowTest` |
| At least three negative API scenarios | `ApiNegativeTest` |
| GET, POST, PUT and DELETE | `AccountClient`, `BookStoreClient` |
| Centralized API configuration and response validation | `ApiSpecifications`, REST Assured assertions |
| Separate API communication and test logic | Backend `clients` and `tests` packages |
| Maven project, independently runnable FE and BE | Maven profiles and separate TestNG suites |
| Git and documentation | Commit history and this README |
| Optional: test data management | Factories, models, DataProviders, UUID usernames |
| Optional: automated cleanup | TestNG teardown, user deletion, downloaded file removal |
| Optional: parameterization | TestNG DataProviders and runtime properties |
| Optional: logging and reporting | SLF4J, Logback, listener, API filter, Surefire, Allure |
| Optional: cross-browser support | Chrome, Firefox and Edge |
| Optional: CI/CD integration | GitHub Actions CI with test artifacts; no deployment required |

## 12. Validation results

The following results were recorded during development:

| Environment / execution | Result |
| --- | --- |
| Local Windows — full suite | 20 test invocations passed |
| Local Windows — Chrome headless | 16/16 FE invocations passed |
| Local Windows — Firefox headless | 16/16 FE invocations passed |
| Local Windows — Edge headless | 16/16 FE invocations passed |
| Browser override via Maven property | Successfully selected Firefox over configured Edge |
| Local Allure report | Successfully generated and served |
| GitHub Actions — Ubuntu 24.04 | Both FE and BE jobs succeeded; both artifact packages produced |

The first CI run completed in approximately 1 minute 40 seconds. These are recorded development results, not a guarantee that a future run against the external application will succeed.

## 13. Known limitations and design decisions

- DemoQA is a public external application. Network outages, changes to its UI/API, advertisements, throttling or shared environment state may affect execution.
- Cleanup is best-effort when prerequisites are unavailable: if a user is created but token generation fails, automated deletion cannot proceed and a warning is logged. No automatic reauthentication is attempted. A failed delete operation is reported as a configuration failure.
- UI download tests validate the expected file and JPEG signature, not complete byte-for-byte content or visual correctness. The upload test validates the UI's displayed filename, not persistent server-side storage.
- Download cleanup uses a common directory and known filenames. Parallel UI execution is intentionally not configured; it would require isolated download directories and test data per invocation.
- CI uses Chrome only; Firefox and Edge were validated locally. No Selenium Grid or remote browser infrastructure is configured.
- Browser/driver and Selenium CDP version differences may produce warnings. Direct CDP functionality is not used by these tests.
- Reporting captures standard test results and logs; automatic screenshots, full HTTP payload attachments and deployment are intentionally out of scope.
- The framework targets the assignment scenarios rather than exhaustive coverage of every DemoQA feature. It does not include performance, security or accessibility testing.

No mandatory assignment functionality is intentionally left unfinished. All six optional areas are addressed within the scope described above.

## 14. Repository hygiene

Source code, Maven configuration, TestNG suites, workflow configuration and reporting settings are version-controlled. Generated `target/` outputs, downloaded `.allure/` tooling and local IDE files are excluded from Git. Authentication tokens used for GitHub access must never be committed.

## 15. Author and development approach

Pavle Stojanovic — QA Automation Assignment.

The framework was developed incrementally: manual exploration, scenario selection, Maven setup, reusable infrastructure, FE and BE automation, stability and cleanup improvements, logging/reporting, cross-browser validation and CI integration. AI assistance was used during development, consistent with the assignment's permitted use of AI tools.
