# Pattern implementation

## Factory Method — implemented in Step 4

| Participant | Code |
| --- | --- |
| Creator and adoption entry point | [PetCreator.adopt / createPet](../src/main/java/bytepets/domain/factory/PetCreator.java) |
| Concrete creators overriding the factory method | [OshawottCreator](../src/main/java/bytepets/domain/factory/OshawottCreator.java), [KirbyCreator](../src/main/java/bytepets/domain/factory/KirbyCreator.java) |
| Product | [Pet](../src/main/java/bytepets/domain/Pet.java) |
| Verification | [PetCreatorTest](../src/test/java/bytepets/domain/factory/PetCreatorTest.java) |

The inherited `adopt(name)` entry point delegates to a protected abstract factory method. Each concrete creator constructs a fresh Pet with its character's type and starting stats; the Pet constructor consistently enforces validity. Adoption callers can depend on PetCreator while the selected creator supplies character configuration. This demonstrates overridden creation behavior rather than a static switch factory.

Tradeoff: two creator classes add a little structure for only two characters, but give each character's defaults a clear location and demonstrate the required pattern without unnecessary Pet subclasses. PetSession selects the creator when the UI requests adoption.

## State — implemented in Step 5

[PetState](../src/main/java/bytepets/domain/state/PetState.java) defines permission and response-tone behavior. [HappyState](../src/main/java/bytepets/domain/state/HappyState.java), [HungryState](../src/main/java/bytepets/domain/state/HungryState.java) and [TiredState](../src/main/java/bytepets/domain/state/TiredState.java) implement it. [MoodResolver](../src/main/java/bytepets/domain/state/MoodResolver.java) selects the State; [Pet](../src/main/java/bytepets/domain/Pet.java) holds it and delegates permission/feedback.

Mood changes behavior: the same Training request succeeds in Happy and is rejected in Hungry/Tired. The resolver contains only threshold selection, avoiding duplicated permission logic across Pet/UI. Successful feed, sleep and play recompute mood before recording the State's feedback. The tradeoff is three small classes for three behaviors; a label-only enum would not demonstrate State.

## Strategy — implemented in Step 5

[PlayStrategy](../src/main/java/bytepets/domain/play/PlayStrategy.java) supplies an activity name, energy cost and immutable [PlayEffects](../src/main/java/bytepets/domain/play/PlayEffects.java). [TrainingStrategy](../src/main/java/bytepets/domain/play/TrainingStrategy.java) and [GentlePlayStrategy](../src/main/java/bytepets/domain/play/GentlePlayStrategy.java) provide the two activities. Pet.play accepts the selected Strategy, applies its values and enforces model invariants and character bonuses.

The UI selects a Strategy; its numeric effects remain outside presentation code. State decides permission; Strategy supplies costs/rewards; Pet performs mutation. Keeping the two bonuses as focused Pet checks avoids a second hierarchy. PlayEffects adds one plain record so strategies need no access to mutable Pet fields.

Tests: [PetMoodTest](../src/test/java/bytepets/domain/PetMoodTest.java), [PetPlayTest](../src/test/java/bytepets/domain/PetPlayTest.java) and [PlayStrategyTest](../src/test/java/bytepets/domain/play/PlayStrategyTest.java). The [Class](uml/class.puml), [Activity](uml/activity.puml) and [Sequence](uml/sequence.puml) views show the mutation, notification and visual playback flow.

## Command — implemented in Step 6

[PetCommand](../src/main/java/bytepets/application/command/PetCommand.java) binds a receiver and separates validation from execution. [FeedCommand](../src/main/java/bytepets/application/command/FeedCommand.java), [PlayCommand](../src/main/java/bytepets/application/command/PlayCommand.java) and [SleepCommand](../src/main/java/bytepets/application/command/SleepCommand.java) delegate to shared domain rules. [PetSession](../src/main/java/bytepets/application/PetSession.java) creates commands so UI code needs no mutable Pet reference.

