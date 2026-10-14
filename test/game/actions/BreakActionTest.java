package game.actions;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.grounds.Rock;
import game.items.tools.Pickaxe;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link BreakAction}, covering the tool requirement that guards every
 * breakable thing.
 */
class BreakActionTest {

    @Test
    void breakingWithoutBreakingToolLeavesTargetIntact() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        Location rockTile = map.at(0, 1);
        Rock rock = new Rock(new FixedRandom());
        rockTile.setGround(rock);

        String result = new BreakAction(rock, rockTile).execute(farmer, map);

        assertEquals('O', rockTile.getGround().getDisplayChar(),
                "Without a breaking tool the rock is untouched");
        assertTrue(result.contains("Pickaxe"),
                "The failure explains that a pickaxe is needed, but was: " + result);
    }

    @Test
    void menuDescriptionNamesTheActorAndTheTarget() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new Pickaxe());
        map.addActor(farmer, map.at(1, 1));
        Location rockTile = map.at(0, 1);
        Rock rock = new Rock(new FixedRandom());
        rockTile.setGround(rock);

        String description = new BreakAction(rock, rockTile).menuDescription(farmer);

        assertTrue(description.contains("Test Bob") && description.contains("Rock"),
                "The menu entry names the actor and the target, but was: " + description);
    }
}
