package game.coatings;

import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.CoatAction;
import game.actors.creatures.Bat;
import game.statuses.Burning;
import game.support.TestFarmer;
import game.support.TestMaps;
import game.items.Fire;
import game.weapons.Sword;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests REQ4 integration between Fire and the coating system.
 */
class FireCoatingTest {

    @Test
    void fireProvidesFireCoating() {
        Fire fire = new Fire(3, 10, 2);

        assertInstanceOf(
                FireCoating.class,
                fire.provideCoating()
        );
    }

    @Test
    void adjacentFireOffersCoatAction() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Sword sword = new Sword();
        Fire fire = new Fire(3, 10, 2);

        map.addActor(farmer, map.at(1, 1));
        farmer.getInventory().add(sword);

        Location fireLocation = map.at(1, 0);
        fireLocation.addItem(fire);

        ActionList actions = sword.allowableActions(farmer, map);

        assertEquals(1, actions.size());
        assertInstanceOf(CoatAction.class, actions.get(0));

        actions.get(0).execute(farmer, map);

        assertTrue(
                fireLocation.getItems().contains(fire),
                "Fire should remain after coating the sword"
        );
    }

    @Test
    void fireCoatedSwordBurnsTargetOnAttack() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);

        TestFarmer farmer = new TestFarmer(20);
        Sword sword = new Sword();
        Fire fire = new Fire(3, 10, 2);

        map.addActor(farmer, map.at(2, 2));
        farmer.getInventory().add(sword);

        map.at(2, 1).addItem(fire);

        ActionList actions = sword.allowableActions(farmer, map);

        actions.get(0).execute(farmer, map);

        Bat bat = new Bat();
        map.addActor(bat, map.at(3, 2));

        sword.attack(farmer, bat, map);

        assertTrue(
                bat.hasStatus(Burning.class),
                "Fire coating should burn the target even if the sword attack misses"
        );
    }
}