package game.world;

import edu.monash.fit2099.engine.GameEngineException;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.positions.World;
import game.actors.Farmer;
import game.actors.Merchant;
import game.actors.animals.Chicken;
import game.actors.animals.Cow;
import game.actors.creatures.Bat;
import game.actors.creatures.CaveGhost;
import game.actors.creatures.Slime;
import game.actors.creatures.Witch;
import game.actors.creatures.mossback.Mossback;
import game.events.*;
import game.grounds.*;
import game.grounds.crops.*;
import game.grounds.facilities.CookingStation;
import game.grounds.facilities.DryingRack;
import game.grounds.facilities.PreservesJar;
import game.grounds.travel.Ladder;
import game.grounds.travel.TeleportCircle;
import game.items.AlienDevice;
import game.items.minerals.Geode;
import game.items.produce.RawParsnip;
import game.time.DayNightCycle;
import game.time.FarmClock;
import game.travel.FixedDestination;
import game.weather.WeatherCondition;
import game.weather.WeatherController;
import game.weather.WeatherEffectRegistry;
import game.weather.WeatherProvider;
import game.weather.effects.DryWeatherEffect;
import game.weather.effects.RainWeatherEffect;
import game.weather.effects.StormWeatherEffect;
import game.weather.providers.FallbackWeatherProvider;
import game.weather.providers.FixtureWeatherProvider;
import game.weather.providers.OpenMeteoWeatherProvider;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Configures the Stack Queue Valley world, map, and starting actors.
 *
 * @author Haoran Qin
 * Modified by:
 */
public class StackQueueValleyWorld extends World {
    /**
     * Width of the mines map, in tiles.
     */
    private static final int MINES_WIDTH = 10;

    /**
     * Height of the mines map, in tiles.
     */
    private static final int MINES_HEIGHT = 7;

    /**
     * Keeps the farm's time and tells the night events when each phase begins.
     */
    private final DayNightCycle dayNightCycle = new DayNightCycle(FarmClock.standard());

    /**
     * Constructor.
     *
     * @param display the Display that will display this World.
     */
    public StackQueueValleyWorld(Display display) {
        super(display);
    }

