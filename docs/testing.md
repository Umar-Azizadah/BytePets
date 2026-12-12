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

## Step 9 integrated verification — December 11, 2026

Verified the committed application in a fresh local clone at `target/step9-checkout`, outside IntelliJ. Initial source `c72fa7b`; final source **`9e97477e2612b9191d86bca305f30eb307a7348e`**. The latter fixes a clipped replacement warning and adds assertions to the existing confirmation tests; no gameplay or architecture change. The final checkout was clean. JDK 25 and Maven wrapper 3.9.16 used cached dependencies.

Commands from that checkout:

```powershell
.\mvnw.cmd -o -B clean test
# For isolated GUI saves, set this only in the verification shell:
$env:JAVA_TOOL_OPTIONS = '-Duser.home=C:/Users/umara/BytePets/target/step9-player'
.\mvnw.cmd -o -B '-Dmaven.repo.local=C:\Users\umara\.m2\repository' javafx:run
```

Final clean build: **203 cases, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS**. This includes 31 application and six JavaFX acceptance cases. The first clean run on c72fa7b also passed; rerunning after the warning fix was necessary. All three standalone runs closed normally with BUILD SUCCESS/exit 0. Offline Maven mode verifies use of cached build dependencies; it does not claim that Windows networking was disabled. Default player saves were untouched.

| Check | Actual result / acceptance evidence |
| --- | --- |
| S9-01 — complete automated suite | AC-01–09 boundaries, exact effects/bonuses, both-character recovery, notifications, defensive snapshots/layers, failures, Undo, adoption confirmation and persistence passed in the clean clone. Existing expected observer/JavaFX test warnings remain non-fatal. |
| S9-02 — standalone Oshawott | Adopted Wave; displayed defaults 35/60/75/20. Feed produced hunger10/happiness65/coins15; Training produced hunger25/happiness85/energy55/coins22 (+7). Free Sleep produced energy85/hunger35; Undo restored energy55/hunger25 and prior successful message. Hat/Bow rendered; Undo availability matched history. |
| S9-03 — actual process restart | Explicit Save of customized Wave, close JVM, launch again, Continue saved game. Restored hunger25/happiness85/energy55/coins22, both accessories and prior message; derived Happy, Undo disabled. Fixed build also loaded the same slot successfully. AC-08/11. |
| S9-04 — standalone Kirby | Displayed 50/80/60/20 defaults; Feed produced hunger20/happiness85/coins15 (−30 hunger). Gentle Play produced hunger25/happiness90/energy55/coins17. Replacement adoption did not overwrite Wave's disk save. |
| S9-05 — rejected load | Replaced only the isolated test slot with version2; Load displayed unsupported-version feedback and retained Kirby's stats and available Undo. Missing/malformed data and staged-write failure also passed automated tests. AC-07/08. |
| S9-06 — worst-case GUI recovery | Loaded a documented Kirby fixture (energy0/coins0/hunger100/happiness100). Feed rejected; Tired blocked play. Four free Sleeps reached energy100; Hungry blocked Training with clear text and preserved Undo. Five Gentle Plays reached coins10/energy75 despite hunger100/happiness100. Two feeds reached coins0/hunger40/Happy; Training then succeeded (coins6/energy55/hunger55). No Undo/Load/replacement during the recovery sequence. Both types' exact recovery paths passed integrated session tests. AC-04/05/10. |
| S9-07 — keyboard, layout and confirmation | Native Tab/Shift+Tab moved focus, Space toggled Hat/Bow and invoked Play/Undo, arrows selected the Strategy, and nickname Enter opened confirmation. Both pastel screens, meters/numbers, text feedback and focus outlines inspected at the intended window size. A clipped warning was found, fixed in 9e97477, and visually rechecked; Cancel then Back retained Wave's saved view. AC-09/10. |
| S9-08 — design/repository review | Seven pattern mappings agree with code; domain/application remain free of JavaFX and domain free of file I/O. Activity/architecture diagrams now describe immediate Sleep and visual-only playback with actual sprite assets. The original assignment is ignored and absent from tracked history; verification output and isolated saves remain ignored. |

Native GUI checks used the Computer Use skill, not IntelliJ automation. Logs remain ignored at `target/step9-clean-test.log`, `target/step9-final-clean-test.log` and `target/step9-run1.log` through `step9-run3.log`; final Surefire reports are in the clone's `target/surefire-reports/`.

