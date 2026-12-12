# BytePets monolithic design

## Project design specifications

Baseline: [PART1_PLAN.md](PART1_PLAN.md), Sections 2–7 and 10, and the local professor assignment `docs/assignment/CS_2026_Final.docx`. Implementation snapshot before these specifications: commit `41ddb1e7154a221424935cfacfde620ed15b36f2`. The original assignment stays local and ignored by Git.

The project's design specifications comprise the [requirements](requirements.md), [use cases](use-cases.md), [acceptance criteria](acceptance-criteria.md), [UI design](ui-design.md), architecture and UML views below. The design checkpoint and Steps 1–11 are complete; final verification and refactoring evidence are in [testing.md](testing.md) and [refactoring.md](refactoring.md). Architecture, patterns and scope remain as specified; the final review required no diagram changes.

| View | Individual PlantUML source | Preview |
| --- | --- | --- |
| User goals | [Use Case](uml/use-case.puml) | [SVG](uml/use-case.svg) |
| Pattern participants/relationships | [Class](uml/class.puml) | [SVG](uml/class.svg) |
| Generic mutation/recovery loop | [Activity](uml/activity.puml) | [SVG](uml/activity.svg) |
| Training success/rejection and Undo | [Sequence](uml/sequence.puml) | [SVG](uml/sequence.svg) |
| Process/package/storage boundaries | [Monolithic architecture](uml/architecture.puml) | [SVG](uml/architecture.svg) |

## Current versus intended design

Steps 1–4 preceded these design specifications. Steps 5–7 implemented the remaining patterns, session operations and persistence. Step 8 adds the two-screen JavaFX presentation. Existing gameplay rules and immutable identity are preserved. Execution results are in [testing.md](testing.md).

## Boundaries and responsibilities

One non-modular Maven project runs one JavaFX JVM. BytePetsApp explicitly wires objects. Dependencies: UI → application → domain; application also calls concrete PetSaveRepository, which maps values to/from domain. No repository interface, framework or new dependency is needed.

| Package | Target responsibility/participants |
| --- | --- |
| `ui` | AdoptionView/PetView/PetController handle input, confirmation, selection and rendering. Controller subscribes once, unsubscribes on disposal. No stat/bonus rules. |
| `application` | PetSession owns active pet, CommandManager and listeners; coordinates adoption/load/save, commands and completed-change notification. |
| `application.command` | PetCommand with FeedCommand/PlayCommand/SleepCommand/EquipAccessoryCommand encapsulates Pet target/arguments; PlayCommand receives PlayStrategy. |
| `domain` | Pet owns valid model, creates/restores immutable PetMemento; PetType, AccessoryType, existing ActionResult. No JavaFX/file I/O. |
| `domain.factory` | Existing PetCreator.adopt calls overridden createPet in OshawottCreator/KirbyCreator; both create configured Pet, not subclasses. |
| `domain.state`, `domain.play` | Pet holds PetState; MoodResolver selects it. States own play permission/tone. Two Strategies supply energy cost/effects; Pet applies effects/invariants/focused type bonuses. |
| `domain.appearance` | PetAppearance, BaseAppearance, abstract AccessoryDecorator, HatDecorator/BowDecorator recursively compose descriptions/plain visual layers; JavaFX renders layers. |
| `domain.observer` | Toolkit-independent PetListener. Session publishes a read-only/defensively copied view, not mutable Pet access; a small value representation suffices. |
| `persistence` | PetSaveRepository validates Properties and stages file replacement; no UI or history control. |

## JavaFX presentation

BytePetsApp explicitly wires PetSaveRepository → PetSession → PetController. The controller subscribes once as PetListener and renders detached values into PetView; AdoptionView collects selection/nickname and previews both characters. New Pet opens adoption without changing the active model; Back and canceled confirmation preserve it. Actions call only session operations. Failed operations and Save display separate feedback; Undo redraws the restored successful message. Closing the application unsubscribes and stops playback.