[CommandManager](../src/main/java/bytepets/application/CommandManager.java) provides one validation/snapshot/execution path. A command for another receiver is rejected. Only successful execution replaces history; failure/no-op retains it. Small wrappers provide consistent undo coordination rather than forcing Save/Load into commands. [EquipAccessoryCommand](../src/main/java/bytepets/application/command/EquipAccessoryCommand.java) joins this path in Step 7.

## Memento — implemented in Step 6

Pet is the originator of [PetMemento](../src/main/java/bytepets/domain/PetMemento.java); CommandManager is the caretaker. The snapshot has immutable stored values, no public data accessors and an originator check. The manager stores/passes it without inspecting its contents. Pet.restore preserves identity, restores stats and the exact prior successful message, and recomputes mood. Undo consumes the one slot.

This avoids inverse arithmetic when clamping, bonuses or mood transitions occur. Snapshot storage costs a small fixed amount per session. Step 7 adds a defensive immutable accessory-ID copy; restoration also rebuilds appearance through the view. Undo history is not persisted.

## Observer — implemented in Step 6

PetSession is the subject; [PetListener](../src/main/java/bytepets/domain/observer/PetListener.java) is the observer interface. Listeners receive immutable, detached [PetViewData](../src/main/java/bytepets/domain/observer/PetViewData.java), including the already-finalized Undo availability. [PetController](../src/main/java/bytepets/ui/PetController.java) subscribes to render changes and unsubscribes on disposal.

Exactly one synchronous callback per registered listener follows a successful action, Undo, adoption or Load. Save and failures/no-ops emit none. Listeners can unsubscribe, and duplicate registration does not multiply updates. This keeps rendering separate from domain rules without a framework; callback errors are logged separately from action results. Step 7 extends the view with defensive accessory/layer collections and a composed description.

Evidence: [CommandManagerTest](../src/test/java/bytepets/application/CommandManagerTest.java), [PetMementoTest](../src/test/java/bytepets/domain/PetMementoTest.java), [PetSessionObserverTest](../src/test/java/bytepets/application/PetSessionObserverTest.java) and [PetSessionAcceptanceTest](../src/test/java/bytepets/application/PetSessionAcceptanceTest.java).

## Decorator — implemented in Step 7

[PetAppearance](../src/main/java/bytepets/domain/appearance/PetAppearance.java) is the shared component interface. [BaseAppearance](../src/main/java/bytepets/domain/appearance/BaseAppearance.java) provides the character description and base layer. Abstract [AccessoryDecorator](../src/main/java/bytepets/domain/appearance/AccessoryDecorator.java) stores a wrapped PetAppearance; [HatDecorator](../src/main/java/bytepets/domain/appearance/HatDecorator.java) and [BowDecorator](../src/main/java/bytepets/domain/appearance/BowDecorator.java) delegate recursively and extend both operations.

PetViewData builds Base → Hat → Bow from selected IDs on every view creation. This supports combinations without separate classes for every dressed character and prevents stale appearance after Undo/Load. The wrappers decorate appearance, not the mutable Pet. The tradeoff is a few small classes; AppearanceLayer is only a plain rendering ID, with no JavaFX dependency.

[PetAppearanceTest](../src/test/java/bytepets/domain/appearance/PetAppearanceTest.java) verifies actual delegation to a custom component, not only output strings. [PetAccessoryTest](../src/test/java/bytepets/domain/PetAccessoryTest.java), [PetCustomizationAcceptanceTest](../src/test/java/bytepets/application/PetCustomizationAcceptanceTest.java) and [PetPersistenceAcceptanceTest](../src/test/java/bytepets/application/PetPersistenceAcceptanceTest.java) cover composition order, immutable views, Undo and loaded appearance. All seven patterns now have implementation evidence; the gameplay UI renders these layers, with integrated verification recorded in testing.md. Responsibilities stay as specified in [plan Section 5](PART1_PLAN.md#5-seven-design-patterns-implementation-and-justification).
