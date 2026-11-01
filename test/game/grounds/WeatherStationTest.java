package game.grounds;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.crops.ParsnipCrop;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.weather.WeatherController;
import game.weather.WeatherCondition;
import game.weather.WeatherEffectRegistry;
import game.weather.WeatherRequest;
import game.weather.WeatherSnapshot;
import game.weather.effects.DryWeatherEffect;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests when the Weather Station updates the weather and which tile it asks about.
 * A stub provider records every request instead of going online.
 */
public class WeatherStationTest {

    /** Every request the station sent, in order. */
    private final List<WeatherRequest> requests = new ArrayList<>();

    /**
     * Creates a station whose controller records requests and always reports calm weather.
     *
     * @param farmer the actor the station follows
     * @return the station
     */
    private WeatherStation station(TestFarmer farmer) {
        WeatherController controller = new WeatherController(request -> {
            requests.add(request);
            return new WeatherSnapshot(2, 20.0, 0.0);
        }, new WeatherEffectRegistry());
        return new WeatherStation(controller, farmer, new Random(0));
    }

    /**
     * Ticks the station the given number of times.
     *
     * @param station the station
     * @param location the station's tile
     * @param ticks how many ticks to run
     */
    private void tick(WeatherStation station, Location location, int ticks) {
        for (int i = 0; i < ticks; i++) {
            station.tick(location);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "1, 1",
            "10, 1",
            "11, 2",
            "20, 2",
            "21, 3"
    })
    void updatesOnTheFirstTickAndThenEveryTenTicks(int ticks, int expectedUpdates) throws Exception {
        GameMap farm = TestMaps.dirtMap(10, 7);
        TestFarmer farmer = new TestFarmer(20);
        farm.addActor(farmer, farm.at(8, 4));
        WeatherStation station = station(farmer);
        farm.at(4, 6).setGround(station);

        tick(station, farm.at(4, 6), ticks);

        assertEquals(expectedUpdates, requests.size());
    }

    @Test
    void eachUpdateIsTheNextWeatherDay() throws Exception {
        GameMap farm = TestMaps.dirtMap(10, 7);
        TestFarmer farmer = new TestFarmer(20);
        farm.addActor(farmer, farm.at(1, 1));
        WeatherStation station = station(farmer);
        farm.at(4, 6).setGround(station);

        tick(station, farm.at(4, 6), 21);

        assertEquals(List.of(1, 2, 3), requests.stream().map(WeatherRequest::day).toList());
    }

    @ParameterizedTest
    @CsvSource({
            "8, 4",
            "0, 0",
            "9, 6"
    })
    void asksAboutTheFarmersTileOnTheFarm(int x, int y) throws Exception {
        GameMap farm = TestMaps.dirtMap(10, 7);
        TestFarmer farmer = new TestFarmer(20);
        farm.addActor(farmer, farm.at(x, y));
        WeatherStation station = station(farmer);
        farm.at(4, 5).setGround(station);

        station.tick(farm.at(4, 5));

        assertEquals(x, requests.get(0).x());
        assertEquals(y, requests.get(0).y());
    }

    @Test
    void usesTileZeroZeroWhenTheFarmerIsOffTheFarm() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(10, 7);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        TestFarmer farmer = new TestFarmer(20);
        mines.addActor(farmer, mines.at(7, 3));
        WeatherStation station = station(farmer);
        farm.at(4, 6).setGround(station);

        station.tick(farm.at(4, 6));

        assertEquals(0, requests.get(0).x());
        assertEquals(0, requests.get(0).y());
    }

    @Test
    void noActorCanEnterTheStation() {
        TestFarmer farmer = new TestFarmer(20);

        assertFalse(station(farmer).canActorEnter(farmer));
    }

    @Test
    void successiveUpdatesConsumeTheInjectedRandomSequence() throws Exception {
        GameMap farm = TestMaps.dirtMap(3, 1);
        farm.at(1, 0).setGround(new ParsnipCrop());
        ParsnipCrop survivingCrop = new ParsnipCrop();
        farm.at(2, 0).setGround(survivingCrop);
        WeatherEffectRegistry registry = new WeatherEffectRegistry();
        registry.register(WeatherCondition.DRY, new DryWeatherEffect());
        WeatherController controller = new WeatherController(
                request -> new WeatherSnapshot(0, 34.0, 0.0), registry);
        WeatherStation station = new WeatherStation(controller, new TestFarmer(20),
                new FixedRandom(24, 25, 25, 24));
        farm.at(0, 0).setGround(station);

        station.tick(farm.at(0, 0));
        assertInstanceOf(Dirt.class, farm.at(1, 0).getGround());
        assertSame(survivingCrop, farm.at(2, 0).getGround());

        ParsnipCrop replacement = new ParsnipCrop();
        farm.at(1, 0).setGround(replacement);
        tick(station, farm.at(0, 0), 10);
        assertSame(replacement, farm.at(1, 0).getGround());
        assertInstanceOf(Dirt.class, farm.at(2, 0).getGround());
    }
}
