package game.actions;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.animals.Chicken;
import game.actors.animals.Cow;
import game.items.produce.Egg;
import game.items.produce.Milk;
import game.items.produce.RawParsnip;
import game.items.produce.RawTomato;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link FeedAction}, covering the feeding rule and the fix that
 * drops produce next to the animal rather than next to the farmer.
 */
class FeedActionTest {

    /**
     * Counts how many items of the given type sit at or near a location.
     *
     * @param center the location whose neighbourhood is inspected
     * @param type the item class to count
     * @return the number of matching items on the tile and its neighbours
     */
    private int countItemsAround(Location center, Class<? extends Item> type) {
        int count = 0;
        List<Location> tiles = new java.util.ArrayList<>(center.getNearbyLocations(1));
        tiles.add(center);
        for (Location tile : tiles) {
            for (Item item : tile.getItems()) {
                if (type.isInstance(item)) {
                    count++;
                }
            }
        }
        return count;
    }

    @Test
    void feedingDropsProduceNextToTheAnimalNotTheFarmer() throws Exception {
        GameMap map = TestMaps.dirtMap(10, 3);
        TestFarmer farmer = new TestFarmer(20);
        Cow cow = new Cow(new Random(1));
        RawParsnip food = new RawParsnip();
        farmer.getInventory().add(food);

        // Farmer at (0,1), cow far away at (8,1) so their neighbourhoods do not overlap.
        map.addActor(farmer, map.at(0, 1));
        map.addActor(cow, map.at(8, 1));
        Location farmerLoc = map.at(0, 1);
        Location cowLoc = map.at(8, 1);

        FeedAction action = new FeedAction(cow, cow, food, food);
        action.execute(farmer, map);

        assertEquals(1, countItemsAround(cowLoc, Milk.class),
                "Milk should drop next to the cow");
        assertEquals(0, countItemsAround(farmerLoc, Milk.class),
                "No milk should drop next to the farmer");
    }

    @Test
    void feedingConsumesStaminaAndRemovesFood() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 3);
        TestFarmer farmer = new TestFarmer(20);
        Chicken chicken = new Chicken(new Random(2));
        // RawTomato's farmer effect raises max health, leaving stamina untouched
        // so the 2-point feeding cost is observed in isolation.
        RawTomato food = new RawTomato();
        farmer.getInventory().add(food);

        map.addActor(farmer, map.at(0, 1));
        map.addActor(chicken, map.at(2, 1));

        FeedAction action = new FeedAction(chicken, chicken, food, food);
        String result = action.execute(farmer, map);

        assertEquals(18, farmer.getStatistic(ActorStatistics.STAMINA),
                "Feeding costs 2 stamina");
        assertFalse(farmer.getInventory().getItems().contains(food),
                "The food item is consumed from inventory");
        assertTrue(result.contains("feeds"), "Result describes the feeding");
    }

    @Test
    void feedingSucceedsAtExactlyTwoStaminaAndLeavesTheFarmerAtZero() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 3);
        TestFarmer farmer = new TestFarmer(2);
        Cow cow = new Cow(new Random(4));
        RawTomato food = new RawTomato();
        farmer.getInventory().add(food);
        map.addActor(farmer, map.at(0, 1));
        map.addActor(cow, map.at(2, 1));

        new FeedAction(cow, cow, food, food).execute(farmer, map);

        assertEquals(0, farmer.getStatistic(ActorStatistics.STAMINA));
        assertFalse(farmer.getInventory().getItems().contains(food));
        assertEquals(1, countItemsAround(map.at(2, 1), Milk.class));
    }

    @Test
    void menuDescriptionNamesTheFoodAndTheAnimal() {
        TestFarmer farmer = new TestFarmer(20);
        Chicken chicken = new Chicken(new Random(5));
        RawParsnip food = new RawParsnip();

        String description = new FeedAction(chicken, chicken, food, food).menuDescription(farmer);

        assertTrue(description.contains(food.toString()));
        assertTrue(description.contains("Chicken"));
        assertTrue(description.contains(farmer.toString()));
    }

    @Test
    void feedingFailsWhenTooTired() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 3);
        TestFarmer farmer = new TestFarmer(1);
        Chicken chicken = new Chicken(new Random(3));
        RawParsnip food = new RawParsnip();
        farmer.getInventory().add(food);

        map.addActor(farmer, map.at(0, 1));
        map.addActor(chicken, map.at(2, 1));

        FeedAction action = new FeedAction(chicken, chicken, food, food);
        String result = action.execute(farmer, map);

        assertEquals(1, farmer.getStatistic(ActorStatistics.STAMINA),
                "Stamina is unchanged when the farmer is too tired");
        assertTrue(farmer.getInventory().getItems().contains(food),
                "The food item is kept when feeding fails");
        assertTrue(result.contains("too tired"), "Result explains the failure");
        assertEquals(0, countItemsAround(map.at(2, 1), Egg.class),
                "No egg drops when feeding fails");
    }
}
