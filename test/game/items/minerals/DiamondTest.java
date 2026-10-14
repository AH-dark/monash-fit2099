package game.items.minerals;

import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.capabilities.TradeResult;
import game.items.tools.Pickaxe;
import game.support.FixedRandom;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Diamond} sales and the merchant's chance to take an extra item.
 */
class DiamondTest {

    @Test
    void honestSaleLeavesTheInventoryUntouched() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer seller = new TestFarmer(20);
        map.addActor(seller, map.at(0, 0));
        Item pickaxe = new Pickaxe();
        seller.getInventory().add(pickaxe);
        // Scripted 1 means the merchant does not steal.
        Diamond diamond = new Diamond(new FixedRandom(1));

        TradeResult result = diamond.sell(seller, map.at(1, 1));

        assertEquals(5000, result.coins(), "A diamond is worth five thousand coins");
        assertTrue(seller.getInventory().getItems().contains(pickaxe));
        assertFalse(result.message().contains("took"), "Nothing is reported stolen, but was: " + result.message());
    }

    @Test
    void theftAttemptOnAnEmptyInventoryTakesNothing() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer seller = new TestFarmer(20);
        map.addActor(seller, map.at(0, 0));
        // Scripted 0 means the merchant tries to steal, and no index draw may follow.
        Diamond diamond = new Diamond(new FixedRandom(0));

        TradeResult result = diamond.sell(seller, map.at(1, 1));

        assertEquals(5000, result.coins());
        assertTrue(seller.getInventory().getItems().isEmpty());
        assertFalse(result.message().contains("took"));
    }

    @Test
    void theftTakesTheRandomlyChosenItemAndNamesIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer seller = new TestFarmer(20);
        map.addActor(seller, map.at(0, 0));
        Item first = new Pickaxe();
        Item second = new Stone();
        seller.getInventory().add(first);
        seller.getInventory().add(second);
        // Scripted 0 triggers the theft, then 1 picks the second carried item.
        Diamond diamond = new Diamond(new FixedRandom(0, 1));

        TradeResult result = diamond.sell(seller, map.at(1, 1));

        assertEquals(List.of(first), seller.getInventory().getItems());
        assertTrue(result.message().contains("Stone"), "The stolen item is named, but was: " + result.message());
        assertEquals(5000, result.coins(), "The theft does not reduce the payment");
    }

    @Test
    void advertisedSellingPriceMatchesWhatTheSalePays() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer seller = new TestFarmer(20);
        map.addActor(seller, map.at(0, 0));
        Diamond diamond = new Diamond(new FixedRandom(1));

        assertEquals(diamond.getSellingPrice(), diamond.sell(seller, map.at(1, 1)).coins());
    }
}
