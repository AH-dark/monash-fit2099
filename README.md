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

| Requirement | What it adds |
|-------------|--------------|
| REQ1: Second Spring | Autonomous seedlings, sprouts and crops with age-based growth, spreading and produce. Each plant performs at most one successful behaviour per turn; planting and spreading require plantable ground such as tilled Soil. |
| REQ2: Farm-craft | A solid Cooking Station (`K`) at `(0, 2)` with Jam, Omelette and Harvest Feast recipes. Ingredients are selected by category, apply their own effects once, and are consumed only when enough ingredients are available. |
| REQ3: Witch's Brew | Throw Smoke, Reviving and Mystery potions; hostile creatures, crops, rotten produce, chickens, fires and rocks interact with their effects. Defeated Witches drop their potion stock, including after environmental deaths. |
| REQ4: Night Events | A 20-turn day-night cycle, dusk forecasts, crow raids, lightning, weeds, meteorites and fairy blessings. Merchant ward kits and mined Stone provide scarecrows, lightning rods and stone paths. |
| REQ5: Real Weather | Real Open-Meteo observations driven by the Farmer's tile; rain waters crops, storms damage/charge/ignite tiles, and dry weather evaporates puddles and withers crops. |

Full creative-feature mechanics, abstraction lists and API schema are in [feature-proposal.md](feature-proposal.md).

### REQ5: Real Weather

The Weather Station (`W`) is solid ground at `(4, 6)` on the farm and offers no actions. It updates on ticks 1, 11, 21 and so on. Each update is a weather day, not a real-time timer. All weather effects are applied once to the farm, even when the Farmer is exploring the mines.

Live mode is the default and requires an internet connection, **but no API key, account or `.env` setup**:

```sh
./gradlew run --console=plain -q
```

For offline play, set `WEATHER_MODE` to exactly `offline` before starting:

```sh
WEATHER_MODE=offline ./gradlew run --console=plain -q
```

In PowerShell:

```powershell
$env:WEATHER_MODE = "offline"
./gradlew.bat run --console=plain -q
```

Offline observations repeat **Rain → Storm → Dry → Neutral** every four weather days, without network access. Any other environment value selects live mode. Storm targets and crop-withering rolls remain random in normal play; deterministic tests inject their own random sources.

The request uses `latitude = -37.91 - y * 0.05` and `longitude = 145.13 + x * 0.05` from the Farmer's current farm tile, or tile `(0, 0)` when off the farm. For `(8, 4)`, the URL is:

```text
https://api.open-meteo.com/v1/forecast?latitude=-38.11&longitude=145.53&current=temperature_2m,precipitation,weather_code
```

Only `current.temperature_2m`, `current.precipitation` and `current.weather_code` are read. Classification prioritises thunderstorm codes 95/96/99, then rain codes 51–67/80–82 or positive precipitation, then temperatures of at least 30 C, otherwise Neutral. Rain waters only waterable crops, with no stamina or actor-specific watering effects. Storm strikes three distinct non-station tiles, dealing 20 damage to occupants and charging chargeable terrain or starting standard fire. Dry weather evaporates puddles and gives each crop a 25% withering chance.

Each live call has a five-second complete-call timeout. Network failures, error HTTP statuses, invalid JSON and missing fields yield Neutral and print `Weather unavailable-calm skies today.` Play continues. Reports always use decimal points independently of system locale. OkHttp and Gson are confined to this API integration.

## Assignment 2 features

| Requirement | What it adds                                                                                                                                            |
| ----------- | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| REQ1        | More crops and farming interactions, including watering and produce that can rot.                                                                       |
| REQ2        | A second map, ladders, teleportation circles and an alien device, plus breakable rocks, copper nodes, geodes and environmental hazards.                 |
| REQ3        | Buying and selling through a merchant, coins, and purchased crops that can be planted. The merchant offers parsnip crops, tomato crops and swords.      |
| REQ4        | Bats, slimes and cave ghosts in the mines, combat, creature reactions and sword coatings.                                                               |
| REQ5        | Mossback, a creature with camouflaged, foraging, guarding and retreating states that respond to its surroundings. |

