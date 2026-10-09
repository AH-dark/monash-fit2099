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

| Command             | Purpose                                                |
| ------------------- | ------------------------------------------------------ |
| `./gradlew classes` | Compile the game.                                      |
| `./gradlew test`    | Run the JUnit 5 tests.                                 |
| `./gradlew build`   | Compile, test and build the application distributions. |

Game code lives in `src/game/`, the supplied engine and demos in `src/edu/monash/fit2099/`, and tests in `test/game/`. Gradle uses `src/` and `test/` directly. Shared test fixtures are in `test/game/support/`.

## AI use acknowledgement

We used AI to write unit tests as part of test-driven development (TDD) and to review code. We also used AI to convert the design rationales written by our group members into LaTeX and combine them into the single PDF under `docs/design/assignment2/`. The original rationale PDFs have been retained alongside the LaTeX files.

AI also helped update this README. A separate copy of this acknowledgement is in [FoundationModelsUsed.txt](docs/FoundationModelsUsed.txt).
