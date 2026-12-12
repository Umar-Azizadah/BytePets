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

## Step 6 unit and application acceptance verification — December 11, 2026

Final `.\mvnw.cmd -o -B test` with JDK 25: **138 tests, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS**. This includes the prior 99 cases, 24 new unit cases and 15 application acceptance cases. The initial 132-case run also passed; the final run followed expansion of session recovery fixtures. No IDE/JavaFX checks or completed implementation steps were repeated.

| New suite | Cases | Specification evidence |
| --- | ---: | --- |
| `CommandManagerTest` | 17 | Every core command for both characters; read-only validation; exact Undo after clamping/bonuses; latest-success-only history; failure/no-op/late rejection preservation; receiver checks and mood restoration (AC-07) |
| `PetMementoTest` | 3 | Snapshot stability across later changes/reuse, original message/mood restoration, foreign-originator/null rejection |
| `PetSessionObserverTest` | 4 | One completed view per change; duplicate subscription/removal; retained views stay unchanged; removal during dispatch; callback failure does not invalidate a committed action (AC-02) |
| `PetSessionAcceptanceTest` | 15 | Real session/commands/history/observer flows: character adoption, recovery from worst-case and representative fixtures, rejection/no-op Undo preservation, replacement confirmation/history reset, unavailable actions and stale-command rejection (AC-01/02/05/07/09 portions) |

The observer-error test deliberately throws one callback exception, so one logged `WARNING: Pet listener failed` is expected; the action succeeds and the next listener still receives the completed view. Full local output is in ignored `target/step6-test.log`, and Surefire XML/text reports remain under `target/surefire-reports/`.

Only Class and Sequence UML sources/previews changed: concrete command/view APIs, session-owned command construction, opaque snapshots and Undo availability before notifications. Both rendered successfully with the existing standalone PlantUML tool and their PNG previews were visually inspected. Other diagram sources/previews were left untouched.

Six design patterns are now implemented. Accessory commands, defensive accessory copies/appearance restoration and Decorator are Step 7, alongside persistence. GUI acceptance, save/load acceptance and the complete initial-implementation tag remain pending. No runtime or test dependency was added.

## Step 7 unit and application acceptance verification — December 11, 2026

Executed `.\mvnw.cmd -o -B test` with JDK 25: **195 tests, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS**. The previous 138 cases passed alongside 41 new unit and 16 new application acceptance cases (31 application acceptance cases overall).

| New suite | Cases | Specification evidence |
| --- | ---: | --- |
| `PetAppearanceTest` | 3 | Base and individual appearances for both types, recursive decorator delegation and immutable layers (AC-06) |
| `PetAccessoryTest` | 5 | Free customization at boundary stats, no-op validation, defensive snapshots/loaded selections/view collections (AC-06/07) |
| `PetCustomizationAcceptanceTest` | 4 | Fixed Base → Hat → Bow order regardless of selection order, removal/Undo, exact messages and notification/history behavior (AC-06/07) |
| `PetSaveRepositoryTest` | 33 | Unicode round trips, all nine fields, repeated replacement, missing/invalid fields, malformed UTF-8/Properties, accessory normalization, staged-write and invalid-parent failures (AC-08) |
| `PetPersistenceAcceptanceTest` | 12 | Fresh-session round trips and character bonuses, successful/failed Load history/events, failed Save preservation, explicit-save adoption behavior and empty-session handling (AC-08/09) |

Tests use temporary paths, never the player's default save. A reproducible UTF-8 encoding failure verifies that a failed staging write leaves the previous bytes usable and cleans up its temporary file. Repeated atomic replacement passed on this Windows filesystem. The unsupported-atomic-move branch is guarded conservatively but was not forced in tests. Fresh backend sessions verify persistence independently of the current model; actual GUI/process-restart acceptance remains pending.

Only Class and Sequence UML sources/previews changed to reflect accessory snapshots, decorated view layers and repository/session APIs. Rendered with the existing PlantUML tool and visually inspected PNG previews. No build dependency, gameplay rule or other diagram changed. All seven patterns now have backend implementations; Step 8 integrates the gameplay UI. Full test output is in ignored `target/step7-test.log` and Surefire reports in `target/surefire-reports/`.

## Step 8 JavaFX verification — December 11, 2026

Final terminal command: `.\mvnw.cmd -o -B test` with the configured JDK 25. **203 cases, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS**. The prior 195 cases passed with six new JavaFX acceptance cases and two sprite-boundary cases. Earlier 201-case and focused four-case UI runs also passed; inspection then prompted a smaller adoption preview, a window-fit assertion, adjusted sleeping accessory anchors and additional mood/playback checks.

| Suite/check | Evidence |
| --- | --- |
| `PetUiAcceptanceTest` — two character cases | Actual JavaFX Stage/controls on the FX thread: initial layout fits; selection/name errors; nickname Enter handler; feed/both plays/sleep; decorated accessories; Undo/prior message; Save/Load/history reset; Back; canceled/confirmed replacement and unchanged disk save |
| `PetUiAcceptanceTest` — failure case | Missing Load on adoption and pet screens; blocked play preserves model/history and displays reason; subsequent Undo renders restored values |
| `PetUiAcceptanceTest` — playback case | A real Timeline changes the ImageView viewport; Sleep effects are immediate; playback returns to idle without further model mutation |
| `PetUiAcceptanceTest` — two mood cases | Temporary saved boundary fixtures load Tired; free Sleep works; rendering selects Hungry; Training rejects unchanged; Gentle Play earns coins and starts its visual clip |
| `SpriteFramesTest` — two cases | Both supplied sheets decode with transparency; every clip viewport lies inside its source image |
| Visual inspection | Rendered adoption, both decorated pet screens and seven first-frame clip previews per character inspected; no image/background editing. Adoption overflow and Oshawott sleeping Hat overlap corrected before final run |

These tests open short-lived windows from Maven and use temporary saves; no IntelliJ control, external test library or gameplay change was needed. Screenshots/contact sheets are ignored under `target/ui-review/`; log: `target/step8-test.log`. Existing observer-failure warning is deliberate. JavaFX also reports its test-classpath/unnamed-module and native-access warnings; the UI tests complete successfully. Production Maven launch retains its existing module native-access option.

Control-level tests and rendered-image inspection do not claim full manual keyboard traversal, every intermediate animation frame, actual process-restart persistence or fresh-checkout acceptance. Those remain Step 9. Source review confirms native keyboard-focusable controls/default Adopt button, visible focus CSS and numeric/text feedback; animations contain no session/domain mutation. Only Class/Sequence diagrams require changes for presentation participants and visual-only playback; the other diagram sources/previews remain untouched. No initial tag or refactoring was performed.
