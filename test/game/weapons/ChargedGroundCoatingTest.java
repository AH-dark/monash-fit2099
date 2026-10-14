package game.weapons;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.CoatAction;
import game.actors.creatures.Bat;
import game.grounds.Puddle;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * Tests REQ4 integration between charged ground and weapon coatings.
 */
class ChargedGroundCoatingTest {

    @Test
    void unchargedChargeableGroundDoesNotOfferCoating() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Sword sword = new Sword();

        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(sword);

        map.at(1, 0).setGround(new Puddle());

        ActionList actions = sword.allowableActions(farmer, map);

        assertEquals(0, actions.size());
    }

    @Test
    void adjacentChargedGroundOffersCoatAction() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Sword sword = new Sword();

        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(sword);

        Puddle puddle = new Puddle();
        puddle.applyCharge();

        map.at(1, 0).setGround(puddle);

        ActionList actions = sword.allowableActions(farmer, map);

        assertEquals(1, actions.size());
        assertInstanceOf(CoatAction.class, actions.get(0));
    }

    @Test
    void chargedGroundCoatingDealsThirtyDamageEvenWhenSwordMisses()
            throws Exception {

        GameMap map = TestMaps.dirtMap(5, 5);

        TestFarmer farmer = new TestFarmer(20);

        // 85 forces the Sword attack itself to miss.
        Sword sword = new Sword(new FixedRandom(85));

        map.addActor(farmer, map.at(2, 2));
        farmer.getInventory().add(sword);

        Puddle puddle = new Puddle();
        puddle.applyCharge();

        map.at(2, 1).setGround(puddle);

        ActionList actions = sword.allowableActions(farmer, map);

        actions.get(0).execute(farmer, map);

        Bat bat = new Bat();
        map.addActor(bat, map.at(3, 2));

        sword.attack(farmer, bat, map);

        assertEquals(
                20,
                bat.getStatistic(ActorStatistics.HEALTH)
        );
    }

    private static class FixedRandom extends Random {

        private final int value;

        FixedRandom(int value) {
            this.value = value;
        }

        @Override
        public int nextInt(int bound) {
            return value % bound;
        }
    }
}