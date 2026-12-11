# Verification baseline

Run `.\mvnw.cmd clean test` in PowerShell, or Maven Lifecycle → test in IntelliJ. Surefire discovers JUnit 5 tests ending in `Test`. Generated reports live under ignored `target/surefire-reports/`.

The current resource test checks that the CSS required by window creation is on the runtime classpath. It starts no JavaFX toolkit. It is a build baseline check, not evidence of completed pet rules or acceptance coverage.

## Setup verification — December 11, 2026

| Check | Result |
| --- | --- |
| Installed JDK and bundled Maven versions inspected | Passed: Temurin 25.0.4.1, IntelliJ bundled Maven 3.9.16 |
| Wrapper build and JUnit discovery | Pending execution |
| JavaFX window launches outside IntelliJ | Pending execution |
| Check setup changes the status text | Pending execution |
| Closing the window ends the run successfully | Pending execution |
| IntelliJ project import and Maven run | Pending execution |

Gameplay unit tests and application/GUI acceptance tests are pending. Their boundary cases, recovery scenarios and recording format remain in [plan Section 7](PART1_PLAN.md#7-verification-plan). Do not treat dependency download, compilation or the setup button as acceptance of gameplay requirements.