PetController.onChanged ensures a pet view exists, then renders it. Private showPetView disposes hidden views, creates PetView, calls bindPetActions once and replaces the root; confirmReplacement owns the existing Alert layout/result. These named methods preserve the original callback and action order. Package-private PlayActivity maps the two existing Strategies to their visual clips; PetView uses a non-editable ComboBox<PlayActivity> with label cells derived from strategy.name(), defaulting to Gentle Play. The Play handler passes the selected Strategy through PetSession and starts its clip only on success. No costs, effects, bonuses or mood rules moved into the UI.

PetSprite uses cached local Images, unsmoothed ImageViews, Rectangle2D crops from SpriteFrames and one Timeline per visible pet. Idle/mood loops repeat; successful action clips run twice (roughly 1–2.4 seconds), then return to the latest mood. A new rendered change cancels previous playback. Hidden views stop their Timelines. No animation callback changes Pet, blocks input or adds a sleeping gameplay state. Decorated AppearanceLayer values control separate Hat/Bow ImageViews. CSS supplies the pastel cards, accent colors and visible keyboard focus; source art is unchanged. [Asset notes](assets.md) record supplied files and attribution status.

## Implemented mood and play flow

`Pet.validatePlay(strategy)` is read-only: ask the current State for permission, check the Strategy's energy cost, then verify the coin reward fits integer storage. `Pet.play(strategy)` repeats validation, reads immutable PlayEffects values, applies deltas and Oshawott's Training bonus once, clamps meters and resolves the next State before recording feedback. Failed actions preserve stats, State and the last successful message. Kirby's feeding bonus remains in Pet.

HappyState permits both activities, HungryState permits Gentle Play only, and TiredState blocks play. MoodResolver only selects the State using the specified precedence; the States own permissions and response tones. Strategies supply names, costs and effects without mutating Pet. PlayEffects is a small immutable value record, not another activity or pattern.

The integer-capacity check uses long arithmetic to prevent coin wraparound. An unrepresentable reward returns failure before mutation; spending coins through Feed makes room again. Ordinary gameplay costs/rewards are unchanged. `ActionResult.success()` from validatePlay indicates eligibility, while success from an executed action denotes a committed change.

## Action and history contract

Command validates without mutation using domain rules. Manager captures candidate PetMemento, executes command and installs snapshot only on successful model change. Pet applies/clamps effects and recomputes mood before completed state is published. Synchronous operations form one application transaction: no listener sees intermediate state. Rechecking preconditions inside Pet protects existing direct domain operations. Expected failure/no-op returns ActionResult(false, reason); success denotes committed change. Preserve the existing two-field ActionResult.

One history slot covers feed/play/sleep/accessory changes. PetMemento contains type/name, meters, coins, defensive accessory IDs and previous successful message. Manager treats it as opaque. Restore targets the same identity, then derives mood/appearance. Adoption/valid Load clear history; Save leaves it unchanged. Failures/no-ops/failed Load preserve it. Undo restores/consumes; no redo.

PetSession emits exactly once after successful mutation, Undo, adoption or Load. Save/failure/no-op returns feedback without a model-change event. Failed-operation feedback can appear on screen without overwriting the stored successful message. Appearance rebuilds from current IDs on rendering to avoid stale wrappers after Undo/Load. Short synchronous callbacks stay on the JavaFX thread.

Training flow: controller → session → command/manager → State permission and Strategy energy checks → memento → Pet applies Strategy effects plus Oshawott bonus once → mood resolution → install history → notification → render meters/mood/decorated layers/message. Rejection preserves history. [Sequence](uml/sequence.puml) includes Undo; [Activity](uml/activity.puml) shows recovery retry.

Step 6 API details:

