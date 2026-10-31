# Feature Proposal — REQ5: Real Weather

## 1. Pitch

A **Weather Station** on the farm checks the **real weather** at the Farmer's location using the Open-Meteo API. The weather then changes the farm: rain waters the crops, storms throw lightning, and heatwaves dry the farm out. Where the Farmer stands, and the weather in the real world, both change what happens in the game.

## 2. Mechanics

### 2.1 The Weather Station

- One Weather Station (`W`) is placed on the farm at **(4, 6)** when the map is set up.
- It is a `Ground`. Actors cannot enter it, and it offers no actions.
- It counts its own turns using `tick(Location)`. It updates the weather on its **1st tick** and then **every 10 ticks** (ticks 1, 11, 21, 31…).
- Each update is one **weather day**: the first update is day 1, the second is day 2, and so on.

### 2.2 Turning the Farmer's tile into a real location

The farm is pinned to a real place. Tile (0, 0) is **Monash Clayton**, and each tile moves the location **0.05°** (about 5 km). Right is east and down is south.

```
lat = -37.91 - y * 0.05
lon = 145.13 + x * 0.05
```

- x and y are the Farmer's tile on the **farm map** at the moment of the update.
- If the Farmer is not on the farm map (e.g. in the mines), tile (0, 0) is used.
- `lat` and `lon` are written with exactly 2 decimal places.

### 2.3 Weather types

The API reply is turned into exactly one weather type. The rows are checked **top to bottom**, and the first match wins.

| Order | Weather | Matches when |
|---|---|---|
| 1 | STORM | `weather_code` is 95, 96 or 99 (thunderstorm) |
| 2 | RAIN | `weather_code` is 51–67 or 80–82, **or** `precipitation` > 0 |
| 3 | DRY | `temperature_2m` is 30 °C or more |
| 4 | NEUTRAL | anything else (including snow and fog) |

### 2.4 What each weather does

Every effect only touches the **farm map** and happens **once**, at the moment the weather updates.

**Rain**
- Every tile whose ground is a `Crop` **and** `Waterable` has its ground set to `wateredResult()`. This is the same growth as hand-watering.
- Only crops are watered. `Dirt` is also `Waterable`, but rain does **not** turn Dirt into Puddles.
- Rain does not use `WaterAction` and does not call `wateredBy(...)`. There is no stamina cost, no watering can, no healing and no Melon stamina bonus.

**Storm**

Lightning strikes **3 different random tiles** on the farm map. The station's tile is never struck. On each struck tile:
- an actor standing there takes **20 damage**;
- if the ground is `Chargeable` (e.g. a Puddle), it is charged with `applyCharge()` and no fire starts;
- otherwise a fire starts: `location.addItem(new Fire(2, 5, 3))`. It burns for 2 turns, and anyone in it burns for 3 turns at 5 damage per turn.

**Dry**
- Every Puddle on the farm dries up and becomes Dirt.
- Each `Crop` on the farm has a **25% chance** to wither and become Dirt, using an injected `Random`.

**Neutral**
- Nothing changes.

### 2.5 Order of a weather update

1. The station reaches tick 1, 11, 21…
2. Work out lat/lon from the Farmer's tile.
3. Ask the provider for the weather.
4. Turn the reply into a weather type.
5. Apply that weather's effect to the farm once.
6. Print the weather report.

Example output:

```
Day 1 weather at (-38.11, 145.53): RAIN, 18.2C, 3.1mm
Rain watered 6 crops.

Day 2 weather at (-37.91, 145.13): STORM, 22.0C, 10.0mm
Lightning struck (3, 6) - Fire started.
Lightning struck (7, 1) - the Puddle is now charged.
Lightning struck (6, 2) - Cow takes 20 damage. Fire started.
```

### 2.6 Failure behaviour

If the request fails for any reason (no internet, a timeout after **5 seconds**, an error status, bad JSON, or a missing field), that day's weather is **NEUTRAL**. The game prints:

```
Weather unavailable - calm skies today.
```

The game keeps running and never crashes.

### 2.7 Offline mode

If the environment variable `WEATHER_MODE=offline` is set, the game never goes online. It uses this fixed cycle instead, repeating every 4 weather days:

| Weather day | Weather | weather_code | Temp | Precipitation |
|---|---|---|---|---|
| 1, 5, 9… | RAIN | 61 | 18.0 °C | 4.0 mm |
| 2, 6, 10… | STORM | 95 | 22.0 °C | 10.0 mm |
| 3, 7, 11… | DRY | 0 | 34.0 °C | 0.0 mm |
| 4, 8, 12… | NEUTRAL | 2 | 20.0 °C | 0.0 mm |

Any other value of `WEATHER_MODE`, or no value, means live mode.

## 3. API

### 3.1 Dynamic request

```
GET https://api.open-meteo.com/v1/forecast
    ?latitude={lat}
    &longitude={lon}
    &current=temperature_2m,precipitation,weather_code
```

`{lat}` and `{lon}` come from the Farmer's current tile (Section 2.2), so the URL changes as the Farmer moves around the farm.

**Example:** the Farmer at (8, 4) →

```
https://api.open-meteo.com/v1/forecast?latitude=-38.11&longitude=145.53&current=temperature_2m,precipitation,weather_code
```

### 3.2 Response schema

Only these three fields are read. Everything else in the reply is ignored.

```json
{
  "current": {
    "temperature_2m": 18.2,
    "precipitation": 3.1,
    "weather_code": 61
  }
}
```

