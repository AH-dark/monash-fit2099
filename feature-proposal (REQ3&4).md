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


## REQ4: Night Events

### The Pitch

The farm now has a day-night clock, and some nights bring an event, modelled on Stardew Valley's overnight farm events: crows raid the crops, lightning strikes, weeds take over bare ground, or a meteorite crashes down. Each event is forecast at dusk, which gives the farmer two turns to protect the farm with wards. The farmer buys a scarecrow or lightning rod kit from the merchant, or lays a stone path using stone from the mines.

### The Mechanics

**Day-night clock**

| Phase | Starts on turn | What happens                                                         |
|-------|----------------|----------------------------------------------------------------------|
| Day   | 0              | Nothing.                                                             |
| Dusk  | 14             | 70% chance that one random event is chosen for tonight and forecast. |
| Night | 16             | The forecast event strikes the farm.                                 |
| Dawn  | 19             | Nothing. The next day starts after turn 19.                          |

- A day lasts 20 turns. The current day, phase and turn are printed before every round.
- Only the farm map has nights. The mines are never affected.

**Events**

When an event aims at a tile, it first checks whether a ward that counters this kind of event covers the tile. If one does, the ward's effect replaces the event's effect on that tile.

| Event            | Targets                           | Effect when unprotected                                                                                                                                                                                                                                                                                  |
|------------------|-----------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Crow raid        | Up to 2 random crops              | Spawns a **Crow** (`^`) on a free tile next to each crop. The crow walks to the nearest unprotected crop and eats it, turning it into Soil, then flies away. It leaves after 8 turns if it finds nothing to eat. The farmer can shoo it away when standing next to it.                                   |
| Lightning strike | 1 random tile                     | A crop on the tile is scorched to Dirt and the tile catches fire (Burning: 3 turns × 5 damage). The fire spreads along every **Weed** connected to the tile. Chargeable ground (Puddles) within 1 tile becomes Charged.                                                                                  |
| Weed invasion    | Up to 3 random tiles of bare Dirt | Turns each tile into a **Weed** (`"`). Every 5 turns a weed spreads onto a neighbouring bare tile. A weed can be tilled back into Dirt with a hoe, and it burns when fire reaches it.                                                                                                                    |
| Meteorite impact | 1 random tile of bare Dirt        | Flattens every crop in the 3×3 blast area back to Dirt. Actors in the blast area are thrown one tile further away; if they cannot be moved, they take 10 damage instead. A **Meteorite** (`%`) is left in the crater; breaking it with a pickaxe drops a Copper ore and gives a 25% chance of a Diamond. |

**Wards**

| Ward                 | How to get it                                                                              | Counters         | Coverage                                      | Effect when it intercepts                                                                                                                                                        |
|----------------------|--------------------------------------------------------------------------------------------|------------------|-----------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scarecrow (`&`)      | Buy a kit from the merchant (500 coins), then place it on bare ground next to the farmer.  | Crow raid        | 5×5 square (radius 2)                         | Frightens the crows away from the crop. It survives 3 raids, then collapses back into Dirt. Crows also ignore crops it covers.                                                   |
| Lightning rod (`\|`) | Buy a kit from the merchant (1500 coins), then place it on bare ground next to the farmer. | Lightning strike | Diamond, up to 3 steps away                   | Takes the bolt itself. A **Battery pack** forms at its base, and chargeable ground next to it becomes Charged. The battery pack can coat a weapon with the charged coating once. |
| Stone path (`=`)     | Place a Stone from the mines on bare ground next to the farmer.                            | Weed invasion    | Cross, up to 2 tiles along its row and column | Weeds cannot sprout or spread there. Stone does not burn, so the path also stops a fire that is spreading along weeds. Anyone standing on it stops burning.                      |

### The Architecture

**Required abstractions and their concrete classes**

| Abstraction              | Kind           | Concrete class                    | New or retrofitted |
|--------------------------|----------------|-----------------------------------|--------------------|
| `game.events.FarmEvent`  | Abstract class | `game.events.CrowRaid`            | New                |
|                          |                | `game.events.LightningStrike`     | New                |
|                          |                | `game.events.WeedInvasion`        | New                |
|                          |                | `game.events.MeteoriteImpact`     | New                |
| `game.events.HazardWard` | Interface      | `game.grounds.wards.Scarecrow`    | New                |
|                          |                | `game.grounds.wards.LightningRod` | New                |
|                          |                | `game.grounds.wards.StonePath`    | New                |

All seven concrete classes are new. No existing class was retrofitted to implement either abstraction.

**Supporting abstractions**

| Abstraction                   | Kind           | Implementations                                | Purpose                                                                      |
|-------------------------------|----------------|------------------------------------------------|------------------------------------------------------------------------------|
| `game.areas.AreaShape`        | Abstract class | `SquareArea`, `DiamondArea`, `CrossArea` (new) | Calculates the tiles in an area of effect or a ward's coverage.              |
| `game.time.TimeOfDay`         | Interface      | `FarmClock` (new)                              | Read-only view of the clock for listeners.                                   |
| `game.time.DayPhaseListener`  | Interface      | `FarmEventScheduler` (new)                     | Lets time-driven features react to phase changes without changing the clock. |
| `game.capabilities.Placeable` | Interface      | `WardKit` (new), `Stone` (retrofitted)         | Items that become a structure when placed on bare ground.                    |
| `game.capabilities.Flammable` | Interface      | `Weed` (new)                                   | Ground that fire spreads through.                                            |

**Other classes**

| Class                                                         | New or revised | Role                                                                                           |
|---------------------------------------------------------------|----------------|------------------------------------------------------------------------------------------------|
| `game.time.FarmClock`, `DayNightCycle`, `DayPhase`            | New            | Turn counting, phase timetable and phase-change notification.                                  |
| `game.events.FarmEventScheduler`                              | New            | Forecasts tonight's event at dusk and lets it unfold at night. It depends only on `FarmEvent`. |
| `game.events.WardSurvey`, `GuardPost`, `EventKind`            | New            | Find the ward that covers a tile and counters a kind of event.                                 |
| `game.areas.MapCells`                                         | New            | Map-wide search helpers, including the shared bare-ground rule.                                |
| `game.actors.Crow`, `game.behaviours.RaidCropBehaviour`       | New            | The crow spawned by a crow raid, and how it finds and eats crops.                              |
| `game.actions.PeckCropAction`, `FlyAwayAction`, `PlaceAction` | New            | Eating a crop, leaving the farm or being shooed away, and placing a structure.                 |
| `game.grounds.Weed`, `game.grounds.Meteorite`                 | New            | Ground left behind by events.                                                                  |
| `game.items.WardKit`, `game.items.BatteryPack`                | New            | Ward kits sold by the merchant, and the battery pack a lightning rod produces.                 |
| `game.world.StackQueueValleyWorld`                            | Revised        | Advances the day-night cycle once per round and subscribes the scheduler.                      |
| `game.actors.Merchant`                                        | Revised        | Also sells scarecrow and lightning rod kits.                                                   |
| `game.items.minerals.Stone`                                   | Revised        | Can be placed as a stone path.                                                                 |
| `game.items.Fire`                                             | Revised        | Adds a shared `wildfire()` factory for the standard 2-turn fire.                               |

**Planned:** `FairyBlessing`, a beneficial `FarmEvent` that advances nearby plants by one growth stage. It depends on the plant-growth framework from REQ1 and will be added once REQ1 is merged into `main`.
