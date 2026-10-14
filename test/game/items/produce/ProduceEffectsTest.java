package game.items.produce;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.ConsumeAction;
import game.actions.FeedAction;
import game.actors.animals.Chicken;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the eat option every carried produce offers and the farmer-feeding effects.
 */
class ProduceEffectsTest {

    @Test
    void everyCarriedProduceOffersExactlyOneEatActionNamingIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        map.addActor(farmer, map.at(1, 1));
        List<Product> produce = List.of(new RawParsnip(), new RawTomato(), new RawMelon(),
                new RawStrawberry(false), new RawCauliflower());
        for (Product item : produce) {
            farmer.getInventory().add(item);

            ActionList actions = item.allowableActions(farmer, map);

            assertEquals(1, actions.size(), item.toString());
            Action eat = assertInstanceOf(ConsumeAction.class, actions.get(0));
            assertTrue(eat.menuDescription(farmer).contains(item.toString()));
        }
    }

    @Test
    void carriedFarmerFoodOffersFeedingAnAdjacentAnimal() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        Chicken chicken = new Chicken(new Random(1));
        map.addActor(farmer, map.at(0, 1));
        map.addActor(chicken, map.at(1, 1));
        List<Item> foods = List.of(new RawParsnip(), new RawTomato());
        for (Item food : foods) {
            farmer.getInventory().add(food);

            ActionList actions = food.allowableActions(chicken, map.at(1, 1));

            assertEquals(1, actions.size(), food.toString());
            assertInstanceOf(FeedAction.class, actions.get(0), food.toString());
        }
    }

    @Test
    void carriedFarmerFoodOffersNothingTowardsANonFeedableActor() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer stranger = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        map.addActor(stranger, map.at(1, 1));
        List<Item> foods = List.of(new RawParsnip(), new RawTomato());
        for (Item food : foods) {
            farmer.getInventory().add(food);

            assertEquals(0, food.allowableActions(stranger, map.at(1, 1)).size(), food.toString());
        }
    }

    @Test
    void parsnipFedToAFarmerRaisesMaximumStaminaOnly() {
        TestFarmer farmer = new TestFarmer(20);

        String result = new RawParsnip().applyFoodEffectOnFarmer(farmer);

        assertEquals(21, farmer.getMaximumStatistic(ActorStatistics.STAMINA));
        assertEquals(100, farmer.getMaximumStatistic(ActorStatistics.HEALTH));
        assertTrue(result.contains("Test Bob"));
    }

    @Test
    void tomatoFedToAFarmerRaisesMaximumHealthOnly() {
        TestFarmer farmer = new TestFarmer(20);

        String result = new RawTomato().applyFoodEffectOnFarmer(farmer);

        assertEquals(102, farmer.getMaximumStatistic(ActorStatistics.HEALTH));
        assertEquals(20, farmer.getMaximumStatistic(ActorStatistics.STAMINA));
        assertTrue(result.contains("Test Bob"));
    }
}
