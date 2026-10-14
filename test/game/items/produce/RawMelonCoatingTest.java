package game.items.produce;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.CoatAction;
import game.actors.creatures.Bat;
import game.coatings.MelonCoating;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.weapons.Sword;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests REQ4 integration between RawMelon and the coating system.
 */
class RawMelonCoatingTest {

    @Test
    void rawMelonProvidesMelonCoating() {
        RawMelon melon = new RawMelon();

        assertInstanceOf(
                MelonCoating.class,
                melon.provideCoating()
        );
    }

    @Test
    void carriedRawMelonOffersCoatActionAndIsConsumed() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Sword sword = new Sword();
        RawMelon melon = new RawMelon();

        map.addActor(farmer, map.at(1, 1));

        farmer.getInventory().add(sword);
        farmer.getInventory().add(melon);

        ActionList actions = sword.allowableActions(farmer, map);

        assertEquals(1, actions.size());
        assertInstanceOf(CoatAction.class, actions.get(0));

        actions.get(0).execute(farmer, map);

        assertFalse(
                farmer.getInventory().getItems().contains(melon)
        );
    }

    @Test
    void appliedMelonCoatingExplodesOnSwordAttack() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);

        TestFarmer farmer = new TestFarmer(20);
        Sword sword = new Sword();
        RawMelon melon = new RawMelon();

        map.addActor(farmer, map.at(2, 3));

        farmer.getInventory().add(sword);
        farmer.getInventory().add(melon);

        ActionList actions = sword.allowableActions(farmer, map);
        actions.get(0).execute(farmer, map);

        Bat target = new Bat();
        TestFarmer bystander = new TestFarmer(20);

        map.addActor(target, map.at(2, 2));
        map.addActor(bystander, map.at(3, 2));

        sword.attack(farmer, target, map);

        assertEquals(
                85,
                bystander.getStatistic(ActorStatistics.HEALTH)
        );

        assertEquals(
                85,
                farmer.getStatistic(ActorStatistics.HEALTH)
        );
    }
}
