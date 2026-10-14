package game.travel;

import edu.monash.fit2099.engine.positions.GameMap;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.TeleportAction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link UnreliableDestination}, covering both branches of an unreliable
 * journey and the fact that the menu keeps the malfunction to itself.
 */
class UnreliableDestinationTest {

    @Test
    void theChosenDestinationIsReachedWhenTheJourneyGoesWell() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));

        // Scripted 0 keeps the device working as intended.
        UnreliableDestination destination = new UnreliableDestination(
                new FixedDestination(map.at(2, 2)),
                new FixedDestination(map.at(0, 0)),
                new FixedRandom(0));

        assertSame(map.at(2, 2), destination.resolve(farmer, map.at(1, 1)),
                "A working device takes the traveller where they chose");
    }

    @Test
    void aMalfunctionSendsTheTravellerToTheFallback() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));

        // Scripted 1 makes the device malfunction.
        UnreliableDestination destination = new UnreliableDestination(
                new FixedDestination(map.at(2, 2)),
                new FixedDestination(map.at(0, 0)),
                new FixedRandom(1));

        assertSame(map.at(0, 0), destination.resolve(farmer, map.at(1, 1)),
                "A malfunctioning device takes the traveller somewhere else entirely");
    }

    @Test
    void theMenuNamesOnlyTheIntendedDestination() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        UnreliableDestination destination = new UnreliableDestination(
                new FixedDestination(map.at(2, 2), "the mine shaft"),
                new FixedDestination(map.at(0, 0), "a random corner"),
                new FixedRandom());

        assertEquals("the mine shaft", destination.describe(),
                "The traveller has no way of knowing in advance that the journey will go wrong");
    }

    @Test
    void defaultRandomSourceEndsAtEitherTheIntendedTileOrTheFallback() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));

        UnreliableDestination destination = new UnreliableDestination(
                new FixedDestination(map.at(2, 2)),
                new FixedDestination(map.at(0, 0)));
        Location landing = destination.resolve(farmer, map.at(1, 1));

        assertTrue(landing == map.at(2, 2) || landing == map.at(0, 0),
                "The journey ends at one of the two configured places, never anywhere else");
    }

    @Test
    void malfunctionIntoABlockedFallbackLeavesTheTravellerWhereTheyWere() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        map.addActor(new TestFarmer(20), map.at(0, 0));

        UnreliableDestination destination = new UnreliableDestination(
                new FixedDestination(map.at(2, 2), "the shed"),
                new FixedDestination(map.at(0, 0)),
                new FixedRandom(1));
        String result = new TeleportAction(destination, "teleports").execute(farmer, map);

        assertSame(map.at(1, 1), map.locationOf(farmer),
                "A malfunction onto an occupied tile does not move the traveller");
        assertTrue(result.contains("the shed"), "Only the intended destination is named, but was: " + result);
    }
}
