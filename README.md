# FIT2099 Assignment (Semester 2, 2026)

```
   ,-,--.  ,--.--------.   ,---.       _,.----.  ,--.-.,-.                
 ,-.'-  _\/==/,  -   , -\.--.'  \    .' .' -   \/==/- |\  \               
/==/_ ,_.'\==\.-.  - ,-./\==\-/\ \  /==/  ,  ,-'|==|_ `/_ /,--.--------.  
\==\  \    `--`\==\- \   /==/-|_\ | |==|-   |  .|==| ,   //==/,  -   , -\ 
 \==\ -\        \==\_ \  \==\,   - \|==|_   `-' \==|-  .| \==\.-.  - ,-./ 
 _\==\ ,\       |==|- |  /==/ -   ,||==|   _  , |==| _ , \ `--`--------`  
/==/\/ _ |      |==|, | /==/-  /\ - \==\.       /==/  '\  |               
\==\ - , /      /==/ -/ \==\ _.\=\.-'`-.`.___.-'\==\ /\=\.'               
 `--`---'       `--`--`  `--`                    `--`                     
    _,.---._                     ,----.                  ,----.           
  ,-.' - ,  `.   .--.-. .-.-. ,-.--` , \ .--.-. .-.-. ,-.--` , \          
 /==/ ,    -  \ /==/ -|/=/  ||==|-  _.-`/==/ -|/=/  ||==|-  _.-`          
|==| - .=.  ,  ||==| ,||=| -||==|   `.-.|==| ,||=| -||==|   `.-.          
|==|  : ;=:  - ||==|- | =/  /==/_ ,    /|==|- | =/  /==/_ ,    /          
|==|,  '='  ,  ||==|,  \/ - |==|    .-' |==|,  \/ - |==|    .-'           
 \==\ _   -    ;|==|-   ,   /==|_  ,`-._|==|-   ,   /==|_  ,`-._          
  '.='.  ,  ; -\/==/ , _  .'/==/ ,     //==/ , _  .'/==/ ,     /          
    `--`--'' `--`--`..---'  `--`-----`` `--`..---'  `--`-----``           
        ,-.-.  ,---.                              ,----.                  
 ,--.-./=/ ,/.--.'  \       _.-.      _.-.     ,-.--` , \ ,--.-.  .-,--.  
/==/, ||=| -|\==\-/\ \    .-,.'|    .-,.'|    |==|-  _.-`/==/- / /=/_ /   
\==\,  \ / ,|/==/-|_\ |  |==|, |   |==|, |    |==|   `.-.\==\, \/=/. /    
 \==\ - ' - /\==\,   - \ |==|- |   |==|- |   /==/_ ,    / \==\  \/ -/     
  \==\ ,   | /==/ -   ,| |==|, |   |==|, |   |==|    .-'   |==|  ,_/      
  |==| -  ,//==/-  /\ - \|==|- `-._|==|- `-._|==|_  ,`-._  \==\-, /       
  \==\  _ / \==\ _.\=\.-'/==/ - , ,/==/ - , ,/==/ ,     /  /==/._/        
   `--`--'   `--`        `--`-----'`--`-----'`--`-----``   `--`-`         
