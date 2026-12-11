# Verification baseline

Run `.\mvnw.cmd clean test` in PowerShell, or Maven Lifecycle → test in IntelliJ. Surefire discovers JUnit 5 tests ending in `Test`. Generated reports live under ignored `target/surefire-reports/`.

The current resource test checks that the CSS required by window creation is on the runtime classpath. It starts no JavaFX toolkit. It is a build baseline check, not evidence of completed pet rules or acceptance coverage.

## Setup verification — December 11, 2026

| Check | Result |
| --- | --- |
| Installed JDK and bundled Maven versions inspected | Passed: Temurin 25.0.4.1, IntelliJ bundled Maven 3.9.16 |
| Wrapper build and JUnit discovery | Passed: `.\mvnw.cmd -o -B clean test`; 1 test, 0 failures/errors/skips |
| JavaFX window launches outside IntelliJ | Passed: visually inspected the Maven-launched setup window |
| Check setup changes the status text | Passed: in a fresh IDE-launched window, clicked Check setup; the initial message changed to “It works! JavaFX responds to your clicks.” |
| Closing the window ends the run successfully | Passed: closed the Maven-launched window; Maven reported BUILD SUCCESS and exit code 0 |
| IntelliJ Maven import and JDK alignment | Passed: loaded pom.xml as a Maven project; changed Project SDK from OpenJDK 27 to Temurin 25 and language level to SDK default; importer and runner both use Project JDK; Maven home uses the wrapper |
| IntelliJ Maven Lifecycle → test | Passed: 1 test, 0 failures/errors/skips; Surefire report refreshed at 07:09 on December 11, 2026 |
| IntelliJ JavaFX launch, fresh button click and shutdown | Passed: Maven Plugins → javafx → javafx:run opened the window; button responded; closing the window produced BUILD SUCCESS in IntelliJ |

Gameplay unit tests and application/GUI acceptance tests are pending. Their boundary cases, recovery scenarios and recording format remain in [plan Section 7](PART1_PLAN.md#7-verification-plan). Do not treat dependency download, compilation or the setup button as acceptance of gameplay requirements.
