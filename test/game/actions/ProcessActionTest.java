package game.actions;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.grounds.facilities.DryingRack;
import game.grounds.facilities.PreservesJar;
import game.items.processing.DriedProduct;
import game.items.produce.RawParsnip;
import game.items.produce.RawTomato;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link ProcessAction}.
 */
class ProcessActionTest {

    @Test
    void processingReplacesOnlyTheChosenItemAndReportsBothNames() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        RawParsnip chosen = new RawParsnip();
        RawParsnip kept = new RawParsnip();
        RawTomato tomato = new RawTomato();
        farmer.getInventory().add(chosen);
        farmer.getInventory().add(kept);
        farmer.getInventory().add(tomato);

        String result = new ProcessAction(new DryingRack(), chosen, chosen, "East").execute(farmer, map);

        List<Item> items = farmer.getInventory().getItems();
        assertEquals(3, items.size());
        assertFalse(items.contains(chosen));
        assertTrue(items.contains(kept));
        assertTrue(items.contains(tomato));
        assertEquals(1, items.stream().filter(DriedProduct.class::isInstance).count());
        assertTrue(result.contains("Test Bob"));
        assertTrue(result.contains("Dried Parsnip"));
    }

    @Test
    void processedItemWrapsTheGivenProductRatherThanACopy() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        RawTomato tomato = new RawTomato();
        farmer.getInventory().add(tomato);
        int maxHealth = farmer.getMaximumStatistic(ActorStatistics.HEALTH);

        new ProcessAction(new PreservesJar(), tomato, tomato, "East").execute(farmer, map);
        Item preserved = farmer.getInventory().getItems().get(0);
        preserved.allowableActions(farmer, map).get(0).execute(farmer, map);

        assertEquals(maxHealth + 2, farmer.getMaximumStatistic(ActorStatistics.HEALTH));
        assertTrue(farmer.getInventory().getItems().isEmpty());
    }

    @Test
    void menuNamesItemFacilityAndDirection() {
        TestFarmer farmer = new TestFarmer(20);
        RawParsnip parsnip = new RawParsnip();

        String menu = new ProcessAction(new PreservesJar(), parsnip, parsnip, "West").menuDescription(farmer);

        assertTrue(menu.contains("Parsnip"));
        assertTrue(menu.contains("Preserves Jar"));
        assertTrue(menu.contains("West"));
    }

    @Test
    void menuOmitsDirectionWhenNoneIsGiven() {
        TestFarmer farmer = new TestFarmer(20);
        RawParsnip parsnip = new RawParsnip();

        String menu = new ProcessAction(new DryingRack(), parsnip, parsnip, "").menuDescription(farmer);

        assertTrue(menu.contains("Drying Rack"));
        assertFalse(menu.contains(" to the "));
    }
}
