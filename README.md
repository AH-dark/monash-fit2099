# Stack Queue Valley

Our FIT2099 Semester 2, 2026 group assignment. Stack Queue Valley is a turn-based farming game built in Java on the supplied FIT2099 engine. You play as Farmer Bob: grow crops, look after animals, trade with the merchant, and explore the mines.

[Contribution Log](https://docs.google.com/spreadsheets/d/1832_wcxAYugjqqQonZ6Lqus5xqQs65Z9OCjvPyhkFUY/edit?usp=sharing)

## Running the game

Install JDK 17 or newer, then run this from the repository root:

```sh
./gradlew run --console=plain -q
```

The Gradle wrapper downloads Gradle 9.7.1 on its first run. You do not need a separate Gradle installation. On Windows, use `gradlew.bat` in place of `./gradlew`.

Play in a terminal and enter the key shown beside an action in the menu. Available actions depend on your location, inventory and surroundings. Choose the quit action to leave the game. The plain console option keeps Gradle's progress display out of the game output.

Your starting tools are a hoe, watering can and pickaxe. Health, stamina, coins and inventory are shown before each turn's menu.

Bob starts at `(0, 1)` on the farm. The ladders at `(0, 0)` and `(9, 6)` connect to the mines. The merchant starts at `(8, 5)`, and the tile at `(1, 4)` is between the preserves jar and drying rack. Coordinates are zero-based, with `x` as the column and `y` as the row.

## Assignment 3 features

| Requirement         | What it adds                                                                                                                                                                                                                |
|---------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| REQ1: Second Spring | Autonomous seedlings, sprouts and crops with age-based growth, spreading and produce. Each plant performs at most one successful behaviour per turn; planting and spreading require plantable ground such as tilled Soil.   |
| REQ2: Farm-craft    | A solid Cooking Station (`K`) at `(0, 2)` with Jam, Omelette and Harvest Feast recipes. Ingredients are selected by category, apply their own effects once, and are consumed only when enough ingredients are available.    |
| REQ3: Witch's Brew  | Throw Smoke, Reviving and Mystery potions; hostile creatures, crops, rotten produce, chickens, fires and rocks interact with their effects. Defeated Witches drop their potion stock, including after environmental deaths. |
| REQ4: Night Events  | A 20-turn day-night cycle, dusk forecasts, crow raids, lightning, weeds, meteorites and fairy blessings. Merchant ward kits and mined Stone provide scarecrows, lightning rods and stone paths.                             |
| REQ5: Real Weather  | Real Open-Meteo observations driven by the Farmer's tile; rain waters crops, storms damage/charge/ignite tiles, and dry weather evaporates puddles and withers crops.                                                       |

The REQ5 mechanics and running instructions are documented below in full. The [REQ3 and REQ4 feature proposal](feature-proposal%20%28REQ3%264%29.md) provides supplementary details for those requirements; it is not a replacement for this README.

### REQ5: Real Weather

#### Trigger and affected map

The Weather Station (`W`) is solid ground at `(4, 6)` on the farm: actors cannot enter it, and it offers no actions. It counts its own ticks and updates on ticks
**1, 11, 21,
31, ...**. Each update advances the weather day by one; this is neither a real-time timer nor the separate REQ4 day-night cycle.

At each update, the station samples the Farmer's position, fetches one observation, classifies it and applies the matching effect
**once to the farm map
only**. Weather continues while the Farmer is in the mines, but the mines themselves are never affected. Effects are not reapplied on the intervening ticks; fires created by storms continue through their normal fire lifecycle.

#### Coordinates and API request

Coordinates are zero-based: `x` is the column and `y` is the row. At the moment of the update, the Farmer's current farm tile determines the request:

```text
latitude  = -37.91 - y * 0.05
longitude = 145.13 + x * 0.05
```

Tile `(0, 0)` is anchored at Monash Clayton; moving right moves east and moving down moves south. When the Farmer is not on the farm, the station uses tile `(0, 0)`, not the Farmer's mine coordinates or last farm position. Coordinates in the URL and report use two decimal places and decimal points regardless of system locale.

For example, farm tile `(8, 4)` produces this HTTP GET request:

```text
https://api.open-meteo.com/v1/forecast?latitude=-38.11&longitude=145.53&current=temperature_2m,precipitation,weather_code
```

Only `current.weather_code` (WMO code), `current.temperature_2m` (degrees Celsius) and `current.precipitation` (millimetres) are read; other response fields are ignored. OkHttp sends the request and Gson parses the response, both inside `OpenMeteoWeatherProvider`. Gradle downloads these dependencies automatically.

#### Classification priority

Live and offline observations use the same rules. The **first matching row
wins**, so Storm takes precedence over Rain, and Rain over Dry even at temperatures of 30 C or more.

| Priority | Condition                                                                            | Classified weather |
|----------|--------------------------------------------------------------------------------------|--------------------|
| 1        | Weather code is 95, 96 or 99.                                                        | Storm              |
| 2        | Weather code is 51–67 or 80–82 inclusive, **or precipitation is greater than 0 mm**. | Rain               |
| 3        | Temperature is at least 30 C.                                                        | Dry                |
| 4        | None of the above.                                                                   | Neutral            |

Snow and fog codes have no dedicated effect: they still pass through the same precipitation and temperature checks rather than automatically selecting Neutral.

#### All weather effects

| Weather | Farm changes on that update                                                                                                                                                                                                                                                                                                 |
|---------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Rain    | Waters every ground that is both a crop and waterable, using that crop's normal watered result. Non-crop ground is unchanged: rain does **not** turn Dirt into Puddles. It needs no watering can, consumes no stamina, and grants neither watering-related healing nor the Melon stamina bonus.                             |
| Storm   | Selects three distinct random farm tiles, excluding the Weather Station (or all eligible tiles if fewer than three exist). Every actor on a struck tile takes **20 damage**, regardless of terrain. Chargeable ground, such as a Puddle, receives a charge and no new fire; other ground receives a standard wildfire item. |
| Dry     | Evaporates every Puddle into Dirt, including charged Puddles. Each crop independently has a **25% chance** to wither into Dirt. Other ground is unchanged.                                                                                                                                                                  |
| Neutral | Does not change the farm.                                                                                                                                                                                                                                                                                                   |

Storm-created wildfire lasts **2 fire ticks**. On its ticks it applies or renews a **3-turn Burning status dealing 5
damage per
turn** to an occupant, rather than stacking multiple burns. It also ignites flammable ground on its own tile and nearby tiles within range 1 using the existing fire behaviour. The fire and burning status can therefore outlast the weather update that created them.

Each update prints the weather day, mapped coordinates, classified weather, temperature and precipitation, followed by effect messages (watered crop count, lightning targets and consequences, or nonzero evaporation/withering counts). For example:

```text
Day 1 weather at (-38.11, 145.53): RAIN, 18.2C, 3.1mm
Rain watered 6 crops.
```

#### Failure handling

Live requests have a **five-second complete-call
timeout** and a five-second connection timeout; automatic connection retries and redirects are disabled. Network/I/O failures, interruption, unsuccessful HTTP statuses, malformed JSON, a missing `current` object, missing/non-numeric fields, a non-integral weather code or non-finite temperature/precipitation cause that update to fall back to
**Neutral (code 2, 20.0 C, 0.0 mm)**. The game prints this exact message before the normal Neutral report:

```text
Weather unavailable-calm skies today.
```

The game continues without applying a weather effect for that update. Failure does not switch the game to the offline cycle or reuse an earlier observation: the next scheduled update attempts another live request.

#### Online and offline running

Ensure `java -version` resolves to JDK 17 or newer. If the launcher cannot locate Java, set `JAVA_HOME` to your installed JDK home before running Gradle. For Homebrew's JDK 17 on Apple Silicon macOS:

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
```

Install **JDK 17 or
newer**, open a terminal in the repository root and run the following for live weather. No API key, account, credentials file or `.env` setup is required. Live mode needs access to Open-Meteo.

```sh
./gradlew run --console=plain -q
```

To use the network-free weather provider, set `WEATHER_MODE` to exactly the lowercase value `offline`:

```sh
WEATHER_MODE=offline ./gradlew run --console=plain -q
```

On Windows PowerShell:

```powershell
$env:WEATHER_MODE = "offline"
./gradlew.bat run --console=plain -q
```

Any other value, including an unset variable, selects live mode. To return to live mode after the PowerShell command, run `Remove-Item Env:WEATHER_MODE` before starting again. The Gradle wrapper and dependencies still need to be downloaded on the first build;
**offline weather does not make a fresh Gradle installation network-free**.

Offline observations repeat this four-weather-day cycle, beginning with Rain on each new game:

| Weather days  | Station ticks    | Weather | Code | Temperature (C) | Precipitation (mm) |
|---------------|------------------|---------|------|-----------------|--------------------|
| 1, 5, 9, ...  | 1, 41, 81, ...   | Rain    | 61   | 18.0            | 4.0                |
| 2, 6, 10, ... | 11, 51, 91, ...  | Storm   | 95   | 22.0            | 10.0               |
| 3, 7, 11, ... | 21, 61, 101, ... | Dry     | 0    | 34.0            | 0.0                |
| 4, 8, 12, ... | 31, 71, 111, ... | Neutral | 2    | 20.0            | 0.0                |

The offline provider makes no HTTP requests and uses the same position mapping, classification, reports and effects as live mode. Only the observations are fixed: storm targets and crop-withering rolls remain random in normal play.

To observe the feature, start offline and take turns using the displayed action keys (the do-nothing action also advances turns). Watch for the Rain report at the first station tick, then Storm, Dry and Neutral after each further ten ticks. Move around the farm before an update to change its reported coordinates, or enter the mines to observe the `(0, 0)` fallback. Choose the displayed quit action to exit.

## Assignment 2 features

| Requirement | What it adds                                                                                                                                       |
|-------------|----------------------------------------------------------------------------------------------------------------------------------------------------|
| REQ1        | More crops and farming interactions, including watering and produce that can rot.                                                                  |
| REQ2        | A second map, ladders, teleportation circles and an alien device, plus breakable rocks, copper nodes, geodes and environmental hazards.            |
| REQ3        | Buying and selling through a merchant, coins, and purchased crops that can be planted. The merchant offers parsnip crops, tomato crops and swords. |
| REQ4        | Bats, slimes and cave ghosts in the mines, combat, creature reactions and sword coatings.                                                          |
| REQ5        | Mossback, a creature with camouflaged, foraging, guarding and retreating states that respond to its surroundings.                                  |

The earlier farming features are still part of the game: tilling dirt, feeding chickens and cows, harvesting crops, and processing produce with the preserves jar and drying rack.

## REQ5: Mossback

Mossback is our additional creature. It starts with 60 HP and changes between four states in response to its surroundings. It can hide, look for food, defend itself or retreat.

The [original rationale](docs/design/assignment2/REQ5/DesignRationale.pdf), [class diagram](docs/design/assignment2/REQ5/UML.png) and [sequence diagram](docs/design/assignment2/REQ5/SequenceDiagram.png) explain the design behind this behaviour.

### States and behaviour

| State       | Behaviour and effects                                                                                                                    |
|-------------|------------------------------------------------------------------------------------------------------------------------------------------|
| Camouflaged | Stays still. Entering this state poisons nearby actors.                                                                                  |
| Foraging    | Collects food. It first tries to eat food in its inventory, then pick up food on its tile, then move towards the nearest reachable food. |
| Guarding    | Creates fire when entering the state.                                                                                                    |
| Retreating  | Makes adjacent actors drop their items when entering the state, then moves to a safe adjacent tile furthest from the nearest threat.     |

Each state owns its transition rules, entry effects and choice of action. `CreatureSurroundings` supplies observations such as nearby actors, edible food, safe exits, whether Mossback is wounded, and whether it can disarm or retreat. The rationale gives each state two possible next states; the sequence diagram records the transition flow.

A turn is handled by `MossbackTurnAction` in this order:

1. Observe the current surroundings.
2. Choose the next state.
3. Apply entry effects if the state changed.
4. Choose and execute the current state's action.

Entry effects happen on a state change, rather than being repeated on every turn spent in that state.

### How the design fits the game

`Mossback` extends the engine's `Actor` and holds a `MossbackState`. The four state classes implement that interface. It does not extend `HostileCreature`, whose existing attack and wander behaviour would need to be worked around when Mossback is camouflaged and should stay still.

We use separate state classes because their effects and decisions differ. An enum with a switch inside `Mossback` would use fewer files, but it would put all four sets of rules in the creature class. The trade-off is that following a transition now involves reading more than one class.

`CreatureSurroundings` reads the map without changing it. Sharing these checks keeps the meaning of nearby, safe and edible consistent across states and behaviours. It also means that changing one of these checks can affect several states, so those rules need to be checked together.

`ForagingBehaviour` and `RetreatBehaviour` handle movement and food selection separately from state transitions. Foraging reuses the existing pickup and consume actions. This keeps path selection out of the state classes and lets the same behaviour be used elsewhere without copying it.

## Team and contribution log

| Member           | Main requirement |
|------------------|------------------|
| Teresa Hung      | REQ1             |
| Haoran Qin       | REQ2             |
| Yenn Hui Yan     | REQ3             |
| Ahmad Jamal Shah | REQ4             |
| All members      | REQ5             |

The [Contribution Log](https://docs.google.com/spreadsheets/d/1832_wcxAYugjqqQonZ6Lqus5xqQs65Z9OCjvPyhkFUY/edit?usp=sharing) records individual contributions. The table above lists the main requirement allocation.

## Design documents

The [combined design rationale](docs/design/assignment2/main.pdf) brings REQ1–REQ5 into one PDF. The original PDFs are retained in each requirement folder, alongside the UML and sequence diagrams:

| Requirement | Original rationale                                      | UML                                                    | Sequence diagram                                                      |
|-------------|---------------------------------------------------------|--------------------------------------------------------|-----------------------------------------------------------------------|
| REQ1        | [PDF](docs/design/assignment2/REQ1/DesignRationale.pdf) | [Diagram](docs/design/assignment2/REQ1/UML.png)        | [Diagram](docs/design/assignment2/REQ1/SequenceDiagram.png)           |
| REQ2        | [PDF](docs/design/assignment2/REQ2/DesignRationale.pdf) | [Diagram](docs/design/assignment2/REQ2/UML.png)        | [Diagram](docs/design/assignment2/REQ2/Sequence.png)                  |
| REQ3        | [PDF](docs/design/assignment2/REQ3/DesignRationale.pdf) | [Diagram](docs/design/assignment2/REQ3/UML.png)        | [Diagram](docs/design/assignment2/REQ3/SequenceDiagram.png)           |
| REQ4        | [PDF](docs/design/assignment2/REQ4/DesignRationale.pdf) | [Diagram](docs/design/assignment2/REQ4/UML%20REQ4.png) | [Diagram](docs/design/assignment2/REQ4/Sequence%20diagram%20REQ4.png) |
| REQ5        | [PDF](docs/design/assignment2/REQ5/DesignRationale.pdf) | [Diagram](docs/design/assignment2/REQ5/UML.png)        | [Diagram](docs/design/assignment2/REQ5/SequenceDiagram.png)           |

The combined PDF includes figures from the original rationales. The separate UML and sequence diagrams should also be read using the links above. [LaTeX compilation instructions](docs/design/assignment2/LATEX.md) explain how to rebuild the combined document from `main.tex`.

## Development

| Command                                   | Purpose                                                                                                    |
|-------------------------------------------|------------------------------------------------------------------------------------------------------------|
| `./gradlew classes`                       | Compile the game.                                                                                          |
| `./gradlew test`                          | Run the JUnit 5 tests and write the JaCoCo coverage report.                                                |
| `./gradlew test --tests 'game.weapons.*'` | Run the tests in one package (or pass a single class name).                                                |
| `./gradlew check`                         | Run tests, generate game Javadoc without warnings, and enforce at least 99% line and instruction coverage. |
| `./gradlew build`                         | Compile, test, check coverage and build the application distributions.                                     |
| `./gradlew javadoc`                       | Generate documented game APIs without changing or documenting the supplied engine/demo sources.            |

The coverage report is written to `build/reports/jacoco/test/html/index.html`, with machine-readable totals in `build/reports/jacoco/test/jacocoTestReport.xml`. It covers all `game.*` classes; the supplied engine and demos are excluded. Both line and instruction coverage must reach 99%. Game Javadoc is written to `build/docs/javadoc/index.html`; warnings fail the documentation check.

Game code lives in `src/game/`, the supplied engine and demos in `src/edu/monash/fit2099/`, and tests in `test/game/`. Gradle uses `src/` and `test/` directly. Test packages mirror the code they test, and shared test fixtures are in `test/game/support/`. Tests never depend on real randomness: chance-based classes accept a `java.util.Random`, and tests pass a `FixedRandom` with scripted values.

Code style is defined in `.editorconfig`, which IntelliJ IDEA applies as the project code style (wildcard imports from five classes or three static members, unaligned Javadoc `@param` descriptions, continuation-indented wrapping). Reformat only the lines you change: in IDEA's Reformat File dialog choose "Only VCS changed text" and leave "Rearrange code" off. Whole-file reformatting rewrites teammates' `git blame`, which the individual contribution assessment relies on.

### Package layout

| Package                                          | Contents                                                                                    |
|--------------------------------------------------|---------------------------------------------------------------------------------------------|
| `game`                                           | `Application`, the entry point.                                                             |
| `game.world`                                     | World and map setup, and the title banner.                                                  |
| `game.actions`                                   | Actions offered to actors, such as tilling, harvesting, trading, attacking and teleporting. |
| `game.actors`                                    | The farmer and the merchant.                                                                |
| `game.actors.animals`                            | Farm animals that are fed and give produce.                                                 |
| `game.actors.creatures`                          | Hostile mine creatures and their shared base class.                                         |
| `game.actors.creatures.mossback`                 | Mossback and its states.                                                                    |
| `game.behaviours`                                | Behaviours used by non-player actors, and the shared surroundings queries.                  |
| `game.capabilities`                              | Capability interfaces and ability enums used to discover what an entity can do.             |
| `game.coatings`                                  | Sword coatings and coating sources.                                                         |
| `game.grounds`                                   | Basic terrain and mine terrain.                                                             |
| `game.grounds.crops`                             | Crops and their growth and watering rules.                                                  |
| `game.grounds.facilities`                        | Processing facilities.                                                                      |
| `game.grounds.travel`                            | Ladders and teleportation circles.                                                          |
| `game.items`                                     | Items that do not belong to a narrower group, such as fire and the alien device.            |
| `game.items.minerals`                            | Mined items, including geodes.                                                              |
| `game.items.processing`                          | Dried and preserved products.                                                               |
| `game.items.produce`                             | Farm produce from crops and animals.                                                        |
| `game.items.tools`                               | The hoe, watering can and pickaxe.                                                          |
| `game.items.potions`                             | Thrown potions and their target/effect rules.                                               |
| `game.statuses`                                  | Status effects with their own turn-by-turn behaviour.                                       |
| `game.travel`                                    | Travel destinations and arrival effects.                                                    |
| `game.weapons`                                   | The sword and creature intrinsic weapons.                                                   |
| `game.recipes`                                   | Category-based ingredient selection and cooking effects.                                    |
| `game.areas`, `game.events`, `game.time`         | Areas of effect, night events, wards and the farm clock.                                    |
| `game.weather`                                   | Weather contracts, classification, controller and reports.                                  |
| `game.weather.providers`, `game.weather.effects` | Live/offline/fallback observations and farm weather effects.                                |

### API credentials

The current Open-Meteo integration needs no API credentials. Do not commit credentials if a future API provider requires them; use environment variables or an ignored local `.env` file instead.

# Feature Proposal: REQ5 Real Weather

## 1. Pitch

A Weather Station on the farm checks the real weather at the Farmer's location using the free Open-Meteo API. The
weather then changes the farm: rain waters the crops, storms throw lightning, and heatwaves dry the farm out. Where the
Farmer stands, and what the weather is doing in the real world, both change what happens in the game.

## 2. Mechanics

### The Weather Station

One Weather Station (shown as `W`) is placed on the farm at (4, 6) when the map is set up. It is a ground that no actor
can walk onto, and it offers no actions.

The station counts its own turns. It updates the weather on its first tick and then every 10 ticks after that (ticks 1,
11, 21, 31 and so on). Each update is called a weather day, so the first update is day 1, the second is day 2, and so
on.

### Turning the Farmer's tile into a real place

The farm is pinned to a real location. Tile (0, 0) is Monash Clayton, and each tile moves the location by 0.05 degrees,
which is about 5 km. Moving right goes east and moving down goes south:

```
lat = -37.91 - y * 0.05
lon = 145.13 + x * 0.05
```

Here x and y are the Farmer's tile on the farm map at the moment of the update. If the Farmer is somewhere else, such as
the mines, tile (0, 0) is used instead. The latitude and longitude are always written with exactly two decimal places.

### Weather types

The API reply is turned into exactly one weather type. The checks happen in this order, and the first one that matches
wins:

1. **Storm** if the weather code is 95, 96 or 99 (a thunderstorm).
2. **Rain** if the weather code is between 51 and 67 or between 80 and 82, or if there is any precipitation.
3. **Dry** if the temperature is 30 °C or more.
4. **Neutral** for anything else, including snow and fog.

### What each weather does

Every effect only touches the farm map, and it happens once, at the moment the weather updates.

**Rain** waters every crop that can be watered, exactly as if the Farmer had watered it by hand. Only crops are watered:
Dirt can also be watered, but rain does not turn it into puddles. Rain does not use the normal watering action, so there
is no stamina cost, no watering can, no healing and no Melon stamina bonus.

**Storm** sends lightning down on three different random tiles of the farm. The station's own tile is never struck. On
each struck tile, any actor standing there takes 20 damage. If the ground can hold a charge, like a Puddle, it becomes
charged and no fire starts. Otherwise a fire starts. It burns for 2 turns, and anyone caught in it burns for 3 turns at
5 damage per turn.

**Dry** turns every Puddle on the farm back into Dirt. Each crop also has a 25% chance to wither and become Dirt. The
chance uses an injected random source, like the existing crops do.

**Neutral** changes nothing.

### The weather report

Each update prints a short report. The first line gives the day, the location, the weather type, the temperature and the
rainfall. Each change to the farm follows on its own line. For example:

```
Day 1 weather at (-38.11, 145.53): RAIN, 18.2C, 3.1mm
Rain watered 6 crops.
```

### When the internet is down

If the request fails for any reason (no internet, no reply within 5 seconds, an error status, bad JSON or a missing
field), that day's weather is Neutral and the game prints:

```
Weather unavailable - calm skies today.
```

The game keeps running and never crashes.

### Offline mode

If the environment variable `WEATHER_MODE` is set to `offline`, the game never goes online. Instead it repeats a fixed
four-day cycle:

- Days 1, 5, 9 and so on are Rain (code 61, 18.0 °C, 4.0 mm).
- Days 2, 6, 10 and so on are Storm (code 95, 22.0 °C, 10.0 mm).
- Days 3, 7, 11 and so on are Dry (code 0, 34.0 °C, 0.0 mm).
- Days 4, 8, 12 and so on are Neutral (code 2, 20.0 °C, 0.0 mm).

Any other value, or no value at all, means live mode.

## 3. The API

### The request

The game asks Open-Meteo for the current weather at one latitude and longitude:

```
https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,precipitation,weather_code
```

The latitude and longitude come from the Farmer's current tile, so the request changes as the Farmer moves around the
farm. For example, with the Farmer at (8, 4) the request is:

```
https://api.open-meteo.com/v1/forecast?latitude=-38.11&longitude=145.53&current=temperature_2m,precipitation,weather_code
```

### The reply

Only three fields are read, and everything else in the reply is ignored:

```json
{
    "current": {
        "temperature_2m": 18.2,
        "precipitation": 3.1,
        "weather_code": 61
    }
}
```

`temperature_2m` is in degrees Celsius and is used for the Dry check. `precipitation` is in millimetres and is used for
the Rain check. `weather_code` is a standard WMO weather code and is used for the Storm and Rain checks.

### API key

Open-Meteo is free and needs no API key and no sign-up, so there are no secrets to store or commit. If a provider that
needs a key is ever added, the key must be read from an environment variable or a local `.env` file (which Git already
ignores) and never committed.

### External libraries

Two libraries are added, and both are used only for the API call:

- **OkHttp** sends the HTTP request to Open-Meteo with a 5 second timeout.
- **Gson** reads the three fields from the JSON reply.

Both are used only inside `OpenMeteoWeatherProvider`. The rest of the game only sees the `WeatherProvider` interface and
the `WeatherSnapshot` it returns, so neither library leaks into the game code. Gradle downloads both automatically.

## 4. Architecture

### Two new interfaces

The design separates where the weather comes from and what the weather does.

`WeatherProvider` gets the weather for a request. It has three implementations:

- `OpenMeteoWeatherProvider` builds the request URL, calls Open-Meteo and reads the three fields. If anything goes wrong
  it throws a `WeatherUnavailableException`.
- `FixtureWeatherProvider` returns the fixed offline cycle based on the weather day, and never goes online.
- `FallbackWeatherProvider` wraps another provider. If that provider fails, it returns a calm Neutral reading (code 2,
  20 °C, 0 mm) and prints the "unavailable" message.

`WeatherEffect` changes the farm for one weather type. It also has three implementations:

- `RainWeatherEffect` waters every crop that can be watered.
- `StormWeatherEffect` strikes three tiles chosen by `StormTargetSelector`, damaging actors, charging puddles and
  starting fires.
- `DryWeatherEffect` dries up puddles and withers crops at a 25% chance.

Neutral weather has no effect class, because it changes nothing.

### The classes that use them

`WeatherController` holds a `WeatherProvider` and a `WeatherEffectRegistry`. When asked to refresh, it fetches the
weather, writes the first report line, looks up the matching effect and applies it once. It only ever uses the two
interfaces, never a concrete provider or effect.

`WeatherStation` is a ground that counts ticks. On each weather day it works out the Farmer's tile, builds a
`WeatherRequest`, asks the controller to refresh and prints the report. Like the controller, it never mentions a
concrete provider or effect.

### Supporting classes

- `WeatherRequest` holds the tile and the weather day, and works out the latitude and longitude.
- `WeatherSnapshot` holds the weather code, temperature and rainfall. Its `condition()` method applies the weather-type
  rules above. This is the only place those rules exist, so live and offline mode can never disagree.
- `WeatherCondition` lists the four weather types.
- `WeatherReport` holds the lines an effect wants printed.
- `WeatherWorldContext` holds the farm map, a random source and the station's location, which is everything an effect
  needs.
- `WeatherEffectRegistry` links each weather type to its effect. Registering the same type twice is an error.
- `WeatherUnavailableException` is thrown by the live provider when a request fails.
- `StormTargetSelector` picks three different random tiles for a storm, never the station's tile.

### Changes to existing classes

`Fire` gains a `wildfire()` method, so storms reuse the existing fire instead of copying its numbers. `Puddle` enables a
new `EVAPORATES` ground ability, so dry weather can find puddles without checking their class.

### Wiring it together

Only `StackQueueValleyWorld` creates the concrete classes. It reads `WEATHER_MODE` and picks the offline provider or the
live provider wrapped in the fallback. It then registers the three effects, creates the controller, and places the
Weather Station at (4, 6) with the controller and the Farmer. No engine files are changed.

### Packages

The interfaces, controller, registry and supporting classes live in `game.weather`. The three providers are in
`game.weather.providers`, and the three effects and the storm target selector are in `game.weather.effects`.
`WeatherStation` is in `game.grounds` with the other grounds.

## 5. How to run

Gradle fetches OkHttp and Gson on the first build, and nothing else needs setting up.

Live mode is the default. It needs an internet connection but no key:

```
./gradlew run
```

Offline mode uses the fixed Rain, Storm, Dry, Neutral cycle:

```
WEATHER_MODE=offline ./gradlew run
```

On Windows PowerShell, set the variable first:

```
$env:WEATHER_MODE="offline"; ./gradlew run
```

## 6. Adding a new weather type

Adding a new weather, such as snow, only needs three things: a new value in `WeatherCondition`, a new rule in
`WeatherSnapshot.condition()`, and a new `WeatherEffect` class registered in `StackQueueValleyWorld`. The controller and
the station do not change.



## AI use acknowledgement

We used AI to write unit tests as part of test-driven development (TDD) and to review code. We also used AI to convert the design rationales written by our group members into LaTeX and combine them into the single PDF under `docs/design/assignment2/`. The original rationale PDFs have been retained alongside the LaTeX files.

To prepare for Assignment 3, we used AI to write further unit tests, reorganise the game classes into feature packages and configure the coverage report. AI also helped update this README. A separate copy of this acknowledgement is in [FoundationModelsUsed.txt](docs/FoundationModelsUsed.txt).

For the Assignment 3 review fixes, AI assisted with implementation, regression tests, Javadoc and the root README/feature proposal. UML diagrams and Assignment 3 design rationales remain the team's own work; they were not generated or revised as part of these fixes.