Step 9 functional verification passes. `part1-initial` preserves this application with the verification documentation; the tag's source/build inputs match 9e97477. Asset author/source/license confirmation remains a submission/redistribution item in [assets.md](assets.md); refactoring and final-version/fresh-checkout revalidation remain later roadmap steps. These checks do not claim exhaustive human usability testing or inspection of every intermediate sprite frame.

Local annotated tag: `part1-initial` → `05f3a10f53e4447f0f33b71559c343dd47e3ddc3`. Publication to the existing GitHub remote is pending explicit user approval after automatic approval review rejected that transfer. No branch/tag push occurred; the baseline tag is unchanged.

## Step 10 refactoring regression verification — December 11, 2026

Verified source: `ed50a132be5a9c754cfea3d03238e39aa398d365`, including controller extraction commit `4aae9c7`. Terminal `.\mvnw.cmd -o -B clean test`, JDK 25: **203 cases, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS**. Existing cases were strengthened, so the count is unchanged. The first attempt failed only during Maven clean on read-only objects in the disposable Step 9 clone; no tests ran then. Removed that generated checkout and reran clean/test successfully. Logs: ignored `target/step10-clean-attempt.log`, `target/step10-test.log`, and `target/surefire-reports/`.

The six JavaFX acceptance cases still pass. The both-character scenario additionally checks typed/default/non-editable activity selection, both cell labels, exact Strategy effects/bonuses and corresponding clips. New Pet → Back → Play applies one action and emits one event. Existing dialog cancellation/readability, failed action/load with retained history, Undo, accessories, persistence, loaded mood and animation completion remain covered. The unchanged domain/application suites retain exact rules, thresholds, recovery and notification evidence. No private-method tests or new dependency were added.

Focused `.\mvnw.cmd -o -B javafx:run` opened the refactored application outside IntelliJ. Inspected the Gentle Play default, both dropdown labels and selected Training; closed the verification window normally with BUILD SUCCESS/exit 0. Log: ignored `target/step10-run.log`. No Save/Load or player-save modification occurred; the unrelated existing BytePets window was left open. This was a focused rendering check, not a repeat of Step 9's full native acceptance.

Class UML was updated/rendered/inspected for the new UI mapping; other diagrams did not change. [refactoring.md](refactoring.md#step-10-implementation-evidence--december-11-2026) records before/after commits and benefits. The local initial tag remains at 05f3a10; no final tag, push or Step 11 work was performed.

## Step 11 final verification — December 11, 2026

Fresh local checkout of **`b336fee92b8568c4465c14eb2c068baa7a1508f1`**, JDK 25, Maven wrapper 3.9.16. Executed `.\mvnw.cmd -o -B clean test`: **203 cases, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS**. This includes 31 application and six JavaFX acceptance cases covering the final refactoring and existing gameplay/persistence contracts. Offline mode used cached dependencies; no new environment or dependency was introduced.

Executed `.\mvnw.cmd -o -B javafx:run` from that checkout. Terminal process checks identified exactly the checkout's application JVM, confirmed its BytePets title and nonzero window handle, requested graceful close and observed JVM exit. Maven returned BUILD SUCCESS/exit 0. No Computer Use, UI input, visual inspection, Save/Load or player-save modification was performed in this step. Step 9's native/restart evidence and Step 10's focused rendering check remain historical evidence, rather than being claimed as new checks.

Reviewed final architecture/pattern mappings and all five UML sources/previews against the implemented design; SVG XML and local documentation links validated. Only stale status/storage prose required correction; no diagrams were regenerated and no application/build inputs changed. The original assignment remains excluded. Logs/reports are ignored under `target/step11-test.log`, `target/step11-run.log`, `target/step11-launch-check.log` and `target/step11-reports/`. The temporary checkout was removed after preserving reports to avoid leaving read-only Git objects in Maven's build directory.

Local annotated `part1-final` preserves the verified application plus this final documentation; its application/build inputs match b336fee. `part1-initial` remains at 05f3a10. No tag/branch publication was attempted; the earlier GitHub-transfer approval is still pending. Asset attribution and video/submission preparation remain outstanding; Step 12 has not begun. The developer's untracked `docs/video-guide.md` was left unchanged and is outside the final tag.
