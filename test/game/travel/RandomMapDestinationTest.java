package game.travel;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.actions.TeleportAction;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link RandomMapDestination}, covering the way it gathers only tiles the
 * traveller could legally occupy before choosing between them.
 */
class RandomMapDestinationTest {

    @Test
    void resolvePicksAFreeTileOnTheMapTheActorIsAlreadyOn() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));

        RandomMapDestination destination = new RandomMapDestination(new FixedRandom(0));

        assertSame(map.at(0, 0), destination.resolve(farmer, map.at(1, 1)),
                "The first free tile is chosen when index zero is drawn");
    }

    @Test
    void resolveSkipsTilesOccupiedByActors() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer bystander = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        map.addActor(bystander, map.at(0, 0));

        RandomMapDestination destination = new RandomMapDestination(new FixedRandom(0));

        assertSame(map.at(0, 1), destination.resolve(farmer, map.at(1, 1)),
                "An occupied tile is skipped, so index zero is the next free one");
    }

    @Test
    void resolveReturnsNullWhenThereIsNowhereFreeToLand() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 2);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer bystander = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 0));
        map.addActor(bystander, map.at(0, 1));

        RandomMapDestination destination = new RandomMapDestination(new FixedRandom());

        assertNull(destination.resolve(farmer, map.at(0, 0)),
                "With every tile taken the destination resolves to nothing");
    }

    @Test
    void resolveStaysOnTheMapTheActorIsStandingOn() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap farm = maps.get(0);
        TestFarmer farmer = new TestFarmer(20);
        farm.addActor(farmer, farm.at(1, 1));

        RandomMapDestination destination = new RandomMapDestination(new FixedRandom(0));
        Location landing = destination.resolve(farmer, farm.at(1, 1));

        assertSame(farm, landing.map(),
                "A malfunction strands the traveller on their current map, not the other one");
    }

    @Test
    void defaultRandomSourceLandsOnTheOnlyFreeTile() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 0));
        map.addActor(new TestFarmer(20), map.at(1, 0));

        assertSame(map.at(2, 0), new RandomMapDestination().resolve(farmer, map.at(0, 0)),
                "With a single free tile on the map any random draw lands there");
    }

    @Test
    void menuEntryTellsTheTravellerTheyStayOnThisMap() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));

        String menu = new TeleportAction(new RandomMapDestination(new FixedRandom()), "teleports")
                .menuDescription(farmer);

        assertTrue(menu.contains("this map"), "The menu promises a tile on the current map, but was: " + menu);
    }
}
