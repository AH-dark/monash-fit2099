package game.items.produce;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.ItemAbility;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actions.SellAction;
import game.actors.Farmer;
import game.actors.Merchant;
import game.support.FixedRandom;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Milk}: the merchant pays the full price or nothing.
 */
class MilkTest {
    private GameMap map;
    private Farmer farmer;
    private Merchant merchant;

    private void setUpSale() throws Exception {
        map = TestMaps.dirtMap(3, 3);
        farmer = new Farmer("Bob");
        merchant = new Merchant();
        map.addActor(farmer, map.at(0, 1));
        map.addActor(merchant, map.at(1, 1));
        farmer.modifyStatistic(ActorStatistics.MANA, StatisticOperations.DECREASE, 1000);
    }

    @Test
    void milkIsAPortableBottleListedAtSixtyCoins() {
        Milk milk = new Milk();

        assertEquals("Bottle of Milk", milk.toString());
        assertEquals(60, milk.getSellingPrice());
        assertTrue(milk.hasAbility(ItemAbility.PORTABLE));
    }

    @Test
    void winningRollPaysSixtyCoinsForTheMilk() throws Exception {
        setUpSale();
        Milk milk = new Milk(new FixedRandom(0));
        farmer.getInventory().add(milk);

        String result = new SellAction(milk, merchant).execute(farmer, map);

        assertEquals(9060, farmer.getStatistic(ActorStatistics.MANA));
        assertFalse(farmer.getInventory().getItems().contains(milk));
        assertTrue(result.contains("60"));
    }

    @Test
    void losingRollStillTakesTheMilkButPaysNothing() throws Exception {
        setUpSale();
        Milk milk = new Milk(new FixedRandom(1));
        farmer.getInventory().add(milk);

        String result = new SellAction(milk, merchant).execute(farmer, map);

        assertEquals(9000, farmer.getStatistic(ActorStatistics.MANA));
        assertFalse(farmer.getInventory().getItems().contains(milk));
        assertTrue(merchant.getInventory().getItems().contains(milk));
        assertTrue(result.contains("nothing"));
    }
}
