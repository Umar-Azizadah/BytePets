# Verification baseline

Run `.\mvnw.cmd clean test` in PowerShell, or Maven Lifecycle → test in IntelliJ. Surefire discovers JUnit 5 tests ending in `Test`. Generated reports live under ignored `target/surefire-reports/`.

The resource check verifies the setup window's CSS; domain unit tests cover adoption and core Pet rules. These tests start no JavaFX toolkit. Application/GUI acceptance coverage will follow once the session and UI exist.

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

## Step 4 unit verification — December 11, 2026

Executed once with `.\mvnw.cmd -o -B test` using the configured JDK 25. Result: **53 tests, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS**. Counts include parameterized cases.

| Suite | Cases | Behavior verified |
| --- | ---: | --- |
| `ApplicationResourcesTest` | 1 | Existing stylesheet classpath check |
| `PetCreatorTest` | 16 | Exact character defaults, independent adoptions, trimming, 1/20-character boundaries, Unicode/emoji names and invalid names |
| `PetTest` | 36 | Constructor invariants, exact feed cost/effects, Kirby bonus, clamping, zero-hunger feeding, exact/insufficient coin boundaries, free rest at maximum hunger/zero coins, full-energy no-op, character responses and unchanged data on failure |

Only affected code was tested through Maven; completed IDE/JavaFX setup checks were not repeated. No new dependencies or test framework were added. This step implements domain operations; application/GUI acceptance, the full play/earn/feed recovery path, Oshawott's Training bonus, moods and undo are pending in their scheduled stages. The final test/acceptance scope remains in [plan Section 7](PART1_PLAN.md#7-verification-plan).