    /**
     * Creates the farm and mines maps and places their starting content.
     *
     * <p>This includes farm facilities and actors, mining and travel features,
     * hostile creatures in the mines, and the player.
     *
     * @throws Exception if the world cannot be initialised
     */
    public void initialise() throws Exception {
        DefaultGroundCreator groundCreator = new DefaultGroundCreator();
        groundCreator.registerGround('.', Dirt::new);
        groundCreator.registerGround(',', Soil::new);
        groundCreator.registerGround('~', Puddle::new);
        groundCreator.registerGround('P', ParsnipCrop::new);
        groundCreator.registerGround('T', TomatoCrop::new);
        groundCreator.registerGround('J', PreservesJar::new);
        groundCreator.registerGround('R', DryingRack::new);
        groundCreator.registerGround('K', CookingStation::new);
        groundCreator.registerGround('S', StrawberryCrop::new);
        groundCreator.registerGround('M', MelonCrop::new);
        groundCreator.registerGround('C', CauliflowerCrop::new);
        groundCreator.registerGround('\'', StrawberrySeedling::new);
        groundCreator.registerGround('v', StrawberrySprout::new);
        groundCreator.registerGround('y', CauliflowerSprout::new);
        groundCreator.registerGround('t', MelonSprout::new);

        List<String> farm = Arrays.asList(
                "..P....T,.",
                "..C.S,',..",
                "KMy,,v.P..",
                ".,,Tt,,...",
                // Both facilities remain beside the operating tile at (1,4).
                "J.R,.,,...",
                ".P..,,....",
                ".......T,."
        );

        GameMap farmMap = new PlantingGameMap("Stack Queue Valley", groundCreator, farm);
        this.addGameMap(farmMap);

        // The mines start as bare dirt. Every mining and travelling feature is placed
        // programmatically in placeMiningContent, so that edits to the farm layout above and
        // edits to the mine contents below never touch the same lines.
        List<String> mines = Collections.nCopies(MINES_HEIGHT, ".".repeat(MINES_WIDTH));
        GameMap minesMap = new GameMap("The Mines", groundCreator, mines);
        this.addGameMap(minesMap);

        placeMiningContent(farmMap, minesMap);
        placeHostileCreatures(minesMap);
        scheduleNightEvents(farmMap);

        farmMap.addActor(new Merchant(), farmMap.at(8, 5));
        // Place one Chicken and one Cow on distinct free Dirt tiles.
        farmMap.addActor(new Chicken(), farmMap.at(4, 4));
        farmMap.addActor(new Cow(), farmMap.at(6, 2));

        farmMap.addActor(new Mossback(), farmMap.at(5, 0));
        farmMap.at(4, 0).addItem(new RawParsnip());
        farmMap.at(6, 0).addItem(new RawParsnip());
        // Leave a distant target after the adjacent produce is gathered and eaten.
        farmMap.at(8, 1).addItem(new RawParsnip());

        Farmer farmer = new Farmer("Bob");
        this.addPlayer(farmer, farmMap.at(0, 1));


        WeatherProvider provider;
        String weatherMode = System.getenv("WEATHER_MODE");
        if ("offline".equals(weatherMode)) {
            provider = new FixtureWeatherProvider();
        }
        else {
            provider = new FallbackWeatherProvider(new OpenMeteoWeatherProvider());
        }
        WeatherEffectRegistry registry = new WeatherEffectRegistry();
        registry.register(WeatherCondition.RAIN, new RainWeatherEffect());
        registry.register(WeatherCondition.STORM, new StormWeatherEffect());
        registry.register(WeatherCondition.DRY, new DryWeatherEffect());

        WeatherController controller = new WeatherController(provider, registry);
        farmMap.at(4, 6).setGround(new WeatherStation(controller, farmer, new Random()));
    }

    /**
     * Plays one round with the current time shown first, then moves the farm's clock
     * forward and prints any phase change and night event it brings. Nothing more is
     * printed once the player has left the game.
     *
     * @throws GameEngineException if the engine fails while processing the round
     */
    @Override
    protected void gameLoop() throws GameEngineException {
        display.println(dayNightCycle.time().describe());
        super.gameLoop();
        if (!stillRunning()) {
            return;
        }
        for (String message : dayNightCycle.advance()) {
            display.println(message);
        }
    }

    /**
     * Subscribes the night events to the day-night cycle. Only the farm has a night
     * sky, so the mines are never affected.
     *
     * @param farmMap the farm map
     */
    private void scheduleNightEvents(GameMap farmMap) {
        WardSurvey wards = new WardSurvey();
        Random random = new Random();
        List<FarmEvent> events = List.of(
                new CrowRaid(wards, random),
                new LightningStrike(wards, random),
                new WeedInvasion(wards, random),
                new MeteoriteImpact(wards, random),
                new FairyBlessing(wards, random));
        dayNightCycle.subscribe(new FarmEventScheduler(farmMap, events, random));
    }

    /**
     * Places the hostile creatures required in the mines.
     *
     * <p>The creatures are placed on ordinary traversable dirt tiles so they do not
     * interfere with ladders, teleport circles, mining nodes, or other mine features.
     *
     * @param minesMap the mines map
     * @throws GameEngineException if a creature cannot be placed
     */
    private void placeHostileCreatures(GameMap minesMap)
            throws GameEngineException {

        minesMap.addActor(new Bat(), minesMap.at(8, 0));
        minesMap.addActor(new Slime(), minesMap.at(5, 5));
        minesMap.addActor(new CaveGhost(), minesMap.at(2, 1));
        minesMap.addActor(new Witch(), minesMap.at(8, 3));
    }

