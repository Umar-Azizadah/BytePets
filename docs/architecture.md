# BytePets monolithic design

## Project design specifications

Baseline: [PART1_PLAN.md](PART1_PLAN.md), Sections 2–7 and 10, and the local professor assignment `docs/assignment/CS_2026_Final.docx`. Implementation snapshot before these specifications: commit `41ddb1e7154a221424935cfacfde620ed15b36f2`. The original assignment stays local and ignored by Git.

The project's design specifications comprise the [requirements](requirements.md), [use cases](use-cases.md), [acceptance criteria](acceptance-criteria.md), architecture and UML views below. Reference them before implementing remaining features and use the acceptance criteria to verify behavior. The design checkpoint is complete; Step 5 has not begun. Gameplay rules, architecture, patterns and scope remain unchanged.

| View | Individual PlantUML source | Preview |
| --- | --- | --- |
| User goals | [Use Case](uml/use-case.puml) | [SVG](uml/use-case.svg) |
| Pattern participants/relationships | [Class](uml/class.puml) | [SVG](uml/class.svg) |
| Generic mutation/recovery loop | [Activity](uml/activity.puml) | [SVG](uml/activity.svg) |
| Training success/rejection and Undo | [Sequence](uml/sequence.puml) | [SVG](uml/sequence.svg) |
| Process/package/storage boundaries | [Monolithic architecture](uml/architecture.puml) | [SVG](uml/architecture.svg) |

## Current versus intended design

Steps 1–4 preceded these design specifications. BytePetsApp currently shows setup only. Pet, PetType, ActionResult and Factory Method creators already implement adoption/validation, feed/Kirby bonus and sleep. Preserve the existing public operations and immutable identity. Diagrams label existing types and specify the target; other types specify remaining implementation. Earlier execution results stay in testing.md; this documentation task does not rerun application tests.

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

## Action and history contract

Command validates without mutation using domain rules. Manager captures candidate PetMemento, executes command and installs snapshot only on successful model change. Pet applies/clamps effects and recomputes mood before completed state is published. Synchronous operations form one application transaction: no listener sees intermediate state. Rechecking preconditions inside Pet protects existing direct domain operations. Expected failure/no-op returns ActionResult(false, reason); success denotes committed change. Preserve the existing two-field ActionResult.

One history slot covers feed/play/sleep/accessory changes. PetMemento contains type/name, meters, coins, defensive accessory IDs and previous successful message. Manager treats it as opaque. Restore targets the same identity, then derives mood/appearance. Adoption/valid Load clear history; Save leaves it unchanged. Failures/no-ops/failed Load preserve it. Undo restores/consumes; no redo.

PetSession emits exactly once after successful mutation, Undo, adoption or Load. Save/failure/no-op returns feedback without a model-change event. Failed-operation feedback can appear on screen without overwriting the stored successful message. Appearance rebuilds from current IDs on rendering to avoid stale wrappers after Undo/Load. Short synchronous callbacks stay on the JavaFX thread.

Training flow: controller → session → command/manager → State permission and Strategy energy checks → memento → Pet applies Strategy effects plus Oshawott bonus once → mood resolution → install history → notification → render meters/mood/decorated layers/message. Rejection preserves history. [Sequence](uml/sequence.puml) includes Undo; [Activity](uml/activity.puml) shows recovery retry.

## Persistence contract

One explicit slot: `user.home/.bytepets/pet.properties`; override path for tests. Version-1 Java Properties fields: `version`, `type`, `nickname`, `hunger`, `happiness`, `energy`, `coins`, `accessories`, `lastActionMessage`. Accessories: unique HAT/BOW IDs in fixed order; empty value means none. Unicode round-trips. Mood, wrappers, listeners and undo are not stored; no Java object serialization.

Validate all required keys, version, enum/unique accessory IDs, integer bounds and nickname before installing a candidate. Save writes/closes a sibling temporary file, then attempts atomic replacement. If unsupported, use ordinary replacement only where prior-save preservation can be upheld; otherwise report failure, leaving old save untouched. Never delete old save first. No crash-durability promise beyond the specified failure contract; no autosave/offline progression.

## Major design decisions

Seven focused patterns are retained for the course. State governs permission; Strategy supplies effects; bonuses remain in Pet. Decorators wrap appearance rather than mutable Pet. Only successful mutations replace history. Free rest and hunger-tolerant Gentle Play preserve recovery. These decisions keep rules explainable and headlessly testable.

Follow the roadmap and design specifications for remaining features. Maintain diagrams and architecture explanations as implementation evolves and after refactoring. Preserve the existing initial/final history policy.
