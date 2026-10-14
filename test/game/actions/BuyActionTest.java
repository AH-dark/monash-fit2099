package game.actions;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actors.Farmer;
import game.actors.Merchant;
import game.capabilities.Buyable;
import game.capabilities.TradeResult;
import game.grounds.crops.ParsnipCrop;
import game.items.produce.RawParsnip;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link BuyAction}: the coin check, the amount charged and the menu text.
 */
class BuyActionTest {

    /** A buyable whose cost and charged amount are chosen by the test. */
    private static final class Seeds implements Buyable {
        private final int cost;
        private final int charged;
        private Actor buyer;
        private Location merchantLocation;

        Seeds(int cost, int charged) {
            this.cost = cost;
            this.charged = charged;
        }

        @Override
        public int getCost() {
            return cost;
        }

        @Override
        public TradeResult buy(Actor actor, Location location) {
            buyer = actor;
            merchantLocation = location;
            return new TradeResult(charged, "Seeds handed over");
        }

        @Override
        public String toString() {
            return "Magic Seeds";
        }
    }

    private GameMap map;
    private Farmer farmer;
    private Merchant merchant;

    private void setUpTrade(int coins) throws Exception {
        map = TestMaps.dirtMap(5, 5);
        farmer = new Farmer("Bob");
        merchant = new Merchant();
        map.addActor(farmer, map.at(1, 2));
        map.addActor(merchant, map.at(2, 2));
        farmer.modifyStatistic(ActorStatistics.MANA, StatisticOperations.DECREASE, 10000 - coins);
    }

    @Test
    void farmerWithExactlyTheCostCanBuyAndIsChargedTheTradedAmount() throws Exception {
        setUpTrade(300);
        Seeds seeds = new Seeds(300, 300);

        String result = new BuyAction(seeds, merchant).execute(farmer, map);

        assertEquals(0, farmer.getStatistic(ActorStatistics.MANA));
        assertSame(farmer, seeds.buyer);
        assertSame(map.at(2, 2), seeds.merchantLocation, "The purchase happens at the merchant");
        assertEquals("Seeds handed over", result);
    }

    @Test
    void farmerOneCoinShortCannotBuyAndNothingHappens() throws Exception {
        setUpTrade(299);
        Seeds seeds = new Seeds(300, 300);

        String result = new BuyAction(seeds, merchant).execute(farmer, map);

        assertEquals(299, farmer.getStatistic(ActorStatistics.MANA));
        assertNull(seeds.buyer, "The item's purchase effect never runs");
        assertTrue(result.contains("Magic Seeds"));
        assertTrue(result.contains("not have sufficient coins"));
    }

    @Test
    void chargeComesFromTheTradeOutcomeNotTheListedCost() throws Exception {
        setUpTrade(1000);
        Seeds freebie = new Seeds(300, 0);

        new BuyAction(freebie, merchant).execute(farmer, map);

        assertEquals(1000, farmer.getStatistic(ActorStatistics.MANA));
        assertSame(farmer, freebie.buyer);
    }

    @Test
    void buyingAParsnipCropPlantsItBesideTheMerchantWithThreeParsnipsAndCosts250() throws Exception {
        setUpTrade(10000);

        String result = new BuyAction(new ParsnipCrop(), merchant).execute(farmer, map);

        assertEquals(9750, farmer.getStatistic(ActorStatistics.MANA));
        long crops = map.at(2, 2).getNearbyLocations(1).stream()
                .filter(tile -> tile.getGround() instanceof ParsnipCrop).count();
        assertEquals(1, crops);
        int parsnips = 0;
        for (int x : map.getXRange()) {
            for (int y : map.getYRange()) {
                for (Item item : map.at(x, y).getItems()) {
                    if (item instanceof RawParsnip) {
                        parsnips++;
                    }
                }
            }
        }
        assertEquals(3, parsnips);
        assertTrue(result.contains("Parsnip"));
    }

    @Test
    void merchantWithNowhereToPlantChargesNothing() throws Exception {
        setUpTrade(10000);
        for (Location tile : map.at(2, 2).getNearbyLocations(1)) {
            tile.setGround(new ParsnipCrop());
        }

        new BuyAction(new ParsnipCrop(), merchant).execute(farmer, map);

        assertEquals(10000, farmer.getStatistic(ActorStatistics.MANA));
    }

    @Test
    void menuDescriptionNamesTheItemForSale() {
        Farmer buyer = new Farmer("Bob");

        String description = new BuyAction(new Seeds(1, 1), new Merchant()).menuDescription(buyer);

        assertTrue(description.contains("Magic Seeds"));
        assertTrue(description.contains("buys"));
    }
}
