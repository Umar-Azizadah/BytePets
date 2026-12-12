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

Command, Memento and Observer remain Step 6; Decorator remains Step 7. Their responsibilities stay in [plan Section 5](PART1_PLAN.md#5-seven-design-patterns-implementation-and-justification).