| Field | Type | Unit | Used for |
|---|---|---|---|
| `current.temperature_2m` | number | °C | DRY check |
| `current.precipitation` | number | mm | RAIN check |
| `current.weather_code` | integer | WMO code | STORM / RAIN check |

### 3.3 API key

Open-Meteo is free and needs **no API key and no sign-up**, so there are no secrets to store or commit. If a keyed provider is ever added, its key must be read from an environment variable or a local `.env` file (already in `.gitignore`) and never committed.

### 3.4 External dependencies

None. HTTP requests use Java 17's built-in `java.net.http.HttpClient`.

## 4. Architecture

### 4.1 New abstractions and their implementations

**`WeatherProvider`** (interface): gets the weather for a request.

```java
WeatherSnapshot fetch(WeatherRequest request);
```

| Class | What it does |
|---|---|
| `OpenMeteoWeatherProvider` | Builds the dynamic URL, calls Open-Meteo with a 5 s timeout, reads the 3 fields. Throws `WeatherUnavailableException` on any failure. |
| `FixtureWeatherProvider` | Returns the fixed offline cycle based on the weather day. Never goes online. |
| `FallbackWeatherProvider` | Wraps another provider. If it throws, returns a NEUTRAL snapshot (code 2, 20 °C, 0 mm) and prints the "unavailable" message. |

**`WeatherEffect`** (interface): changes the farm for one weather type.

```java
WeatherReport apply(WeatherWorldContext context, WeatherSnapshot snapshot);
```

| Class | What it does |
|---|---|
| `RainWeatherEffect` | Waters every waterable crop on the farm. |
| `StormWeatherEffect` | Lightning on 3 random tiles: damage, charge Puddles, start Fires. |
| `DryWeatherEffect` | Dries Puddles into Dirt; withers crops at 25%. |

NEUTRAL has no effect class.

### 4.2 Higher-level classes that use the abstractions

| Class | Type | Uses |
|---|---|---|
| `WeatherController` | Coordinator | Holds a `WeatherProvider` and a registry of `WeatherEffect`s, typed only as the interfaces. Fetches the weather, picks the effect, applies it once and returns the report lines. |
| `WeatherStation` | `Ground` | Counts ticks, builds the `WeatherRequest` from the Farmer's tile, and asks the controller to update. Never mentions a concrete provider or effect. |

### 4.3 Supporting classes

| Class | What it does |
|---|---|
| `WeatherRequest` | Holds x, y and the weather day. `latitude()` and `longitude()` apply the tile formula. |
| `WeatherSnapshot` | Holds the weather code, temperature and precipitation. `condition()` applies the weather-type table. This is the only place the table exists. |
| `WeatherCondition` | Enum: `STORM`, `RAIN`, `DRY`, `NEUTRAL`. |
| `WeatherReport` | List of message lines to print. |
| `WeatherWorldContext` | Holds the farm `GameMap`, a `Random`, and the station's `Location`. |
| `WeatherEffectRegistry` | Maps each `WeatherCondition` to its `WeatherEffect`. Registering the same condition twice is an error. |
| `WeatherUnavailableException` | Thrown by the live provider when a request fails. |

### 4.4 Wiring

Only `StackQueueValleyWorld` creates the concrete classes:

1. Read `WEATHER_MODE`. If it is `offline`, use `FixtureWeatherProvider`; otherwise use `FallbackWeatherProvider(new OpenMeteoWeatherProvider())`.
2. Register `RainWeatherEffect`, `StormWeatherEffect` and `DryWeatherEffect` in a `WeatherEffectRegistry`.
3. Create the `WeatherController` with the provider and the registry.
4. Set farm tile (4, 6) to a `WeatherStation` built with the controller and the Farmer.

No engine files are changed.

### 4.5 Packages

```
src/game/weather/              WeatherProvider, WeatherEffect, WeatherRequest, WeatherSnapshot,
                               WeatherCondition, WeatherReport, WeatherWorldContext,
                               WeatherEffectRegistry, WeatherController, WeatherUnavailableException
src/game/weather/providers/    OpenMeteoWeatherProvider, FixtureWeatherProvider, FallbackWeatherProvider
src/game/weather/effects/      RainWeatherEffect, StormWeatherEffect, DryWeatherEffect
src/game/grounds/              WeatherStation
```

### 4.6 Class diagram (summary)

```
            WeatherStation (Ground) ──────► WeatherController
                                              │            │
                                              ▼            ▼
                               «interface» WeatherProvider   WeatherEffectRegistry ──► «interface» WeatherEffect
                                 ▲          ▲          ▲                                 ▲         ▲         ▲
                         OpenMeteo    Fixture    Fallback                             Rain     Storm      Dry
```

## 5. How to run

**Live mode** (default, needs internet, no key):

```bash
./gradlew run
```

**Offline mode** (fixed RAIN → STORM → DRY → NEUTRAL cycle):

```bash
WEATHER_MODE=offline ./gradlew run
```

On Windows PowerShell:

```powershell
$env:WEATHER_MODE="offline"; ./gradlew run
```

## 6. Extending

Adding a new weather (e.g. SNOW) only needs:

1. a new `WeatherCondition` value;
2. a new row in the weather-type table in `WeatherSnapshot`;
3. a new `WeatherEffect` class registered in `StackQueueValleyWorld`.

`WeatherController` and `WeatherStation` do not change.
