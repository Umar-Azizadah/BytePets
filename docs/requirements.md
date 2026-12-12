# BytePets Part 1 requirements

This specifies remaining implementation and preserves the completed Steps 1–4 history. See the [project design specifications](architecture.md#project-design-specifications).

## Context and authority

One local player cares for one Oshawott or Kirby in a JavaFX desktop application. The professor requires a complete monolith, context/requirements/use cases/architecture/UML, at least seven justified patterns, actual AI instructions, unit AND acceptance tests, post-generation refactoring evidence, GitHub/setup instructions and a demonstrated request-to-response explanation. [Plan Section 1](PART1_PLAN.md#1-assignment-requirements-and-their-evidence) maps submission/video obligations.

Java/Maven/JavaFX, diagram types, characters and gameplay decisions are user-approved planning choices, not professor mandates. [Plan Section 2](PART1_PLAN.md#2-product-scope-and-proposed-behavior) is authoritative for exact defaults, deltas, bonuses, thresholds and recovery; do not maintain competing rule tables.

## Functional requirements

| ID | Required behavior | Use cases | Acceptance |
| --- | --- | --- | --- |
| FR-01 | Adopt either character with exact defaults, personalized welcome and displayed bonus. Strip nickname whitespace; accept 1–20 Unicode code points; reject null/blank/overlong names. | UC-01 | AC-01 |
| FR-02 | Show nickname/type, local art, labeled numeric hunger/happiness/energy meters, coins, derived mood, decorated appearance and feedback. Redraw after committed changes. | All | AC-02, AC-10 |
| FR-03 | Feed, Training, Gentle Play and immediate Sleep apply approved preconditions, effects, bonuses and clamping. Preserve recovery without Undo, Load or replacement. | UC-02–04 | AC-03–05 |
| FR-04 | Resolve Tired before Hungry before Happy. State owns play permission/tone; also check selected Strategy's energy requirement. | UC-02–04 | AC-04 |
| FR-05 | Independently toggle free Hat/Bow, each at most once; rebuild real decorators in fixed Base → Hat → Bow wrapping order. No stat effects. | UC-05 | AC-06 |
| FR-06 | Undo only the latest successful feed/play/rest/accessory change. Restore complete prior model and successful message; derive mood/appearance; consume undo. | UC-06 | AC-07 |
| FR-07 | Explicitly save/load one local slot: identity, meters, coins, accessory IDs and successful message. Validate before replacement; derive mood/appearance; never persist history. | UC-07–08 | AC-08 |
| FR-08 | Invalid actions, no-ops and failed loads preserve model/undo. Save errors preserve previous usable save. Return clear feedback without crash, partial changes or false change events. | All | AC-07–09 |
| FR-09 | New Pet opens adoption; replacing an active pet requires confirmation. Cancel preserves model/undo. Successful adoption clears undo, leaving disk save unchanged until Save. | UC-01 | AC-09 |

## Nonfunctional requirements

These formalize approved quality goals; the professor imposes no timing SLA or coverage percentage.

| ID | Constraint | Evidence |
| --- | --- | --- |
| NFR-01 | One Maven project/JVM with local storage; no server or gameplay network dependency after build dependencies are obtained. | Architecture, outside-IDE launch/offline gameplay. |
| NFR-02 | Deterministic domain rules independent of JavaFX/file I/O. UI handles input/rendering, application coordination, persistence files. | Dependency review; headless domain/application tests. |
| NFR-03 | Integers; meters 0–100, coins nonnegative; valid immutable identity; no public stat setters. Validate before mutation, publish completed outcomes. | Boundary/rejection/undo tests; AC-03–09. |
| NFR-04 | Simple explicit wiring; retain Factory Method, State, Strategy, Observer, Decorator, Command, Memento. No unnecessary dependencies. | Class view; eventual code-linked pattern evidence. |
| NFR-05 | Numeric labels, text explanations beyond color, keyboard-accessible controls and readable two-screen layout. Short local operations must not visibly stall normal interaction. | Manual GUI AC-10; no invented timing threshold. |
| NFR-06 | Versioned, validated Properties saves and staged replacement; no partial session replacement or deliberate deletion of old save on failure. | Persistence/error tests; AC-08. |
| NFR-07 | Documented JDK 25/Maven-wrapper clean-checkout build/test/run; unit AND application acceptance tests plus GUI checks; report actual execution only. | AC-11; results in testing.md. |
| NFR-08 | Local art with source/author/license or permission recorded before redistribution. Keep assignment, saves, secrets, IDE state and build output out of public history. | Asset/repository review before submission. |
| NFR-09 | Maintain the project design specifications and diagrams; preserve working part1-initial before justified refactoring and part1-final afterward. | Design/code consistency review, tags, commits, before/after benefits. |

## Scope and existing progress

Two screens, two activities, three moods, two accessories, one save slot, one undo level. No login, collection, breeding, timers/decay, death, inventory, redo, services, database, custom installer or distribution packaging.

At commit `41ddb1e7154a221424935cfacfde620ed15b36f2`, domain adoption/validation, feed/Kirby bonus, sleep and Factory Method existed before these design specifications.

Steps 5–6 added State/Strategy play, both bonuses and session/commands/history/observers. Step 7 implements the backend portions of FR-05/06/07/08: accessory selection/Decorator, defensive snapshots/views, local Save/Load and failure handling. Acceptance tests also verify that replacement adoption leaves the save unchanged until explicit Save (FR-09). All seven patterns are implemented; JavaFX remains the setup screen, so presentation requirements and GUI acceptance are still pending. Actual execution results are in [testing.md](testing.md).
