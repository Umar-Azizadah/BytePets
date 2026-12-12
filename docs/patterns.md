# Pattern implementation

## Factory Method — implemented in Step 4

| Participant | Code |
| --- | --- |
| Creator and adoption entry point | [PetCreator.adopt / createPet](../src/main/java/bytepets/domain/factory/PetCreator.java) |
| Concrete creators overriding the factory method | [OshawottCreator](../src/main/java/bytepets/domain/factory/OshawottCreator.java), [KirbyCreator](../src/main/java/bytepets/domain/factory/KirbyCreator.java) |
| Product | [Pet](../src/main/java/bytepets/domain/Pet.java) |
| Verification | [PetCreatorTest](../src/test/java/bytepets/domain/factory/PetCreatorTest.java) |

The inherited `adopt(name)` entry point delegates to a protected abstract factory method. Each concrete creator constructs a fresh Pet with its character's type and starting stats; the Pet constructor consistently enforces validity. Adoption callers can depend on PetCreator while the selected creator supplies character configuration. This demonstrates overridden creation behavior rather than a static switch factory.

Tradeoff: two creator classes add a little structure for only two characters, but give each character's defaults a clear location and demonstrate the required pattern without unnecessary Pet subclasses. The adoption UI will select the creator in Step 8.

## State — implemented in Step 5

[PetState](../src/main/java/bytepets/domain/state/PetState.java) defines permission and response-tone behavior. [HappyState](../src/main/java/bytepets/domain/state/HappyState.java), [HungryState](../src/main/java/bytepets/domain/state/HungryState.java) and [TiredState](../src/main/java/bytepets/domain/state/TiredState.java) implement it. [MoodResolver](../src/main/java/bytepets/domain/state/MoodResolver.java) selects the State; [Pet](../src/main/java/bytepets/domain/Pet.java) holds it and delegates permission/feedback.

Mood changes behavior: the same Training request succeeds in Happy and is rejected in Hungry/Tired. The resolver contains only threshold selection, avoiding duplicated permission logic across Pet/UI. Successful feed, sleep and play recompute mood before recording the State's feedback. The tradeoff is three small classes for three behaviors; a label-only enum would not demonstrate State.

## Strategy — implemented in Step 5

[PlayStrategy](../src/main/java/bytepets/domain/play/PlayStrategy.java) supplies an activity name, energy cost and immutable [PlayEffects](../src/main/java/bytepets/domain/play/PlayEffects.java). [TrainingStrategy](../src/main/java/bytepets/domain/play/TrainingStrategy.java) and [GentlePlayStrategy](../src/main/java/bytepets/domain/play/GentlePlayStrategy.java) provide the two activities. Pet.play accepts the selected Strategy, applies its values and enforces model invariants and character bonuses.

Activities can be switched on the same Pet without an activity switch inside the UI. State decides permission; Strategy supplies costs/rewards; Pet performs mutation. Keeping the two bonuses as focused Pet checks avoids a second hierarchy. PlayEffects adds one plain record so strategies need no access to mutable Pet fields.

Tests: [PetMoodTest](../src/test/java/bytepets/domain/PetMoodTest.java), [PetPlayTest](../src/test/java/bytepets/domain/PetPlayTest.java) and [PlayStrategyTest](../src/test/java/bytepets/domain/play/PlayStrategyTest.java). The [Class](uml/class.puml), [Activity](uml/activity.puml) and [Sequence](uml/sequence.puml) views distinguish the implemented domain from target application flows.

## Command — implemented in Step 6

[PetCommand](../src/main/java/bytepets/application/command/PetCommand.java) binds a receiver and separates validation from execution. [FeedCommand](../src/main/java/bytepets/application/command/FeedCommand.java), [PlayCommand](../src/main/java/bytepets/application/command/PlayCommand.java) and [SleepCommand](../src/main/java/bytepets/application/command/SleepCommand.java) delegate to shared domain rules. [PetSession](../src/main/java/bytepets/application/PetSession.java) creates commands so future UI code needs no mutable Pet reference.

[CommandManager](../src/main/java/bytepets/application/CommandManager.java) provides one validation/snapshot/execution path. A command for another receiver is rejected. Only successful execution replaces history; failure/no-op retains it. The tradeoff is three small wrappers, justified by consistent undo coordination rather than forcing Save/Load into commands. EquipAccessoryCommand joins the same path in Step 7.

## Memento — implemented in Step 6

Pet is the originator of [PetMemento](../src/main/java/bytepets/domain/PetMemento.java); CommandManager is the caretaker. The snapshot has immutable stored values, no public data accessors and an originator check. The manager stores/passes it without inspecting its contents. Pet.restore preserves identity, restores stats and the exact prior successful message, and recomputes mood. Undo consumes the one slot.

This avoids inverse arithmetic when clamping, bonuses or mood transitions occur. Snapshot storage costs a small fixed amount per session. Accessory values and their defensive copy will be added when the accessory model exists in Step 7; undo history is not persisted.

## Observer — implemented in Step 6

PetSession is the subject; [PetListener](../src/main/java/bytepets/domain/observer/PetListener.java) is the observer interface. Listeners receive immutable, detached [PetViewData](../src/main/java/bytepets/domain/observer/PetViewData.java), including the already-finalized Undo availability. The future PetController will subscribe to render changes.

Exactly one synchronous callback per registered listener follows a successful action, Undo or adoption. Failures/no-ops emit none. Listeners can unsubscribe, and duplicate registration does not multiply updates. This keeps rendering separate from domain rules without a framework; callback errors are logged separately from action results.

Evidence: [CommandManagerTest](../src/test/java/bytepets/application/CommandManagerTest.java), [PetMementoTest](../src/test/java/bytepets/domain/PetMementoTest.java), [PetSessionObserverTest](../src/test/java/bytepets/application/PetSessionObserverTest.java) and [PetSessionAcceptanceTest](../src/test/java/bytepets/application/PetSessionAcceptanceTest.java). Six patterns are implemented; Decorator remains Step 7. Responsibilities remain as specified in [plan Section 5](PART1_PLAN.md#5-seven-design-patterns-implementation-and-justification).
