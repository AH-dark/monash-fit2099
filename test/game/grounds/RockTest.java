package game.grounds;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BreakAction;
import game.items.tools.Pickaxe;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Rock}, covering the stone it drops, the dirt it leaves behind,
 * and the shockwave that may throw the breaker aside.
 */
class RockTest {

    /**
     * Builds a three by three map with a pickaxe-carrying farmer in the middle and
     * a rock immediately to their west.
     *
     * @param random the random source driving the rock
     * @return the prepared map
     * @throws Exception when the engine fails to build the map
     */
    private GameMap mapWithRockBesideFarmer(FixedRandom random, TestFarmer farmer) throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        farmer.getInventory().add(new Pickaxe());
        map.addActor(farmer, map.at(1, 1));
        map.at(0, 1).setGround(new Rock(random));
        return map;
    }

    @Test
    void breakingRockDropsStoneAndBecomesDirt() throws Exception {
        TestFarmer farmer = new TestFarmer(20);
        // Scripted 1 keeps the shockwave from firing, isolating the drop behaviour.
        GameMap map = mapWithRockBesideFarmer(new FixedRandom(1), farmer);
        Location rockTile = map.at(0, 1);
        Rock rock = (Rock) rockTile.getGround();

        new BreakAction(rock, rockTile).execute(farmer, map);

        assertEquals('.', rockTile.getGround().getDisplayChar(),
                "A broken rock leaves dirt behind");
        assertEquals("Stone", rockTile.getItems().get(0).toString(),
                "Breaking a rock always drops a stone");
    }

    @Test
    void shockwaveThrowsBreakerToAdjacentTile() throws Exception {
        TestFarmer farmer = new TestFarmer(20);
        // Scripted 0 fires the shockwave, then 0 picks the first free neighbour.
        GameMap map = mapWithRockBesideFarmer(new FixedRandom(0, 0), farmer);
        Location rockTile = map.at(0, 1);
        Rock rock = (Rock) rockTile.getGround();

        new BreakAction(rock, rockTile).execute(farmer, map);

        assertSame(map.at(0, 0), map.locationOf(farmer),
                "The shockwave throws the breaker onto the first free neighbouring tile");
    }

    @Test
    void shockwaveThrowsBreakerToATileBesideTheRockRatherThanBesideThemselves() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new Pickaxe());
        // The farmer stands diagonally off the rock, so the tiles beside the rock and
        // the tiles beside the farmer are two different sets.
        map.addActor(farmer, map.at(3, 3));
        Location rockTile = map.at(2, 2);
        // Scripted 0 fires the shockwave, then 0 picks the first free tile.
        Rock rock = new Rock(new FixedRandom(0, 0));
        rockTile.setGround(rock);

        new BreakAction(rock, rockTile).execute(farmer, map);

        assertSame(map.at(1, 1), map.locationOf(farmer),
                "The shockwave comes from the rock, so the breaker lands beside the rock");
    }

    @Test
    void shockwaveWithNowhereToThrowTheBreakerLeavesThemInPlace() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 2);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new Pickaxe());
        map.addActor(farmer, map.at(0, 1));
        Location rockTile = map.at(0, 0);
        // Scripted 0 fires the shockwave; the only neighbour of the rock is the breaker's own tile.
        Rock rock = new Rock(new FixedRandom(0));
        rockTile.setGround(rock);

        String result = new BreakAction(rock, rockTile).execute(farmer, map);

        assertSame(map.at(0, 1), map.locationOf(farmer), "The breaker is not moved");
        assertEquals("Stone", rockTile.getItems().get(0).toString(), "The stone still drops");
        assertTrue(result.contains("nowhere"), "The blocked shockwave is reported, but was: " + result);
    }

    @Test
    void rockCannotBeEntered() throws Exception {
        TestFarmer farmer = new TestFarmer(20);

        assertFalse(new Rock().canActorEnter(farmer), "A rock blocks the way");
    }

    @Test
    void rockOffersBreakActionFromAdjacentTile() throws Exception {
        TestFarmer farmer = new TestFarmer(20);
        GameMap map = mapWithRockBesideFarmer(new FixedRandom(1), farmer);
        Location rockTile = map.at(0, 1);

        assertEquals(1, rockTile.getGround().allowableActions(farmer, rockTile, "West").size(),
                "A rock offers exactly one break action to an adjacent actor");
    }
}
