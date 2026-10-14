package game.actions;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.items.produce.RawParsnip;
import game.items.produce.RawTomato;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link ConsumeAction}, covering the food effect and the removal of
 * the consumed item from inventory.
 */
class ConsumeActionTest {

    @Test
    void consumingParsnipHealsAndRemovesItem() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        // Damage the farmer so healing is observable.
        farmer.modifyStatistic(ActorStatistics.HEALTH,
                edu.monash.fit2099.engine.statistics.StatisticOperations.DECREASE, 5);
        int before = farmer.getStatistic(ActorStatistics.HEALTH);

        RawParsnip parsnip = new RawParsnip();
        farmer.getInventory().add(parsnip);
        map.addActor(farmer, map.at(1, 1));

        new ConsumeAction(parsnip, parsnip).execute(farmer, map);

        assertEquals(before + 1, farmer.getStatistic(ActorStatistics.HEALTH),
                "Eating a parsnip heals one health point");
        assertFalse(farmer.getInventory().getItems().contains(parsnip),
                "The parsnip is removed from inventory after consumption");
    }

    @Test
    void consumingTomatoRaisesMaximumHealthAndRemovesItem() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        int maxBefore = farmer.getMaximumStatistic(ActorStatistics.HEALTH);

        RawTomato tomato = new RawTomato();
        farmer.getInventory().add(tomato);
        map.addActor(farmer, map.at(1, 1));

        new ConsumeAction(tomato, tomato).execute(farmer, map);

        assertEquals(maxBefore + 2, farmer.getMaximumStatistic(ActorStatistics.HEALTH),
                "Eating a tomato raises maximum health by two");
        assertFalse(farmer.getInventory().getItems().contains(tomato),
                "The tomato is removed from inventory after consumption");
    }

    @Test
    void menuEntryNamesTheEaterAndTheFoodWithoutEatingIt() throws Exception {
        TestFarmer farmer = new TestFarmer(20);
        RawParsnip parsnip = new RawParsnip();
        farmer.getInventory().add(parsnip);

        String entry = new ConsumeAction(parsnip, parsnip).menuDescription(farmer);

        assertTrue(entry.contains(farmer.toString()) && entry.contains(parsnip.toString()),
                "Menu entry names who eats what, but was: " + entry);
        assertTrue(farmer.getInventory().getItems().contains(parsnip),
                "Listing the action in the menu does not consume the item");
    }
}
