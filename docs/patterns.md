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

State and Strategy are scheduled for Step 5; Command, Memento and Observer for Step 6; Decorator for Step 7. They are planned, not implemented yet. Their approved responsibilities and rationale remain in [plan Section 5](PART1_PLAN.md#5-seven-design-patterns-implementation-and-justification). UML will accompany the corresponding roadmap stages.
