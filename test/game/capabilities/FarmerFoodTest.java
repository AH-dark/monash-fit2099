package game.capabilities;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.FeedAction;
import game.actors.animals.Chicken;
import game.items.produce.RawParsnip;
import game.items.produce.RawTomato;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * Tests for the shared {@link FarmerFood#feedActionsFor} default method that
 * both raw produce classes delegate to.
 */
class FarmerFoodTest {

    @Test
    void offersFeedActionWhenTargetIsFeedable() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 3);
        TestFarmer farmer = new TestFarmer(20);
        Chicken chicken = new Chicken(new Random(1));
        map.addActor(farmer, map.at(0, 1));
        map.addActor(chicken, map.at(2, 1));

        RawParsnip parsnip = new RawParsnip();
        ActionList actions = parsnip.feedActionsFor(chicken, map.at(2, 1));

        assertEquals(1, actions.size(), "A feedable target yields exactly one feed action");
        assertInstanceOf(FeedAction.class, actions.get(0), "The action is a FeedAction");
    }

    @Test
    void offersNoFeedActionWhenTargetIsNotFeedable() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 3);
        TestFarmer farmer = new TestFarmer(20);
        TestFarmer other = new TestFarmer(20);
        map.addActor(farmer, map.at(0, 1));
        map.addActor(other, map.at(2, 1));

        RawTomato tomato = new RawTomato();
        ActionList actions = tomato.feedActionsFor(other, map.at(2, 1));

        assertEquals(0, actions.size(), "A non-feedable target yields no feed action");
    }

    @Test
    void bothProduceClassesShareTheSameDiscoveryBehaviour() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 3);
        TestFarmer farmer = new TestFarmer(20);
        Chicken chicken = new Chicken(new Random(4));
        map.addActor(farmer, map.at(0, 1));
        map.addActor(chicken, map.at(2, 1));

        ActionList parsnipActions = new RawParsnip().feedActionsFor(chicken, map.at(2, 1));
        ActionList tomatoActions = new RawTomato().feedActionsFor(chicken, map.at(2, 1));

        assertEquals(parsnipActions.size(), tomatoActions.size(),
                "Both produce classes discover feed actions identically");
    }
}
