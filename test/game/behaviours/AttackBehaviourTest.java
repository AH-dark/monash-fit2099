package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.AttackAction;
import game.actors.Farmer;
import game.actors.animals.Cow;
import game.actors.creatures.mossback.Mossback;
import game.statuses.Blinded;
import game.support.FixedRandom;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link AttackBehaviour}.
 */
class AttackBehaviourTest {
    private final AttackBehaviour behaviour = new AttackBehaviour();

    @Test
    void attacksAnAdjacentFarmerWithTheIntrinsicWeapon() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Mossback attacker = new Mossback();
        Farmer farmer = new Farmer("Bob");
        map.addActor(attacker, map.at(1, 1));
        map.addActor(farmer, map.at(2, 2));

        Action action = behaviour.operate(attacker, map.at(1, 1));

        assertInstanceOf(AttackAction.class, action);
        assertTrue(action.menuDescription(attacker).contains("Farmer Bob"));
        action.execute(attacker, map);
        assertEquals(90, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void ignoresAdjacentActorsThatAreNotFarmers() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Mossback attacker = new Mossback();
        map.addActor(attacker, map.at(1, 1));
        map.addActor(new Cow(new FixedRandom()), map.at(1, 0));
        map.addActor(new Mossback(), map.at(0, 1));

        assertNull(behaviour.operate(attacker, map.at(1, 1)));
    }

    @Test
    void ignoresAFarmerTwoTilesAway() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 1);
        Mossback attacker = new Mossback();
        map.addActor(attacker, map.at(0, 0));
        map.addActor(new Farmer("Bob"), map.at(2, 0));

        assertNull(behaviour.operate(attacker, map.at(0, 0)));
    }

    @Test
    void actorWithoutAnIntrinsicWeaponNeverAttacks() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Cow unarmed = new Cow(new FixedRandom());
        Farmer farmer = new Farmer("Bob");
        map.addActor(unarmed, map.at(1, 1));
        map.addActor(farmer, map.at(1, 2));

        assertNull(behaviour.operate(unarmed, map.at(1, 1)));
        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void blindedActorNeverAttacksEvenWithAnAdjacentFarmer() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Mossback attacker = new Mossback();
        Farmer farmer = new Farmer("Bob");
        map.addActor(attacker, map.at(1, 1));
        map.addActor(farmer, map.at(2, 2));
        Blinded.applyTo(attacker, 3);

        assertNull(behaviour.operate(attacker, map.at(1, 1)));
        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH));
    }
}
