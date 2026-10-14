package game.actors;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actions.MoveActorAction;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.BuyAction;
import game.actions.SellAction;
import game.grounds.Rock;
import game.items.produce.Egg;
import game.items.produce.Milk;
import game.support.ScriptedMenuDisplay;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Merchant}: its trading offers and its wandering.
 */
class MerchantTest {

    private static List<String> descriptions(ActionList actions, Class<?> type, Farmer farmer) {
        List<String> result = new ArrayList<>();
        for (Action action : actions) {
            if (type.isInstance(action)) {
                result.add(action.menuDescription(farmer));
            }
        }
        return result;
    }

    @Test
    void offersParsnipTomatoAndSwordForSaleAndNothingToBuyFromAToolOnlyFarmer() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Bob");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(0, 1));
        map.addActor(merchant, map.at(1, 1));

        ActionList actions = merchant.allowableActions(farmer, "East", map);

        assertEquals(3, actions.size());
        assertTrue(descriptions(actions, SellAction.class, farmer).isEmpty(),
                "Hoe, watering can and pickaxe are not sellable");
        List<String> offers = descriptions(actions, BuyAction.class, farmer);
        assertEquals(3, offers.size());
        assertTrue(offers.stream().anyMatch(offer -> offer.contains("Parsnip")));
        assertTrue(offers.stream().anyMatch(offer -> offer.contains("Tomato")));
        assertTrue(offers.stream().anyMatch(offer -> offer.contains("Sword")));
    }

    @Test
    void offersOneSaleForEachCarriedSellableItem() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Bob");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(0, 1));
        map.addActor(merchant, map.at(1, 1));
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Egg());
        farmer.getInventory().add(new Milk());

        ActionList actions = merchant.allowableActions(farmer, "East", map);

        List<String> sales = descriptions(actions, SellAction.class, farmer);
        assertEquals(3, sales.size());
        assertEquals(2, sales.stream().filter(sale -> sale.contains("Egg")).count());
        assertEquals(1, sales.stream().filter(sale -> sale.contains("Milk")).count());
        assertEquals(3, descriptions(actions, BuyAction.class, farmer).size());
    }

    @Test
    void wandersOntoTheOnlyEnterableNeighbour() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Merchant merchant = new Merchant();
        map.addActor(merchant, map.at(1, 1));
        Location open = map.at(2, 2);
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            if (tile != open) {
                tile.setGround(new Rock());
            }
        }

        Action action = merchant.playTurn(new ActionList(), new DoNothingAction(), map, new ScriptedMenuDisplay());
        assertInstanceOf(MoveActorAction.class, action);
        action.execute(merchant, map);

        assertSame(open, map.locationOf(merchant));
    }

    @Test
    void staysPutWhenEveryNeighbourIsBlocked() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Merchant merchant = new Merchant();
        map.addActor(merchant, map.at(1, 1));
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            tile.setGround(new Rock());
        }

        Action action = merchant.playTurn(new ActionList(), new DoNothingAction(), map, new ScriptedMenuDisplay());
        action.execute(merchant, map);

        assertInstanceOf(DoNothingAction.class, action);
        assertSame(map.at(1, 1), map.locationOf(merchant));
    }
}