    /**
     * Places the mining and travelling features on the farm and in the mines.
     *
     * <p>Grounds and items are placed before any actor is added, because the engine
     * refuses to place an actor on a tile that cannot be entered.
     *
     * @param farmMap the farm map
     * @param minesMap the mines map
     */
    private void placeMiningContent(GameMap farmMap, GameMap minesMap) {
        placeLadders(farmMap, minesMap);
        placeTeleportCircles(farmMap, minesMap);
        placeBreakables(minesMap);
        placeAlienDevice(farmMap, minesMap);
    }

    /**
     * Places the ladders leading down to the mines and back up again.
     *
     * @param farmMap the farm map
     * @param minesMap the mines map
     */
    private void placeLadders(GameMap farmMap, GameMap minesMap) {
        pairLadders(farmMap.at(0, 0), minesMap.at(0, 0));
        pairLadders(farmMap.at(9, 6), minesMap.at(9, 6));
    }

    /**
     * Builds two ladders that lead to each other.
     *
     * <p>Creating both ends together is what guarantees that every ladder on the farm
     * has a matching ladder in the mines, so the farmer can always climb back up.
     *
     * @param above the ladder tile on the farm
     * @param below the ladder tile in the mines
     */
    private void pairLadders(Location above, Location below) {
        above.setGround(new Ladder(List.of(new FixedDestination(below, "the mines below"))));
        below.setGround(new Ladder(List.of(new FixedDestination(above, "the farm above"))));
    }

    /**
     * Places the teleportation circles on both maps.
     *
     * @param farmMap the farm map
     * @param minesMap the mines map
     */
    private void placeTeleportCircles(GameMap farmMap, GameMap minesMap) {
        pairTeleportCircles(farmMap.at(1, 0), minesMap.at(5, 3));
        pairTeleportCircles(farmMap.at(9, 0), minesMap.at(0, 6));
    }

    /**
     * Builds two teleportation circles that lead to each other.
     *
     * @param onFarm the circle tile on the farm
     * @param inMines the circle tile in the mines
     */
    private void pairTeleportCircles(Location onFarm, Location inMines) {
        onFarm.setGround(new TeleportCircle(
                List.of(new FixedDestination(inMines, "a sigil deep in the mines"))));
        inMines.setGround(new TeleportCircle(
                List.of(new FixedDestination(onFarm, "a sigil back on the farm"))));
    }

    /**
     * Places the rocks, copper nodes, and geodes throughout the mines.
     *
     * @param minesMap the mines map
     */
    private void placeBreakables(GameMap minesMap) {
        // A wall of rock across the middle of the mines. The gaps above and below it
        // mean the farmer can either break through or walk around.
        for (int y = 1; y <= 4; y++) {
            minesMap.at(3, y).setGround(new Rock());
        }
        minesMap.at(6, 1).setGround(new Rock());
        minesMap.at(7, 4).setGround(new Rock());

        // Every copper node has a puddle beside it, so the charge it releases when it
        // breaks has somewhere to settle.
        minesMap.at(2, 3).setGround(new CopperNode());
        minesMap.at(1, 3).setGround(new Puddle());
        minesMap.at(2, 4).setGround(new Puddle());

        minesMap.at(6, 5).setGround(new CopperNode());
        minesMap.at(6, 4).setGround(new Puddle());

        minesMap.at(8, 2).setGround(new CopperNode());
        minesMap.at(8, 1).setGround(new Puddle());

        minesMap.at(1, 1).addItem(new Geode());
        minesMap.at(4, 5).addItem(new Geode());
        minesMap.at(8, 5).addItem(new Geode());
    }

    /**
     * Leaves the alien device lying on the farm for the farmer to find.
     *
     * @param farmMap the farm map
     * @param minesMap the mines map
     */
    private void placeAlienDevice(GameMap farmMap, GameMap minesMap) {
        farmMap.at(1, 1).addItem(new AlienDevice(List.of(
                new FixedDestination(farmMap.at(5, 3), "the middle of the farm"),
                new FixedDestination(minesMap.at(5, 1), "the heart of the mines"))));
    }
}
