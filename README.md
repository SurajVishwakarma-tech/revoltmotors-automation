# Revolt Motors Selenium Automation Framework

Layered browser automation framework for the Revolt Motors UAT login and customer registration journeys. Built with Java 17, Selenium 4, TestNG, Gradle, ExtentReports, Page Object Model, and PageFactory.

## Architecture

- `com.automation.config` — property, environment-variable, and JVM-property configuration
- `com.automation.driver` — per-thread browser lifecycle and browser options
- `com.automation.base` — shared page interactions and test setup/teardown
- `com.automation.pages` — PageFactory page objects and UI actions
- `com.automation.utils` — screenshot capture and run cleanup
- `com.automation.tests` — journey and validation tests
- `com.automation.listeners` — TestNG lifecycle hooks and ExtentReports output

Tests begin at the configured home page and exercise:

- Home page account link → `/signin`
- Sign-in page controls and registration link → `/signup`
- Registration form controls, dependent State/City selection, and return-to-sign-in link
- Empty sign-in and registration submissions
- Optional configured valid/invalid sign-in and registration flows

## Prerequisites

- JDK 17+
- Gradle 8+
- Chrome, Firefox, or Edge installed

Selenium Manager resolves the browser driver. No driver binary needs to be checked into the project.

## Run

From this directory:

```powershell
gradle clean test
```

The TestNG suite is in `testng.xml` and runs test classes in parallel (three browser sessions by default). A fresh screenshot is captured for each executed test and attached to ExtentReports. Previous framework screenshots are cleared at suite start and new images are saved under `reports/screenshots/`.
If another process or OneDrive locks the default `build/` output, use `gradle -PbuildDirOverride="$env:TEMP\\revolt-selenium-gradle-build" test` or the VS Code test task, which uses a temporary build directory.

## Configuration and test data

Defaults are in `src/main/resources/config.properties`. Override any property with a JVM property (`-Dtest.username=...`) or a correspondingly named environment variable (`TEST_USERNAME=...`). Keep real credentials out of source control.

Positive password sign-in is skipped unless `test.username` and `test.password` are configured. The invalid-password scenario is skipped unless `test.negativeCredentials.enabled=true`, `test.username`, and `test.invalidPassword` are provided. Use a dedicated test account and avoid repeated failed attempts against shared accounts.

Account creation is disabled by default because it persists an account and sends an OTP. To opt in, set `test.registration.enabled=true` and provide `test.registration.name`, `test.registration.mobile`, `test.registration.email`, `test.registration.state`, `test.registration.city`, `test.registration.password`, and a valid `test.registration.otp`. This initial framework expects the OTP to be supplied by an authorized test process; it does not read SMS or email.

Do not use production accounts or personal data. Tests that require credentials, OTP, or account creation are not run against the UAT site unless explicitly configured.

## Extending the framework

Add a PageFactory page object for each new page. Initialize its locators in the page constructor, keep UI actions and page validations in the page class, then instantiate and assert against those page objects in TestNG tests. Keep browser setup, waits, reporting, and test data outside page classes.
