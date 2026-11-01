# Feature Proposal

## REQ3: Witch's Brew (Splash Potions)

### The Pitch

The Farmer throws potions at nearby tiles rather than drinking them. Each potion changes the surrounding game world, and chickens, fires and rocks react polymorphically to a splash. A Witch in the mines curses the Farmer and drops her potion stock when defeated.

### The Mechanics

- A carried potion offers a throw action for each valid target within two tiles. Throwing consumes the potion, applies its effect to the impact tile and its one-tile neighbourhood, then dispatches each affected entity's splash reaction once.
- **Smoke Potion:** targets a hostile creature, blinds hostile actors in the splash area for three turns, and leaves two-turn smoke clouds on enterable tiles. Blind creatures may wander but cannot attack or curse; this also applies to Mossback. Entering a smoke cloud refreshes blindness. Non-hostile actors are unaffected.
- **Reviving Potion:** targets rotten produce or a crop in the splash area. Rotten produce is replaced with fresh produce of the same kind, including its fresh identity and consumption effect. Crops are protected from producing rotten items for ten turns.
- **Mystery Potion:** targets an unoccupied, non-solid floor tile and chooses one of three outcomes on that target: drop a random item; plant a random seedling or sprout on plantable ground, tilling bare Dirt first when needed; or change the target to a random ground. Existing facilities and travel structures are not overwritten. If the chosen outcome cannot happen, a random item is dropped instead.
- **Chicken reaction:** lays one or two Eggs on random free neighbouring tiles, then flees to a free neighbouring tile if possible.
- **Fire reaction:** extinguishes the splashed fire and leaves a Puddle on its tile.
- **Rock reaction:** cracks into Dirt and drops one Stone on a random adjacent tile.
- The **Witch** has a random stock of potions. Within two tiles she prioritises a Curse that damages the Farmer and refreshes three turns of Rotting; otherwise she wanders. Both combat and environmental deaths drop all her carried potions.

### The Architecture

| New abstraction | Kind | Concrete implementation | New or retrofitted |
|-----------------|------|-------------------------|--------------------|
| `game.items.potions.Potion` | Abstract class | `SmokePotion` | New |
| | | `RevivingPotion` | New |
| | | `MysteryPotion` | New |
| `game.capabilities.Splashable` | Interface | `game.actors.animals.Chicken` | Retrofitted |
| | | `game.items.Fire` | Retrofitted |
| | | `game.grounds.Rock` | Retrofitted |

All six implementations have cross-component effects: they create or move actors/items, modify terrain, or apply statuses. `SplashAction` depends on the abstract `Potion`; reaction discovery uses `Splashable`, not concrete-type branching. `Witch`, `Curse`, `CurseBehaviour`, `SmokeCloud`, `Blinded` and `Revived` support the feature. Random outcomes accept injectable random sources for deterministic verification.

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
|                          |                | `game.events.FairyBlessing`       | New                |
| `game.events.HazardWard` | Interface      | `game.grounds.wards.Scarecrow`    | New                |
|                          |                | `game.grounds.wards.LightningRod` | New                |
|                          |                | `game.grounds.wards.StonePath`    | New                |

All eight concrete classes are new. No existing class was retrofitted to implement either abstraction.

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

**Fairy blessing:** a beneficial event registered alongside the four hazards. It advances eligible young plants in its selected area by one growth stage through `Growable`; new stages start at age zero. It does not water or harvest mature crops.

## REQ5: Real Weather

### The Pitch

A Weather Station checks Open-Meteo's real current weather at the Farmer's farm position. Rain waters crops, storms strike the farm, and heat dries puddles and withers crops. Moving the Farmer changes the geographical coordinates sent to the API, so both current game state and external data determine changes to the world.

### The Mechanics

