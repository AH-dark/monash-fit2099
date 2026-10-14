package game.actions;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actors.Farmer;
import game.actors.Merchant;
import game.capabilities.Sellable;
import game.capabilities.ToolAbility;
import game.grounds.Rock;
import game.grounds.crops.ParsnipCrop;
import game.items.minerals.Geode;
import game.items.minerals.Diamond;
import game.items.minerals.Stone;
import game.support.FixedRandom;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TradingIntegrationTest {
    @Test
    void stoneSaleBuildsRockEvenWhenMerchantIsSurroundedByCrops() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(0, 1));
        map.addActor(merchant, map.at(1, 1));
        for (var tile : map.at(1, 1).getNearbyLocations(1)) {
            tile.setGround(new ParsnipCrop());
        }
        Stone stone = new Stone();
        farmer.getInventory().add(stone);

        new SellAction(stone, merchant).execute(farmer, map);

        assertTrue(map.at(1, 1).getNearbyLocations(1).stream()
                .anyMatch(tile -> tile.getGround() instanceof Rock));
        assertEquals(10000, farmer.getStatistic(ActorStatistics.MANA));
    }

    @Test
    void minedStoneCanBeSoldAtTheCoinCapAndBuildsABreakableRock() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(1, 2));
        map.addActor(merchant, map.at(2, 2));
        Rock rock = new Rock(new FixedRandom(1));
        map.at(0, 2).setGround(rock);
        new BreakAction(rock, map.at(0, 2)).execute(farmer, map);
        Item stone = map.at(0, 2).getItems().get(0);
        map.at(0, 2).removeItem(stone);
        farmer.getInventory().add(stone);
        Sellable sellable = stone.asCapability(Sellable.class).orElse(null);
        assertNotNull(sellable, "The stone produced by mining must be sellable");

        new SellAction(sellable, merchant).execute(farmer, map);

        assertEquals(10000, farmer.getStatistic(ActorStatistics.MANA));
        assertFalse(farmer.getInventory().getItems().contains(stone));
        assertTrue(map.at(2, 2).getNearbyLocations(1).stream()
                .anyMatch(tile -> tile.getGround() instanceof Rock));
    }

    @Test
    void diamondFromACarriedGeodeIsOfferedForSale() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(1, 2));
        map.addActor(merchant, map.at(2, 2));
        Geode geode = new Geode(new FixedRandom(0));
        farmer.getInventory().add(geode);
        new BreakAction(geode).execute(farmer, map);

        boolean offered = false;
        for (var action : merchant.allowableActions(farmer, "East", map)) {
            if (action instanceof SellAction && action.menuDescription(farmer).contains("Diamond")) {
                offered = true;
            }
        }
        assertTrue(offered, "The merchant must offer to buy the diamond produced by a geode");
    }

    @Test
    void diamondSalePaysAndCanRemoveACarriedToolFromTheGame() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(1, 2));
        map.addActor(merchant, map.at(2, 2));
        farmer.modifyStatistic(ActorStatistics.MANA, StatisticOperations.DECREASE, 7500);
        Item hoe = farmer.getInventory().getItems().get(0);
        Diamond diamond = new Diamond(new FixedRandom(0, 0));
        farmer.getInventory().add(diamond);

        new SellAction(diamond, merchant).execute(farmer, map);

        assertEquals(7500, farmer.getStatistic(ActorStatistics.MANA));
        assertFalse(farmer.getInventory().getItems().contains(diamond));
        assertFalse(farmer.getInventory().getItems().contains(hoe));
        assertFalse(merchant.getInventory().getItems().contains(hoe));
        assertFalse(farmer.hasAbility(ToolAbility.CAN_TILL));
    }
}
