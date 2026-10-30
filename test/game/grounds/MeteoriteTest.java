package game.grounds;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BreakAction;
import game.items.minerals.CopperOre;
import game.items.minerals.Diamond;
import game.items.tools.Pickaxe;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Meteorite}: it blocks its tile and breaks into minerals.
 */
class MeteoriteTest {

    private Location breakMeteorite(int roll) throws Exception {
        GameMap map = TestMaps.dirtMap(2, 1);
        Location crater = map.at(1, 0);
        Meteorite meteorite = new Meteorite(new FixedRandom(roll));
        crater.setGround(meteorite);
        TestFarmer farmer = new TestFarmer(10);
        farmer.getInventory().add(new Pickaxe());
        map.addActor(farmer, map.at(0, 0));

        assertFalse(crater.canActorEnter(farmer), "Nobody can stand on a meteorite");
        assertInstanceOf(BreakAction.class, meteorite.allowableActions(farmer, crater, "East").get(0));
        new BreakAction(meteorite, crater).execute(farmer, map);
        return crater;
    }

    @Test
    void brokenMeteoriteLeavesDirtAndCopperOre() throws Exception {
        Location crater = breakMeteorite(Meteorite.DIAMOND_CHANCE);

        assertInstanceOf(Dirt.class, crater.getGround());
        assertEquals(1, crater.getItems().size(), "A roll at the chance finds no diamond");
        assertInstanceOf(CopperOre.class, crater.getItems().get(0));
    }

    @Test
    void luckyRollAlsoRevealsADiamond() throws Exception {
        Location crater = breakMeteorite(Meteorite.DIAMOND_CHANCE - 1);

        assertInstanceOf(Diamond.class, crater.getItems().get(1));
    }
}
