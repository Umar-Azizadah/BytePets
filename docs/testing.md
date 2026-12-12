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

## Step 5 unit verification — December 11, 2026

Executed `.\mvnw.cmd -o -B test` with JDK 25: **99 tests, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS**. The earlier 53 cases passed alongside 46 new cases; no JavaFX toolkit or IDE run was needed.

| New suite | Cases | Specification evidence |
| --- | ---: | --- |
| `PetMoodTest` | 15 | AC-04 energy20/21, hunger69/70 and combined-threshold precedence; concrete State permissions; distinct response tones; initial mood; automatic updates after play/sleep/feed |
| `PetPlayTest` | 29 | AC-03 exact effects/bonuses and clamping; AC-04 rejection preserves complete data and validation is read-only; AC-05 specified worst-case and representative-state recovery for both types; strategy switching; null input and coin-overflow protection |
| `PlayStrategyTest` | 2 | Exact independent Strategy costs/effects and nonnegative effect values |

The recovery tests use real Pet operations: rest to full, five Gentle Plays, two feeds, then successful Training. They cover zero coins/energy with hunger/happiness100 without Undo/Load/replacement. Session-level AC-05 and all UI acceptance remain pending. To test the energy-cost branch independently of State permission, a test-only Strategy costs 30 energy: a Happy pet with 29 is rejected unchanged; 30 succeeds. It is not a third gameplay activity.

Class, Activity, Sequence and architecture sources/previews were synchronized with Step 5; Use Case goals are unchanged. Rendered SVGs with standalone PlantUML 1.2026.10, then inspected local PNG previews; no application dependency was added. Renderer syntax/render checks passed. The integer-capacity guard rejects rewards that cannot fit the existing int coin balance before mutation; Feed can free capacity. This protects invariants without altering ordinary activity values.

Three patterns are implemented: Factory Method, State and Strategy. Command/Memento/Observer, history and notifications remain Step 6. These results do not claim session/GUI acceptance or a complete initial application.