- A solid Weather Station (`W`) is placed at farm tile `(4, 6)`. It offers no actions and updates on its own Ground ticks 1, 11, 21 and so on. Each update is one weather day.
- The Farmer's current farm tile determines the request: `latitude = -37.91 - y * 0.05`, `longitude = 145.13 + x * 0.05`. If the Farmer is off the farm, use `(0, 0)`. Coordinates use two decimal places, independently of system locale.
- Classify each observation once, in priority order: **STORM** for weather codes 95/96/99; **RAIN** for codes 51–67 or 80–82, or positive precipitation; **DRY** for temperatures at least 30 degrees Celsius; otherwise **NEUTRAL**.
- Apply the selected effect once, on the farm only, then print the weather report.
- **Rain:** water grounds that are both `Crop` and `Waterable` using `wateredResult()`. Dirt is not watered; there is no actor action, stamina cost, healing or Melon stamina bonus.
- **Storm:** select three distinct random farm tiles, excluding the station. Actors on those tiles take 20 damage. `Chargeable` ground is charged without fire; other tiles receive `Fire.wildfire()` (two turns of fire, three turns of Burning at five damage per turn). Each strike has one report line combining its damage and ground effect.
- **Dry:** every ground with the evaporation ability becomes Dirt; each Crop independently has a 25% chance to become Dirt. Storm selection and withering use the station's injected random source across updates.
- **Neutral:** no farm changes.
- API calls have a five-second complete-call timeout. Network failures, timeouts, unsuccessful HTTP statuses, invalid JSON and missing fields are handled by the fallback provider: return Neutral (code 2, 20.0 C, 0.0 mm) and print `Weather unavailable-calm skies today.` The game continues.
- `WEATHER_MODE=offline` never contacts the API and repeats this cycle:

| Weather day modulo four | Condition | Code | Temperature (C) | Precipitation (mm) |
|-------------------------|-----------|------|-----------------|--------------------|
| 1 | RAIN | 61 | 18.0 | 4.0 |
| 2 | STORM | 95 | 22.0 | 10.0 |
| 3 | DRY | 0 | 34.0 | 0.0 |
| 0 | NEUTRAL | 2 | 20.0 | 0.0 |

Any other environment value, including no value, selects live mode.

### The Request and Schema

Open-Meteo is free and requires no API key or sign-up. The Farmer at `(8, 4)` produces this dynamic request:

```text
https://api.open-meteo.com/v1/forecast?latitude=-38.11&longitude=145.53&current=temperature_2m,precipitation,weather_code
```

Only the following numeric fields are consumed; other response fields are ignored:

```json
{
  "current": {
    "temperature_2m": 18.2,
    "precipitation": 3.1,
    "weather_code": 61
  }
}
```

OkHttp handles the request and Gson parses its JSON. These libraries are used only for the external API integration, not for REQ1–4 gameplay.

### The Architecture

| New abstraction | Kind | New concrete implementation | Responsibility |
|-----------------|------|-----------------------------|----------------|
| `game.weather.WeatherProvider` | Interface | `OpenMeteoWeatherProvider` | Fetch and validate live observations |
| | | `FixtureWeatherProvider` | Supply the offline four-day cycle |
| | | `FallbackWeatherProvider` | Wrap a provider and recover to Neutral |
| `game.weather.WeatherEffect` | Interface | `RainWeatherEffect` | Water eligible crops without actor side effects |
| | | `StormWeatherEffect` | Select distinct targets, damage actors, charge terrain or create fire |
| | | `DryWeatherEffect` | Evaporate puddles and probabilistically wither crops |

`WeatherController` depends on `WeatherProvider` and looks up `WeatherEffect` through `WeatherEffectRegistry`; `WeatherStation` delegates to the controller without mentioning concrete providers or effects. Only `StackQueueValleyWorld` constructs and wires the six production implementations. The effects modify terrain, items and actors rather than merely printing API data.

`WeatherSnapshot.condition()` is the sole classification table. `WeatherRequest` owns coordinate conversion; `WeatherWorldContext` supplies the farm, random source and station location; immutable `WeatherReport` contains effect messages; `StormTargetSelector` excludes the station and prevents repeated targets. Duplicate effect registration is rejected. Adding a future weather type requires a condition, a classification rule and an effect registration, not a controller or station branch.

### Running and Verification

```sh
# Live: no credentials required
./gradlew run --console=plain -q

# Offline: deterministic weather-day observations, no API requests
WEATHER_MODE=offline ./gradlew run --console=plain -q

# Tests, game-only Javadoc and at least 99% game line/instruction coverage
./gradlew check
```

The proposal records mechanics and implementation contracts; Week 12 TA approval and each student's handover/contribution records must be supplied by the team. This file does not assert that those external approval steps have occurred.

