package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actors.Farmer;
import game.support.SplashTestMaps;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * REQ3: {@link CurseBehaviour} edge cases not already exercised through the Witch.
 */
class CurseBehaviourTest {

    private GameMap map;

    @BeforeEach
    void setUp() throws Exception {
        map = SplashTestMaps.map("...", "...", "...");
    }

    @Test
    @DisplayName("An actor with no intrinsic weapon never curses, even with a Farmer in range")
    void actorWithoutAnIntrinsicWeaponNeverCurses() throws Exception {
        Farmer caster = new Farmer("Alice");   // has no intrinsic weapon
        Farmer target = new Farmer("Bob");
        map.addActor(caster, map.at(1, 1));
        map.addActor(target, map.at(1, 0));

        Action action = new CurseBehaviour().operate(caster, map.at(1, 1));

        assertNull(action);
    }

    @Test
    void blindedWitchCannotCurseButCanWander() throws Exception {
        game.actors.creatures.Witch witch = new game.actors.creatures.Witch(new game.support.LoopingRandom(0));
        Farmer target = new Farmer("Bob");
        map.addActor(witch, map.at(1, 1));
        map.addActor(target, map.at(0, 1));
        game.statuses.Blinded.applyTo(witch, 3);

        assertNull(new CurseBehaviour().operate(witch, map.at(1, 1)));
        Action action = witch.playTurn(new edu.monash.fit2099.engine.actions.ActionList(), null,
                map, new edu.monash.fit2099.engine.displays.Display());
        org.junit.jupiter.api.Assertions.assertInstanceOf(edu.monash.fit2099.engine.actions.MoveActorAction.class, action);
        action.execute(witch, map);
        org.junit.jupiter.api.Assertions.assertEquals(100, target.getStatistic(
                edu.monash.fit2099.engine.actors.ActorStatistics.HEALTH));
    }
}
