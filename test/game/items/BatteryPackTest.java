package game.items;

import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.CoatAction;
import game.capabilities.Coatable;
import game.coatings.ChargedCoating;
import game.coatings.Coating;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link BatteryPack}: it coats a weapon with charge once and is then used up.
 */
class BatteryPackTest {

    @Test
    void drainingCarriedPackAfterOwnerLeavesMapStillConsumesIt() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        TestFarmer farmer = new TestFarmer(10);
        BatteryPack pack = new BatteryPack();
        farmer.getInventory().add(pack);
        map.addActor(farmer, map.at(0, 0));
        map.removeActor(farmer);

        pack.onCoatingApplied(farmer, map);

        assertTrue(farmer.getInventory().getItems().isEmpty());
        assertFalse(map.contains(farmer));
    }

    @Test
    void coatingFromACarriedPackUsesItUp() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        TestFarmer farmer = new TestFarmer(10);
        BatteryPack pack = new BatteryPack();
        farmer.getInventory().add(pack);
        map.addActor(farmer, map.at(0, 0));
        RecordingCoatable sword = new RecordingCoatable();

        new CoatAction(sword, pack).execute(farmer, map);

        assertInstanceOf(ChargedCoating.class, sword.coating);
        assertFalse(farmer.getInventory().getItems().contains(pack));
    }

    @Test
    void coatingFromAPackLyingNextToTheActorUsesItUp() throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        TestFarmer farmer = new TestFarmer(10);
        BatteryPack pack = new BatteryPack();
        map.at(1, 0).addItem(pack);
        map.addActor(farmer, map.at(0, 0));

        new CoatAction(new RecordingCoatable(), pack).execute(farmer, map);

        assertTrue(map.at(1, 0).getItems().isEmpty(), "The pack on the ground is drained too");
    }

    /**
     * A coatable that remembers the last coating it received.
     */
    private static class RecordingCoatable implements Coatable {
        private Coating coating;

        @Override
        public void applyCoating(Coating coating) {
            this.coating = coating;
        }
    }
}
