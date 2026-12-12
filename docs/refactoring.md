# Refactoring evidence baseline

Refactoring will be developer-directed following the completion of the initial AI-generated application. The developer will evaluate the original implementation, select meaningful improvements, and document the reasoning behind each change. AI assistance may be used to implement and verify approved refactoring changes.

No post-baseline refactoring has occurred. `part1-initial` preserves the complete application after Step 9 verification: all 203 tests, standalone build/run and restart/load passed. Source commit `9e97477` includes the replacement-warning layout bug fix found during acceptance; this is a correction before the baseline, not evidence of later refactoring. [testing.md](testing.md) records the checks.

Preserve the first complete working application and its tests as part1-initial. Then inspect the actual generated code, make focused, justified refactoring commits and record before/after code references, the design benefit and relevant regression checks. Tag verified final work part1-final. Keep both tags and intervening history; do not manufacture poor initial code or describe feature development as refactoring.

The seven patterns and the intended commit sequence remain in [plan Sections 5 and 9](PART1_PLAN.md#9-github-and-refactoring-evidence). Pattern mappings and UML must follow the final code.

## Step 10 proposed refactoring plan

### 1. Extract controller setup and confirmation responsibilities into named methods

**Existing issue and current implementation.** In [PetController](../src/main/java/bytepets/ui/PetController.java), `onChanged(PetViewData)` both constructs the pet screen, installs every control handler and renders the received view. `adopt()` combines selection checking, detailed Alert layout/ownership, confirmation and the application call. The code works, but understanding an Observer callback requires reading all input wiring, and following adoption requires reading dialog presentation details. Several statements share lines, making these responsibilities harder to scan.

**Proposed improvement.** Extract private methods within the existing controller: `showPetView()` for the first-display transition, `bindPetActions()` for handler registration, and `confirmReplacement()` for the existing dialog and its result. Keep `onChanged` as an explicit “ensure pet view exists, then render” path; keep `adopt` as selection check, optional confirmation, session call and failure feedback. Expand touched multi-statement lines for readability. Preserve the current order of disposal, creation, binding, root replacement and rendering. No additional controller layer or event framework is needed.

**Justification and benefits.** Separates one-time input setup from repeated model rendering and names the existing confirmation responsibility. This makes it easier to review which code runs on every notification, change a handler or dialog independently, and explain the request-to-response flow. This is a modest Extract Method refactoring, not a claim that the controller violates domain boundaries.

**Patterns and behavior to preserve.** Observer remains `PetSession` → `PetListener.onChanged`; subscribe once and unsubscribe on close. Binding must occur once per newly created PetView, including a return from adoption. Commands and Mementos remain session-owned. Preserve synchronous rendering before successful action animation, failure-only feedback, Save feedback, cancellation, the full replacement warning and disposal of hidden sprite playback. Factory Method, State, Strategy and Decorator participants remain unchanged.

**Tests and specifications.** Reuse [PetUiAcceptanceTest](../src/test/java/bytepets/ui/PetUiAcceptanceTest.java), especially `bothScreensRouteActionsHistoryCustomizationAndFiles`, `failuresKeepScreenProgressAndHistory` and `animationReturnsToMoodWithoutFurtherMutation`. Its existing replacement-dialog assertions protect the warning layout. If needed, extend its existing navigation scenario to perform one action after Back and assert exactly one action's effects; avoid tests of private method structure. [PetSessionObserverTest](../src/test/java/bytepets/application/PetSessionObserverTest.java) retains notification regression coverage. Trace: [FR-02/08/09, NFR-02/04](requirements.md), [UC-01/06–08](use-cases.md), [AC-02/07–10](acceptance-criteria.md).

**UML impact.** No expected diagram changes: private extraction does not change participants, dependencies or the Training/Undo interaction in [Class](uml/class.puml) and [Sequence](uml/sequence.puml). Review these after implementation; do not regenerate diagrams just to show progress.

### 2. Replace activity label comparisons with a typed UI selection

**Existing issue and current implementation.** [PetView](../src/main/java/bytepets/ui/PetView.java) declares `ComboBox<String>` and populates `"Training"` and `"Gentle Play"`, defaulting to Gentle Play. The Play handler in `PetController.onChanged` checks `"Training".equals(...)` and uses the same boolean in separate ternaries to choose a concrete Strategy and an animation clip. Display text therefore doubles as activity identity, and the label/strategy/clip relationship is spread between two classes. Current supported selections work; this is maintenance coupling, not an observed gameplay defect.

**Proposed improvement.** Introduce one small package-private UI enum, for example `PlayActivity`, with exactly TRAINING and GENTLE_PLAY. Each value associates the existing concrete `PlayStrategy` with its existing `SpriteFrames.Clip`; derive the display label from `strategy.name()`. Use `ComboBox<PlayActivity>` with a cell renderer for that label and keep Gentle Play selected initially. The handler obtains the selected value and passes its strategy and clip to the existing `action` helper. Keep the combo non-editable and the same two displayed choices. No registry, reflection, new gameplay strategy or dependency is justified.

**Justification and benefits.** Keeps the three pieces of UI selection information together and removes presentation text from action dispatch. A label change cannot silently select another strategy. Java's type checking also catches accidentally supplying strings to the combo. The enum is a bounded UI mapping; numeric rules, bonuses and permissions stay in the existing domain classes.

**Patterns and behavior to preserve.** Strategy remains polymorphic through `PlayStrategy`, with the real TrainingStrategy and GentlePlayStrategy passed through PetSession to PlayCommand. State still decides permissions; the UI enum must not copy energy costs, effects, bonuses or mood rules. The clip remains visual feedback only and starts after a successful operation. Factory Method, Observer, Decorator, Command and Memento remain intact.

**Tests and specifications.** Update string selections in `PetUiAcceptanceTest` to typed selections. Strengthen its existing both-character scenario to assert the default Gentle Play choice, exact domain effects for each selected activity and the matching clip. Retain `loadedMoodAndRecoveryUseVisualClipsWithoutUiRules` and blocked-action/history assertions. Existing [PetPlayTest](../src/test/java/bytepets/domain/PetPlayTest.java) and [PetSessionAcceptanceTest](../src/test/java/bytepets/application/PetSessionAcceptanceTest.java) cover bonuses, restrictions and recovery; no domain test rewrite is expected. Trace: [FR-02–04/08, NFR-02/04](requirements.md), [UC-03](use-cases.md#uc-03-play), [AC-03–05/07/10](acceptance-criteria.md).

**UML impact.** After approval and implementation, update [Class](uml/class.puml) to show the UI enum and its selection/strategy/clip dependencies, since this adds a participant with a concrete responsibility. Update its SVG preview then. Sequence, Activity, Use Case and monolithic architecture flows remain valid; no new component or deployment boundary is introduced.

### Approval and later evidence

Both proposals preserve the seven patterns, exact gameplay rules and bonuses, recovery path, one-level undo, save format and monolithic architecture. The domain's repeated validation before execution is intentional protection for direct domain callers, not duplication to remove. The focused character checks and concrete repository already follow the approved design; additional bonus hierarchies or repository interfaces are not justified here.

Planned verification after implementation: run the documented `.\mvnw.cmd clean test` once for the selected changes, including the existing unit and JavaFX acceptance suites. Use `.\mvnw.cmd javafx:run` for a focused visual check if dialog or combo rendering changes. Record only commands and checks actually performed in [testing.md](testing.md); the baseline results above are historical evidence, not results from this review.
