package game.items.minerals;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.TradeResult;
import game.grounds.Rock;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Tests for {@link Stone} sales when the merchant has no room to build.
 */
class StoneTest {

    @Test
    void stoneSoldToAMerchantWithEveryNeighbourOccupiedStillPaysButBuildsNoRock() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 2);
        TestFarmer seller = new TestFarmer(20);
        TestFarmer merchantStandIn = new TestFarmer(20);
        Location merchantTile = map.at(0, 0);
        map.addActor(merchantStandIn, merchantTile);
        map.addActor(seller, map.at(0, 1));
        Stone stone = new Stone();

        TradeResult result = stone.sell(seller, merchantTile);

        assertEquals(10, result.coins(), "A stone is worth ten coins");
        assertFalse(map.at(0, 1).getGround() instanceof Rock, "No rock is built under the seller");
        assertFalse(merchantTile.getGround() instanceof Rock, "No rock is built under the merchant");
        assertFalse(result.message().contains("Rock"),
                "The sale does not claim a rock was built, but was: " + result.message());
    }

    @Test
    void advertisedSellingPriceMatchesWhatTheSalePays() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer seller = new TestFarmer(20);
        map.addActor(seller, map.at(0, 0));
        Stone stone = new Stone();

        assertEquals(stone.getSellingPrice(), stone.sell(seller, map.at(1, 1)).coins());
    }
}