The earlier farming features are still part of the game: tilling dirt, feeding chickens and cows, harvesting crops, and processing produce with the preserves jar and drying rack.

## REQ5: Mossback

Mossback is our additional creature. It starts with 60 HP and changes between four states in response to its surroundings. It can hide, look for food, defend itself or retreat.

The [original rationale](docs/design/assignment2/REQ5/DesignRationale.pdf), [class diagram](docs/design/assignment2/REQ5/UML.png) and [sequence diagram](docs/design/assignment2/REQ5/SequenceDiagram.png) explain the design behind this behaviour.

### States and behaviour

| State       | Behaviour and effects                                                                                                                    |
| ----------- | ---------------------------------------------------------------------------------------------------------------------------------------- |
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
| ---------------- | ---------------- |
| Teresa Hung      | REQ1             |
| Haoran Qin       | REQ2             |
| Yenn Hui Yan     | REQ3             |
| Ahmad Jamal Shah | REQ4             |
| All members      | REQ5             |

The [Contribution Log](https://docs.google.com/spreadsheets/d/1832_wcxAYugjqqQonZ6Lqus5xqQs65Z9OCjvPyhkFUY/edit?usp=sharing) records individual contributions. The table above lists the main requirement allocation.

## Design documents

The [combined design rationale](docs/design/assignment2/main.pdf) brings REQ1–REQ5 into one PDF. The original PDFs are retained in each requirement folder, alongside the UML and sequence diagrams:

| Requirement | Original rationale                                      | UML                                                    | Sequence diagram                                                      |
| ----------- | ------------------------------------------------------- | ------------------------------------------------------ | --------------------------------------------------------------------- |
| REQ1        | [PDF](docs/design/assignment2/REQ1/DesignRationale.pdf) | [Diagram](docs/design/assignment2/REQ1/UML.png)        | [Diagram](docs/design/assignment2/REQ1/SequenceDiagram.png)           |
| REQ2        | [PDF](docs/design/assignment2/REQ2/DesignRationale.pdf) | [Diagram](docs/design/assignment2/REQ2/UML.png)        | [Diagram](docs/design/assignment2/REQ2/Sequence.png)                  |
| REQ3        | [PDF](docs/design/assignment2/REQ3/DesignRationale.pdf) | [Diagram](docs/design/assignment2/REQ3/UML.png)        | [Diagram](docs/design/assignment2/REQ3/SequenceDiagram.png)           |
| REQ4        | [PDF](docs/design/assignment2/REQ4/DesignRationale.pdf) | [Diagram](docs/design/assignment2/REQ4/UML%20REQ4.png) | [Diagram](docs/design/assignment2/REQ4/Sequence%20diagram%20REQ4.png) |
| REQ5        | [PDF](docs/design/assignment2/REQ5/DesignRationale.pdf) | [Diagram](docs/design/assignment2/REQ5/UML.png)        | [Diagram](docs/design/assignment2/REQ5/SequenceDiagram.png)           |

The combined PDF includes figures from the original rationales. The separate UML and sequence diagrams should also be read using the links above. [LaTeX compilation instructions](docs/design/assignment2/LATEX.md) explain how to rebuild the combined document from `main.tex`.

## Development

| Command                                    | Purpose                                                                  |
| ------------------------------------------ | ------------------------------------------------------------------------ |
| `./gradlew classes`                        | Compile the game.                                                        |
| `./gradlew test`                           | Run the JUnit 5 tests and write the JaCoCo coverage report.              |
| `./gradlew test --tests 'game.weapons.*'`  | Run the tests in one package (or pass a single class name).             |
| `./gradlew check`                          | Run tests, generate game Javadoc without warnings, and enforce at least 99% line and instruction coverage. |
| `./gradlew build`                          | Compile, test, check coverage and build the application distributions.  |
| `./gradlew javadoc`                        | Generate documented game APIs without changing or documenting the supplied engine/demo sources. |

The coverage report is written to `build/reports/jacoco/test/html/index.html`, with machine-readable totals in `build/reports/jacoco/test/jacocoTestReport.xml`. It covers all `game.*` classes; the supplied engine and demos are excluded. Both line and instruction coverage must reach 99%. Game Javadoc is written to `build/docs/javadoc/index.html`; warnings fail the documentation check.

Game code lives in `src/game/`, the supplied engine and demos in `src/edu/monash/fit2099/`, and tests in `test/game/`. Gradle uses `src/` and `test/` directly. Test packages mirror the code they test, and shared test fixtures are in `test/game/support/`. Tests never depend on real randomness: chance-based classes accept a `java.util.Random`, and tests pass a `FixedRandom` with scripted values.

Code style is defined in `.editorconfig`, which IntelliJ IDEA applies as the project code style (wildcard imports from five classes or three static members, unaligned Javadoc `@param` descriptions, continuation-indented wrapping). Reformat only the lines you change: in IDEA's Reformat File dialog choose "Only VCS changed text" and leave "Rearrange code" off. Whole-file reformatting rewrites teammates' `git blame`, which the individual contribution assessment relies on.

### Package layout

| Package                               | Contents                                                                                   |
| ------------------------------------- | ------------------------------------------------------------------------------------------ |
| `game`                                | `Application`, the entry point.                                                            |
| `game.world`                          | World and map setup, and the title banner.                                                 |
| `game.actions`                        | Actions offered to actors, such as tilling, harvesting, trading, attacking and teleporting. |
| `game.actors`                         | The farmer and the merchant.                                                               |
| `game.actors.animals`                 | Farm animals that are fed and give produce.                                                |
| `game.actors.creatures`               | Hostile mine creatures and their shared base class.                                        |
| `game.actors.creatures.mossback`      | Mossback and its states.                                                                   |
| `game.behaviours`                     | Behaviours used by non-player actors, and the shared surroundings queries.                 |
| `game.capabilities`                   | Capability interfaces and ability enums used to discover what an entity can do.            |
| `game.coatings`                       | Sword coatings and coating sources.                                                        |
| `game.grounds`                        | Basic terrain and mine terrain.                                                            |
| `game.grounds.crops`                  | Crops and their growth and watering rules.                                                 |
| `game.grounds.facilities`             | Processing facilities.                                                                     |
| `game.grounds.travel`                 | Ladders and teleportation circles.                                                         |
| `game.items`                          | Items that do not belong to a narrower group, such as fire and the alien device.           |
| `game.items.minerals`                 | Mined items, including geodes.                                                             |
| `game.items.processing`               | Dried and preserved products.                                                              |
| `game.items.produce`                  | Farm produce from crops and animals.                                                       |
| `game.items.tools`                    | The hoe, watering can and pickaxe.                                                         |
| `game.items.potions`                   | Thrown potions and their target/effect rules. |
| `game.statuses`                       | Status effects with their own turn-by-turn behaviour.                                      |
| `game.travel`                         | Travel destinations and arrival effects.                                                   |
| `game.weapons`                        | The sword and creature intrinsic weapons.                                                  |
| `game.recipes`                         | Category-based ingredient selection and cooking effects. |
| `game.areas`, `game.events`, `game.time` | Areas of effect, night events, wards and the farm clock. |
| `game.weather`                         | Weather contracts, classification, controller and reports. |
| `game.weather.providers`, `game.weather.effects` | Live/offline/fallback observations and farm weather effects. |

### API credentials

The current Open-Meteo integration needs no API credentials. Do not commit credentials if a future API provider requires them; use environment variables or an ignored local `.env` file instead.

## AI use acknowledgement

We used AI to write unit tests as part of test-driven development (TDD) and to review code. We also used AI to convert the design rationales written by our group members into LaTeX and combine them into the single PDF under `docs/design/assignment2/`. The original rationale PDFs have been retained alongside the LaTeX files.

To prepare for Assignment 3, we used AI to write further unit tests, reorganise the game classes into feature packages and configure the coverage report. AI also helped update this README. A separate copy of this acknowledgement is in [FoundationModelsUsed.txt](docs/FoundationModelsUsed.txt).

For the Assignment 3 review fixes, AI assisted with implementation, regression tests, Javadoc and the root README/feature proposal. UML diagrams and Assignment 3 design rationales remain the team's own work; they were not generated or revised as part of these fixes.