- UI callers use `PetSession.feed/play/sleep`; the session constructs receiver-bound commands and runs them through `execute`. It exposes `Optional<PetViewData>`, not the mutable Pet. The general command entry point rejects commands targeting another or previously replaced pet.
- Feed/Sleep commands share read-only `Pet.validateFeed/validateSleep`; PlayCommand uses validatePlay. Domain operations recheck their own preconditions. CommandManager retains the candidate memento only on successful execution; failures/no-ops keep the previous slot.
- PetMemento stores immutable identity/stat/message values and a defensive accessory-ID copy with no public data accessors. It is bound to its originating Pet; restore rejects a foreign snapshot, restores values/message/accessories and derives mood without replacing the saved message with Undo feedback.
- `adopt(type, nickname)` starts a session; replacing an active pet requires `adopt(type, nickname, true)` after confirmation. Invalid input or declined replacement leaves the current pet/history untouched. Installation constructs a fresh manager, clearing undo.
- Notifications carry a detached immutable PetViewData, including mood and `canUndo`, after history is finalized. Registration is idempotent; removal applies to future events. Dispatch copies the subscriber list; a callback exception is logged without invalidating the committed action or blocking other listeners. No registration/failure/no-op event is emitted.

The Class diagram specifies the concrete view/command APIs; the Sequence diagram shows session-owned command creation and finalized Undo availability before callbacks. Step 7 updates those two views for accessory collections and decorated layer data. Use Case, Activity and architecture diagram flows/boundaries did not change.

## Accessory and appearance implementation

AccessoryType is HAT/BOW. `Pet.validateEquip/equip` and EquipAccessoryCommand use the existing command/history path. Repeating an unchanged selection returns failure/no-op without changing the message or undo slot. Successful selection changes are free and update no meters or coins.

`PetViewData.from` rebuilds a fresh BaseAppearance, optionally wrapped by HatDecorator and then BowDecorator, regardless of selection order. Each wrapper delegates to its contained PetAppearance and extends its description and immutable AppearanceLayer list. These are plain visual IDs, not JavaFX nodes or image files; the UI will map them to assets. PetViewData copies its accessory Set and layer List, so retained observer values cannot change. Undo and Load rebuild the chain from restored IDs rather than retaining mutable/stale decorators.

## Persistence contract

One explicit slot: `user.home/.bytepets/pet.properties`; override path for tests. Version-1 Java Properties fields: `version`, `type`, `nickname`, `hunger`, `happiness`, `energy`, `coins`, `accessories`, `lastActionMessage`. Accessories: unique HAT/BOW IDs in fixed order; empty value means none. Unicode round-trips. Mood, wrappers, listeners and undo are not stored; no Java object serialization.

Validate all required keys, version, enum/unique accessory IDs, integer bounds and nickname before installing a candidate. Save writes/closes a sibling temporary file, then attempts atomic replacement. If unsupported, use ordinary replacement only where prior-save preservation can be upheld; otherwise report failure, leaving old save untouched. Never delete old save first. No crash-durability promise beyond the specified failure contract; no autosave/offline progression.

PetSaveRepository uses UTF-8 Readers/Writers with Properties, and its Path constructor provides an explicit test slot. Loading constructs a complete validated Pet, including a copied accessory Set and the saved successful message; only then does PetSession install it and reset history. Unknown/duplicate accessory IDs, invalid numeric/name/message values, missing fields, unsupported versions and malformed input are reported as file errors. Input accessory order is normalized to the fixed rendering order; saves always write HAT before BOW.

`PetSession.save` neither changes the current view/history nor publishes an event. `load` publishes once after successful installation, works without a current pet, and preserves the current model/history on failure. Adoption still leaves the disk slot unchanged until explicit Save.

Replacement uses ATOMIC_MOVE. If atomic move is unsupported and the slot already exists, Save reports failure and retains it; only a first save may fall back to a move without replacement. This follows the [JDK Files.move contract](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html#move(java.nio.file.Path,java.nio.file.Path,java.nio.file.CopyOption...)), which does not guarantee prior-file preservation after a failed non-atomic replacement. Failed staging writes clean up their temporary file; the old save is never deliberately deleted. No repository interface or new dependency was needed.

## Major design decisions

Seven focused patterns are retained for the course. State governs permission; Strategy supplies effects; bonuses remain in Pet. Decorators wrap appearance rather than mutable Pet. Only successful mutations replace history. Free rest and hunger-tolerant Gentle Play preserve recovery. These decisions keep rules explainable and headlessly testable.

Follow the roadmap and design specifications for remaining features. Maintain diagrams and architecture explanations as implementation evolves and after refactoring. Preserve the existing initial/final history policy.
