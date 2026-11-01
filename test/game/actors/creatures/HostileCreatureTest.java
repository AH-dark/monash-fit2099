package game.actors.creatures;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actions.MoveActorAction;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.AttackAction;
import game.actors.Farmer;
import game.capabilities.ActorAbility;
import game.grounds.Rock;
import game.statuses.Blinded;
import game.support.FixedRandom;
import game.support.ScriptedMenuDisplay;
import game.support.TestMaps;
import game.weapons.CreatureIntrinsicWeapon;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the shared {@link HostileCreature} turn logic and default attack reaction.
 */
class HostileCreatureTest {

    private static Action turn(HostileCreature creature, GameMap map) {
        return creature.playTurn(new ActionList(), new DoNothingAction(), map, new ScriptedMenuDisplay());
    }

    @Test
    void everyHostileCreatureIsMarkedHostile() {
        assertTrue(new Lurker().hasAbility(ActorAbility.HOSTILE));
        assertFalse(new Lurker().hasAbility(ActorAbility.FARMER));
    }

    @Test
    void attacksAnAdjacentFarmerEvenWhenItCouldWander() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Lurker lurker = new Lurker();
        Farmer farmer = new Farmer("Bob");
        map.addActor(lurker, map.at(1, 1));
        map.addActor(farmer, map.at(0, 1));

        Action action = turn(lurker, map);
        action.execute(lurker, map);

        assertInstanceOf(AttackAction.class, action);
        assertEquals(93, farmer.getStatistic(ActorStatistics.HEALTH));
        assertSame(map.at(1, 1), map.locationOf(lurker));
    }

    @Test
    void blindedCreatureWandersInsteadOfAttackingAnAdjacentFarmer() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Lurker lurker = new Lurker();
        Farmer farmer = new Farmer("Bob");
        map.addActor(lurker, map.at(1, 1));
        map.addActor(farmer, map.at(0, 1));
        Blinded.applyTo(lurker, 3);

        Action action = turn(lurker, map);
        action.execute(lurker, map);

        assertInstanceOf(MoveActorAction.class, action);
        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void blindedCreatureThatCannotWanderDoesNothingRatherThanAttack() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Lurker lurker = new Lurker();
        Farmer farmer = new Farmer("Bob");
        map.addActor(lurker, map.at(1, 1));
        map.addActor(farmer, map.at(0, 1));
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            if (tile != map.at(0, 1)) {
                tile.setGround(new Rock());
            }
        }
        Blinded.applyTo(lurker, 3);

        assertInstanceOf(DoNothingAction.class, turn(lurker, map));
        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void wandersWhenNoFarmerIsAdjacent() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Lurker lurker = new Lurker();
        map.addActor(lurker, map.at(1, 1));
        Location open = map.at(1, 2);
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            if (tile != open) {
                tile.setGround(new Rock());
            }
        }

        Action action = turn(lurker, map);
        action.execute(lurker, map);

        assertInstanceOf(MoveActorAction.class, action);
        assertSame(open, map.locationOf(lurker));
    }

    @Test
    void doesNothingWhenItCanNeitherAttackNorMove() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Lurker lurker = new Lurker();
        map.addActor(lurker, map.at(1, 1));
        for (Location tile : map.at(1, 1).getNearbyLocations(1)) {
            tile.setGround(new Rock());
        }

        assertInstanceOf(DoNothingAction.class, turn(lurker, map));
    }

    @Test
    void unconsciousCreatureIsRemovedInsteadOfAttacking() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Lurker lurker = new Lurker();
        Farmer farmer = new Farmer("Bob");
        map.addActor(lurker, map.at(1, 1));
        map.addActor(farmer, map.at(0, 1));
        lurker.hurt(40);

        Action action = turn(lurker, map);

        assertInstanceOf(DoNothingAction.class, action);
        assertFalse(map.contains(lurker));
        assertEquals(100, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void defaultReactionAddsNothingToTheAttackReport() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Lurker lurker = new Lurker();
        Farmer farmer = new Farmer("Bob");
        map.addActor(lurker, map.at(1, 1));
        map.addActor(farmer, map.at(0, 1));
        CreatureIntrinsicWeapon jab = new CreatureIntrinsicWeapon(1, "jabs", 100, "fist", new FixedRandom(0));

        String result = new AttackAction(lurker, jab, "East").execute(farmer, map);

        assertEquals("", lurker.reactToAttack(farmer, map, map.at(1, 1)));
        assertFalse(result.contains(System.lineSeparator()), "No reaction line is appended");
        assertEquals(39, lurker.getStatistic(ActorStatistics.HEALTH));
        assertTrue(map.contains(lurker));
    }

    /**
     * A hostile creature that keeps every default behaviour.
     */
    private static final class Lurker extends HostileCreature {
        Lurker() {
            super("Lurker", 'L', 40);
            setIntrinsicWeapon(new CreatureIntrinsicWeapon(7, "claws", 100, "claws", new FixedRandom(0, 0, 0)));
        }
    }
}