```

## Map Legend

### Ground

| Char | Ground        | Class                                  | Notes                                                                                                         |
|------|---------------|----------------------------------------|---------------------------------------------------------------------------------------------------------------|
| `.`  | Dirt          | `game.grounds.Dirt`                    | Walkable. Can be tilled into Soil or watered into a Puddle while standing on it.                              |
| `,`  | Soil          | `game.grounds.Soil`                    | Result of tilling Dirt.                                                                                       |
| `~`  | Puddle        | `game.grounds.Puddle`                  | Result of watering Dirt.                                                                                      |
| `P`  | Parsnip Crop  | `game.grounds.crops.ParsnipCrop`       | Harvestable, yields a Parsnip.                                                                                |
| `T`  | Tomato Crop   | `game.grounds.crops.TomatoCrop`        | Harvestable, yields a Tomato.                                                                                 |
| `J`  | Preserves Jar | `game.grounds.facilities.PreservesJar` | Processing facility. Cannot be entered; used from an adjacent tile. Wraps a product into a Preserved product. |
| `R`  | Drying Rack   | `game.grounds.facilities.DryingRack`   | Processing facility. Cannot be entered; used from an adjacent tile. Wraps a product into a Dried product.     |

### Actors

| Char | Actor   | Class                 | Notes                                                                              |
|------|---------|-----------------------|------------------------------------------------------------------------------------|
| `@`  | Farmer  | `game.actors.Farmer`  | The player, "Farmer Bob".                                                          |
| `C`  | Cow     | `game.actors.Cow`     | Wanders each turn. When fed, it heals and drops a Bottle of Milk on a nearby tile. |
| `c`  | Chicken | `game.actors.Chicken` | Wanders each turn. When fed, it heals and drops one or two Eggs on nearby tiles.   |

### Items

Items are only drawn when they lie on the ground; carried items never appear on the map.

| Char      | Item                      | Class                                                                          | Notes                                                                                                                                           |
|-----------|---------------------------|--------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------|
| `h`       | Hoe                       | `game.items.Hoe`                                                               | Tool granting the ability to till.                                                                                                              |
| `w`       | Watering Can              | `game.items.WateringCan`                                                       | Tool granting the ability to water.                                                                                                             |
| `p`       | Parsnip                   | `game.items.produce.RawParsnip`                                                | Consumable product, can be processed.                                                                                                           |
| `o`       | Tomato                    | `game.items.produce.RawTomato`                                                 | Consumable product, can be processed.                                                                                                           |
| `M`       | Bottle of Milk            | `game.items.Milk`                                                              | Produced by a Cow.                                                                                                                              |
| `0`       | Egg                       | `game.items.Egg`                                                               | Produced by a Chicken (the digit zero).                                                                                                         |
| `p` / `o` | Dried / Preserved product | `game.items.processing.DriedProduct`, `game.items.processing.PreservedProduct` | A processing layer reuses the display character of the product it wraps, so processed items share the char of the underlying Parsnip or Tomato. |

### Display Priority

`Location#getDisplayChar` resolves a tile in this order:

1. the Actor standing on the tile, if any;
2. otherwise the last Item added to the tile;
3. otherwise the Ground.

So `@`, `C`, and `c` always hide whatever ground or item is underneath them.

### Starting Map

```
..P....T..
..........
.......P..
...T......
J.R.......
.P........
.......T..
```

Coordinates are `(x, y)` with `x` as the column and `y` as the row, both zero-based. The farmer starts at `(0, 1)`, the Chicken at `(4, 4)`, and the Cow at `(6, 2)`. The tile at `(1, 4)` sits between the Preserves Jar and the Drying Rack, so it is the only tile adjacent to both facilities.

## Development

### Requirements

JDK 17 or newer. Gradle itself does not need to be installed — the wrapper in this repository pins Gradle 9.7.1 and downloads it on first use.

### Project Layout

| Path                      | Contents                                                             |
|---------------------------|----------------------------------------------------------------------|
| `src/game/`               | Assignment code: actors, actions, grounds, items, capabilities.      |
| `src/edu/monash/fit2099/` | The provided game engine and the Mars / Forest / Conway demos.       |
| `test/game/`              | JUnit 5 tests, mirroring the `src/game/` package structure.          |

Gradle is configured with `src` as the main source directory and `test` as the test source directory, so there is no `src/main/java` nesting.

### Commands

| Command             | What it does                                            |
|---------------------|---------------------------------------------------------|
| `./gradlew run`     | Launches the game (`game.Application`).                 |
| `./gradlew test`    | Runs the JUnit 5 suite and prints each test result.     |
| `./gradlew build`   | Compiles everything and runs the tests.                 |
| `./gradlew classes` | Compiles main sources only — the quickest sanity check. |

On Windows use `gradlew.bat` instead of `./gradlew`.

### Running the Game

```bash
./gradlew run --console=plain -q
```

The game reads keystrokes from standard input, so `--console=plain` is needed to keep Gradle's progress bar from fighting the game for the terminal. `-q` suppresses Gradle's task banners so only the game output remains.

### Tests

```bash
./gradlew test
```

Tests live in `test/` and use JUnit 5. `test/game/support/` holds shared helpers — `TestMaps` builds small maps to act on, and `TestFarmer` is a farmer with directly controllable stamina. Prefer reusing those over hand-rolling fixtures, so a test stays focused on the rule it covers.

### VS Code

The repository ships with a `.vscode/` setup. On opening the folder VS Code will suggest the two extensions it needs: the Java Extension Pack and the Gradle extension.

- **Run and Debug** offers four launch configurations: `Run Stack Queue Valley` for the assignment game, plus `Run Mars Demo`, `Run Forest Demo` and `Run Conway's Life Demo` for the engine demos. Each compiles first and runs in the integrated terminal, so the game is interactive.
- **Tasks** provides `gradle: build` (the default build task) and `gradle: classes`.
