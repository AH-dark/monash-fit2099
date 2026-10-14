package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.items.PickUpAction;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actors.animals.Cow;
import game.items.produce.RawParsnip;
import game.items.tools.Hoe;
import game.support.FixedRandom;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that {@link ForagingBehaviour} never tries to eat carried items that are not food.
 */
class ForagingBehaviourCarriedItemsTest {
    private final ForagingBehaviour behaviour = new ForagingBehaviour();

    @Test
    void carriedToolIsIgnoredInFavourOfFoodUnderfoot() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Cow forager = new Cow(new FixedRandom());
        map.addActor(forager, map.at(1, 1));
        Hoe hoe = new Hoe();
        forager.getInventory().add(hoe);
        RawParsnip food = new RawParsnip();
        map.at(1, 1).addItem(food);

        Action action = behaviour.operate(forager, map.at(1, 1));

        assertInstanceOf(PickUpAction.class, action);
        action.execute(forager, map);
        assertTrue(forager.getInventory().getItems().contains(food));
        assertTrue(forager.getInventory().getItems().contains(hoe));
    }

    @Test
    void carryingOnlyToolsWithNoFoodInReachYieldsNoAction() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Cow forager = new Cow(new FixedRandom());
        map.addActor(forager, map.at(1, 1));
        forager.getInventory().add(new Hoe());

        assertNull(behaviour.operate(forager, map.at(1, 1)));
        assertEquals(1, forager.getInventory().getItems().size());
    }
}
