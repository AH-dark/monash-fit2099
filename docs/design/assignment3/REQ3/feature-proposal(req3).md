# Feature Proposal

## REQ3: Witch's Brew (Splash Potions)

### 1. The Pitch

Potions in Stack Queue Valley are thrown, not drunk. A potion is hurled at a tile up to 2 tiles away, shatters on impact, and its effect spreads over the tiles around where it lands, while some existing things in the world react in their own way when splashed. A hostile Witch in the mines curses the Farmer from up to 2 tiles away and drops her stock of potions when she is defeated.

### 2. The Mechanics

**Throwing**
- While a potion is in the Farmer's inventory, it offers a "Throw *<potion>* at (x, y)" action for every tile within 2 tiles that is a valid target for that potion. If there is no valid target in range, no throw option is shown.
- Throwing uses up the potion. It shatters on the target tile, applies its own effect, and then every `SplashReactive` object (ground, item or actor) within 1 tile of the impact reacts.

**Smoke Potion**
- Valid target: a tile with a hostile creature on it.
- Every **hostile** creature within 1 tile of the impact gains a **Blinded** status for 3 turns. While blinded, a creature cannot attack and wanders instead.
- A **Smoke Cloud** item is left on each affected tile for 2 turns. Any hostile creature that steps into it is blinded again.
- Non-hostile actors (the Farmer, the Merchant and animals) are never blinded.

**Revival Potion**
- Valid target: a tile with a crop or rotten produce on or next to it.
- Every rotten produce item within 1 tile of the impact is revived: it is replaced with a fresh one of the same kind.
- Every crop within 1 tile gains a **Revived** status for 10 turns. Any produce it drops during that time is never rotten.

**Mystery Potion**
- Valid target: an empty floor tile (no actor and not solid furniture) within 2 tiles.
- On impact, one random outcome is rolled for the target tile:
    1. **Item**: a random item (e.g. produce, Stone, Egg) appears on the tile.
    2. **Plant**: a random seedling or sprout is planted. Plants only grow on Soil, so bare Dirt is tilled into Soil first.
    3. **Ground**: the tile is turned into a different ground (e.g. Puddle, Soil, Rock).
- If the rolled outcome is not possible on that tile, it falls back to dropping a random item, so the potion always has an effect and never breaks the map.

**Splash reactions** (triggered by any potion landing within 1 tile)
- **Chicken**: panics, lays 1–2 Eggs on random free adjacent tiles, then flees to a free adjacent tile.
- **Fire**: is put out and the tile it was burning on becomes a Puddle.
- **Rock**: cracks; the tile becomes Dirt and a Stone drops on a random adjacent tile.

**The Witch**
- A hostile creature placed in the mines, carrying a few random potions.
- Each turn she acts in this order:
    1. **Farmer within 2 tiles**: she casts a **Curse** on him, which deals damage and inflicts **Rotting** for 3 turns (an existing status, refreshed rather than stacked).
    2. **Otherwise**: she wanders.
- A Smoke Potion blinds her like any other hostile creature, so she cannot curse while Blinded.
- When she is knocked out, she drops every potion she is carrying, which the Farmer can pick up and use.
- She is hostile, so the Farmer's Sword (A2) can attack her.

### 3. The Architecture

**New abstractions**
- `Potion` (abstract class, extends `Item`)
- `SplashReactive` (interface)

**Concrete classes**
- `SmokePotion` extends `Potion` (**new**)
- `RevivalPotion` extends `Potion` (**new**)
- `MysteryPotion` extends `Potion` (**new**)
- `Chicken` implements `SplashReactive` (**retrofitted**, existing class)
- `Fire` implements `SplashReactive` (**retrofitted**, existing class)
- `Rock` implements `SplashReactive` (**retrofitted**, existing class)

**Abstraction 1: `Potion`** (`game.items.potions`)
- `allowableActions(Actor owner, GameMap map)` scans every tile within range and offers a `ThrowPotionAction` for each tile where `isValidTarget(tile)` is true.
- `splash(Location target, Actor thrower)` applies the potion's own `affect(...)`, then calls `onSplash(...)` on every `SplashReactive` within 1 tile of the impact.
- Abstract methods implemented by each potion: `isValidTarget(Location tile)` and `affect(Location target, Actor thrower)`.

**Abstraction 2: `SplashReactive`** (`game.capabilities`)
- `String onSplash(Potion potion, Location location)`: the object's own reaction to being splashed.

**Supporting classes** (not counted towards the six)
- `ThrowPotionAction` (`game.actions`): the action that throws a potion at a target tile.
- `Witch` (`game.actors`): the hostile creature that curses the Farmer and drops her potions when defeated.
- `Curse` (`game.weapons`): the Witch's intrinsic weapon (extends `CreatureIntrinsicWeapon`); on a hit it also inflicts Rotting.
- `CurseBehaviour` (`game.behaviours`): finds the Farmer within 2 tiles and returns an `AttackAction` using the Witch's Curse. It does nothing while the Witch is Blinded, so a Smoke Potion stops her cursing.
- `Blinded`, `Revived` (`game.statuses`): new timed statuses.
- `SmokeCloud` (`game.items`): the lingering smoke item.

**Existing classes modified for integration** (not counted towards the six)
- `AttackBehaviour`: does not attack while its actor is Blinded.
- `Crop`: checks for Revived before deciding whether dropped produce is rotten.
