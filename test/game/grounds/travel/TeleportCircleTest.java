package game.grounds.travel;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.items.Fire;
import game.statuses.Burning;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.travel.FixedDestination;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link TeleportCircle}, covering the journey it offers and the ring of
 * fire it leaves behind on arrival.
 */
class TeleportCircleTest {

    /**
     * Counts how many fires are lying on a location.
     *
     * @param location the location to inspect
     * @return the number of fires present
     */
    private long fireCount(Location location) {
        return location.getItems().stream().filter(item -> item instanceof Fire).count();
    }

    @Test
    void circleIsOnlyUsableWhileStandingOnIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        Location circleTile = map.at(0, 1);
        TeleportCircle circle = new TeleportCircle(List.of(new FixedDestination(map.at(2, 2))));
        circleTile.setGround(circle);

        assertEquals(0, circle.allowableActions(farmer, circleTile, "West").size(),
                "A circle in an adjacent tile offers nothing");
        assertEquals(1, circle.allowableActions(farmer, circleTile, "").size(),
                "A circle underfoot offers its journey");
    }

    @Test
    void circleCarriesTheFarmerToTheOtherMap() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        TestFarmer farmer = new TestFarmer(20);
        Location circleTile = farm.at(1, 1);
        Location arrival = mines.at(1, 1);
        farm.addActor(farmer, circleTile);
        TeleportCircle circle = new TeleportCircle(List.of(new FixedDestination(arrival)));
        circleTile.setGround(circle);

        circle.allowableActions(farmer, circleTile, "").get(0).execute(farmer, farm);

        assertSame(arrival, mines.locationOf(farmer),
                "The circle sends the farmer to its fixed destination on the other map");
    }

    @Test
    void arrivingSetsSurroundingTilesAlightButSparesTheArrivalTile() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        TestFarmer farmer = new TestFarmer(20);
        Location circleTile = farm.at(1, 1);
        Location arrival = mines.at(1, 1);
        farm.addActor(farmer, circleTile);
        TeleportCircle circle = new TeleportCircle(List.of(new FixedDestination(arrival)));
        circleTile.setGround(circle);

        circle.allowableActions(farmer, circleTile, "").get(0).execute(farmer, farm);

        assertEquals(0, fireCount(arrival),
                "The tile the farmer lands on is spared");
        assertEquals(1, fireCount(mines.at(0, 1)),
                "Each surrounding tile is set alight exactly once");
        assertEquals(1, fireCount(mines.at(2, 2)),
                "Diagonally surrounding tiles are set alight too");
        assertEquals(0, fireCount(farm.at(1, 1)),
                "The tile the farmer left behind is not set alight");
    }

    @Test
    void theFireLeftBehindBurnsWhoeverWalksIntoIt() throws Exception {
        List<GameMap> maps = TestMaps.linkedDirtMaps(3, 3);
        GameMap farm = maps.get(0);
        GameMap mines = maps.get(1);
        TestFarmer traveller = new TestFarmer(20);
        TestFarmer wanderer = new TestFarmer(20);
        Location circleTile = farm.at(1, 1);
        Location arrival = mines.at(1, 1);
        farm.addActor(traveller, circleTile);
        TeleportCircle circle = new TeleportCircle(List.of(new FixedDestination(arrival)));
        circleTile.setGround(circle);
        circle.allowableActions(traveller, circleTile, "").get(0).execute(traveller, farm);

        Location burningTile = mines.at(0, 1);
        mines.addActor(wanderer, burningTile);
        int before = wanderer.getStatistic(ActorStatistics.HEALTH);
        burningTile.tick();

        assertTrue(wanderer.hasStatus(Burning.class),
                "Walking into the fire sets the wanderer burning");

        for (int turn = 0; turn < TeleportCircle.FIRE_BURN_DURATION; turn++) {
            wanderer.tickStatuses(burningTile);
        }

        assertEquals(before - TeleportCircle.FIRE_BURN_DAMAGE * TeleportCircle.FIRE_BURN_DURATION,
                wanderer.getStatistic(ActorStatistics.HEALTH),
                "The burn costs five health a turn for three turns");
    }
}
