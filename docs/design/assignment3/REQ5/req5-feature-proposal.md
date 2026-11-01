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
