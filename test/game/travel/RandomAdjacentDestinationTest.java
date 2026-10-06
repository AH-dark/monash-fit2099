package game.travel;

import edu.monash.fit2099.engine.positions.GameMap;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests for {@link RandomAdjacentDestination}, covering the way it avoids tiles
 * the actor could not legally occupy.
 */
class RandomAdjacentDestinationTest {

    @Test
    void resolvePicksScriptedFreeNeighbour() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));

        RandomAdjacentDestination destination = new RandomAdjacentDestination(new FixedRandom(0));

        assertSame(map.at(0, 0), destination.resolve(farmer, map.at(1, 1)),
                "The first free neighbour is chosen when index zero is drawn");
    }

    @Test
    void resolveSkipsTilesOccupiedByActors() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer bystander = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        map.addActor(bystander, map.at(0, 0));

        RandomAdjacentDestination destination = new RandomAdjacentDestination(new FixedRandom(0));

        assertSame(map.at(0, 1), destination.resolve(farmer, map.at(1, 1)),
                "An occupied neighbour is skipped, so index zero is the next free tile");
    }

    @Test
    void resolveReturnsNullWhenEveryNeighbourIsBlocked() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 2);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer bystander = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 0));
        map.addActor(bystander, map.at(0, 1));

        RandomAdjacentDestination destination = new RandomAdjacentDestination(new FixedRandom());

        assertNull(destination.resolve(farmer, map.at(0, 0)),
                "With nowhere free to land the destination resolves to nothing");
    }
}
