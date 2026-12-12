# BytePets artwork

All four PNGs were supplied in the project before Step 8; their original bytes and transparency are preserved. No new art service, dependency or font file was added. UI headings use the installed Consolas font with a monospace fallback; body text uses Segoe UI with a sans-serif fallback.

| Local file under `src/main/resources/bytepets/images/` | Use |
| --- | --- |
| `sprites/oshawottSpriteSheet.png` | Oshawott visual clips; 1536 × 1024, four columns across five irregular rows |
| `sprites/kirbySpriteSheet.png` | Kirby visual clips; 1536 × 1024, five columns across four rows |
| `accessories/Chibi Pixel Top Hat with Golden Gem.png` | Separate Hat layer, cropped to the accessory |
| `accessories/Pink Pixel Bow Tie Sprite.png` | Separate Bow layer, cropped to the accessory |

Author, original source and license/permission have not yet been supplied and remain an attribution item before public redistribution (NFR-08). User-supplied files alone do not establish those rights. Oshawott/Pokémon and Kirby are existing third-party characters; this project claims no ownership of them.

Frame coordinates live in SpriteFrames; clip mappings follow [ui-design.md](ui-design.md). PetSprite keeps a consistent baseline, disables smoothing, and renders the decorated Hat/Bow layers above the base ImageView. Sleeping poses use adjusted accessory anchors. Animation is visual feedback, not a gameplay timer.
