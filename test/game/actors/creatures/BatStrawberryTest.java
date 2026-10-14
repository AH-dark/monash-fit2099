package game.actors.creatures;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import edu.monash.fit2099.engine.weapons.Weapon;
import game.actions.AttackAction;
import game.capabilities.FoodAbility;
import game.items.produce.RawStrawberry;
import game.support.TestFarmer;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Tests the Bat's Strawberry drop reaction.
 */
class BatStrawberryTest {

    @Test
    void attackingBatDropsExactlyOneFreshStrawberryEvenWhenAttackMisses()
            throws Exception {

        GameMap map = TestMaps.dirtMap(3, 3);

        TestFarmer farmer = new TestFarmer(20);
        Bat bat = new Bat();

        map.addActor(farmer, map.at(1, 2));
        map.addActor(bat, map.at(1, 1));

        Location batLocation = map.locationOf(bat);

        Weapon missingWeapon = new Weapon() {
            @Override
            public String attack(
                    Actor attacker,
                    Actor target,
                    GameMap gameMap
            ) {
                return attacker + " misses " + target + ".";
            }
        };

        AttackAction attack = new AttackAction(
                bat,
                missingWeapon,
                "north"
        );

        attack.execute(farmer, map);

        int strawberryCount = 0;

        for (var exit : batLocation.getExits()) {
            for (Item item : exit.getDestination().getItems()) {
                if (item instanceof RawStrawberry strawberry) {
                    strawberryCount++;

                    assertFalse(
                            strawberry.hasAbility(FoodAbility.IS_ROTTEN)
                    );
                }
            }
        }

        assertEquals(1, strawberryCount);
    }
}