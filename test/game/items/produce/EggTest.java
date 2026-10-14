package game.items.produce;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.statistics.StatisticOperations;
import game.actions.SellAction;
import game.actors.animals.Chicken;
import game.actors.Farmer;
import game.actors.Merchant;
import game.grounds.Dirt;
import game.grounds.Rock;
import game.support.FixedRandom;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EggTest {
    @Test
    void successfulEggSaleUsesTheOnlyValidChickenDestination() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        Location merchantLocation = map.at(2, 2);
        map.addActor(farmer, map.at(1, 2));
        map.addActor(merchant, merchantLocation);
        for (Location tile : merchantLocation.getNearbyLocations(1)) {
            tile.setGround(new Rock());
        }
        Location free = map.at(3, 2);
        free.setGround(new Dirt());
        Egg egg = new Egg(new FixedRandom(0, 0));
        farmer.getInventory().add(egg);

        new SellAction(egg, merchant).execute(farmer, map);

        assertInstanceOf(Chicken.class, free.getActor());
        assertEquals(10000, farmer.getStatistic(ActorStatistics.MANA));
        assertFalse(farmer.getInventory().getItems().contains(egg));
    }

    @Test
    void failedHatchRollPaysTheListedPriceWithoutPlacingAChicken() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(1, 2));
        map.addActor(merchant, map.at(2, 2));
        farmer.modifyStatistic(ActorStatistics.MANA, StatisticOperations.DECREASE, 500);
        Egg egg = new Egg(new FixedRandom(1));
        farmer.getInventory().add(egg);

        String result = new SellAction(egg, merchant).execute(farmer, map);

        assertEquals(40, egg.getSellingPrice());
        assertEquals(9540, farmer.getStatistic(ActorStatistics.MANA));
        assertTrue(result.contains("40"));
        assertFalse(map.at(2, 2).getNearbyLocations(1).stream()
                .anyMatch(tile -> tile.getActor() instanceof Chicken));
    }

    @Test
    void saleStillPaysWhenNoValidChickenDestinationExists() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Farmer farmer = new Farmer("Test");
        Merchant merchant = new Merchant();
        map.addActor(farmer, map.at(1, 2));
        map.addActor(merchant, map.at(2, 2));
        farmer.modifyStatistic(ActorStatistics.MANA, StatisticOperations.DECREASE, 100);
        for (Location tile : map.at(2, 2).getNearbyLocations(1)) {
            tile.setGround(new Rock());
        }
        Egg egg = new Egg(new FixedRandom(0));
        farmer.getInventory().add(egg);

        new SellAction(egg, merchant).execute(farmer, map);

        assertEquals(9940, farmer.getStatistic(ActorStatistics.MANA));
        assertFalse(farmer.getInventory().getItems().contains(egg));
        assertFalse(map.at(2, 2).getNearbyLocations(1).stream()
                .anyMatch(tile -> tile.getActor() instanceof Chicken));
    }
}
