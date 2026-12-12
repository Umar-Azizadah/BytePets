# BytePets UI Design Specifications

## Visual direction

BytePets uses a minimal, cozy, retro-inspired pixel-art aesthetic with a modern desktop interface. The design combines pastel colors, rounded components, readable typography, and animated character sprites.

## Layout and styling

- Approximately 900 × 650 desktop window.
- Cream background (#F8F5EF) and dark navy text (#283249).
- Oshawott uses soft blue accents (#B9DDF2).
- Kirby uses soft pink accents (#F5BBD3).
- Soft green, gold, and blue for statistic indicators.
- Consistent spacing, rounded cards, and clear button labels.
- Pixel-inspired headings and readable body text.
- Programmatic JavaFX layouts styled using CSS.

## Adoption screen

- BytePets title and character selection heading.
- Two selectable character cards featuring Oshawott and Kirby.
- Idle sprite animations, character descriptions, and existing gameplay bonuses.
- Nickname input with validation.
- Adopt button and continue saved game option.

## Main pet screen

- Header displaying application title and coin balance.
- Character habitat displaying the animated pet, nickname, character type, and mood.
- Happiness, hunger, and energy progress bars with numeric labels.
- Action feedback message.
- Feed, Play, and Sleep buttons, with an activity dropdown to select between Training and Gentle Play.
- Hat and Bow accessory toggles.
- Undo, Save, Load, and New Pet controls.
- Character-specific accent colors.

## Sprite animations

Use the supplied Kirby and Oshawott sprite sheets.

- Idle: first-row neutral and happy frames.
- Feed: first-row happy reaction frames.
- Gentle Play: second-row walking frames.
- Training: third-row special ability frames.
- Hungry: distressed reaction pose.
- Tired: exhausted reaction frames.
- Sleep: sleeping frames.

Use JavaFX ImageView, Rectangle2D viewports, and Timeline. Inspect frame boundaries, preserve transparency, maintain consistent positioning, and disable unwanted image smoothing.

Idle and mood animations loop. Successful action animations play briefly before returning to the current mood animation. Animations are purely visual and must not delay or modify gameplay state.

Render equipped accessories as separate visual layers using the existing Decorator implementation.

## Implementation constraints

The UI must follow the existing requirements, use cases, acceptance criteria, architecture, and seven design patterns.

All gameplay actions must use the application layer. The UI must not directly modify pet statistics, persistence, undo history, or mood rules.

Use Observer notifications to refresh displayed information. Keep animation logic within the presentation layer.

Do not introduce additional gameplay features, external dependencies, unnecessary screens, or architectural complexity.

Ensure the two screens are readable, keyboard accessible, and consistent with the approved application design.