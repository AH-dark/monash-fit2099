package game.grounds;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BreakAction;
import game.items.tools.Pickaxe;
import game.statuses.Charged;
import game.support.ChargeableDirt;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link CopperNode}, covering the ore it drops and the charge it spreads
 * to any surrounding ground able to hold one.
 */
class CopperNodeTest {

    /**
     * Builds a three by three map with a pickaxe-carrying farmer in the middle and a
     * copper node immediately to their west.
     *
     * @param farmer the farmer to place
     * @return the prepared map
     * @throws Exception when the engine fails to build the map
     */
    private GameMap mapWithNodeBesideFarmer(TestFarmer farmer) throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        farmer.getInventory().add(new Pickaxe());
        map.addActor(farmer, map.at(1, 1));
        map.at(0, 1).setGround(new CopperNode());
        return map;
    }

    @Test
    void breakingCopperNodeDropsOreAndBecomesDirt() throws Exception {
        TestFarmer farmer = new TestFarmer(20);
        GameMap map = mapWithNodeBesideFarmer(farmer);
        Location nodeTile = map.at(0, 1);
        CopperNode node = (CopperNode) nodeTile.getGround();

        new BreakAction(node, nodeTile).execute(farmer, map);

        assertEquals('.', nodeTile.getGround().getDisplayChar(),
                "A broken copper node leaves dirt behind");
        assertEquals("Copper ore", nodeTile.getItems().get(0).toString(),
                "Breaking a copper node always drops a copper ore");
    }

    @Test
    void breakingCopperNodeChargesSurroundingGroundThatCanHoldCharge() throws Exception {
        TestFarmer farmer = new TestFarmer(20);
        GameMap map = mapWithNodeBesideFarmer(farmer);
        Location nodeTile = map.at(0, 1);
        CopperNode node = (CopperNode) nodeTile.getGround();
        ChargeableDirt neighbour = new ChargeableDirt();
        map.at(0, 0).setGround(neighbour);

        new BreakAction(node, nodeTile).execute(farmer, map);

        assertTrue(neighbour.hasStatus(Charged.class),
                "Ground next to a broken copper node becomes charged");
    }

    @Test
    void breakingCopperNodeLeavesGroundThatCannotHoldChargeAlone() throws Exception {
        TestFarmer farmer = new TestFarmer(20);
        GameMap map = mapWithNodeBesideFarmer(farmer);
        Location nodeTile = map.at(0, 1);
        CopperNode node = (CopperNode) nodeTile.getGround();
        Location plainNeighbour = map.at(0, 0);

        new BreakAction(node, nodeTile).execute(farmer, map);

        assertFalse(plainNeighbour.getGround().hasStatus(Charged.class),
                "Ordinary dirt cannot hold a charge, so it is left alone");
    }

    @Test
    void copperNodeCannotBeEntered() throws Exception {
        TestFarmer farmer = new TestFarmer(20);

        assertFalse(new CopperNode().canActorEnter(farmer),
                "A copper node blocks the way");
    }

    @Test
    void copperNodeOffersBreakActionFromAdjacentTile() throws Exception {
        TestFarmer farmer = new TestFarmer(20);
        GameMap map = mapWithNodeBesideFarmer(farmer);
        Location nodeTile = map.at(0, 1);

        assertEquals(1, nodeTile.getGround().allowableActions(farmer, nodeTile, "West").size(),
                "A copper node offers exactly one break action to an adjacent actor");
    }
}
