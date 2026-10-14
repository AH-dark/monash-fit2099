package game.actions;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actors.Farmer;
import game.actors.Merchant;
import game.capabilities.Sellable;
import game.capabilities.TradeResult;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link SellAction}: item transfer, payment and the menu text.
 */
class SellActionTest {

    /** A sellable trinket whose payout differs from its listed price. */
    private static final class Trinket extends Item implements Sellable {
        private final int payout;
        private Location soldAt;

        Trinket(int payout) {
            super("Shiny Trinket", '*');
            this.payout = payout;
        }

        @Override
        public int getSellingPrice() {
            return 999;
        }

        @Override
        public TradeResult sell(Actor actor, Location location) {
            soldAt = location;
            return new TradeResult(payout, "Trinket sold");
        }
    }

    @Test
    void sellingMovesTheItemToTheMerchantAndPaysTheTradedAmount() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Bob");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(0, 1));
        map.addActor(merchant, map.at(1, 1));
        farmer.modifyStatistic(ActorStatistics.MANA, StatisticOperations.DECREASE, 1000);
        Trinket trinket = new Trinket(75);
        farmer.getInventory().add(trinket);

        String result = new SellAction(trinket, merchant).execute(farmer, map);

        assertEquals(9075, farmer.getStatistic(ActorStatistics.MANA),
                "Payment follows the trade outcome, not the listed price");
        assertFalse(farmer.getInventory().getItems().contains(trinket));
        assertTrue(merchant.getInventory().getItems().contains(trinket));
        assertSame(map.at(1, 1), trinket.soldAt, "The sale happens at the merchant");
        assertEquals("Trinket sold", result);
    }

    @Test
    void menuDescriptionNamesTheItemBeingSold() {
        String description = new SellAction(new Trinket(1), new Merchant()).menuDescription(new Farmer("Bob"));

        assertTrue(description.contains("Shiny Trinket"));
        assertTrue(description.contains("sells"));
    }
}
