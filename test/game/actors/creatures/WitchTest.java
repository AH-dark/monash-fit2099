package game.actors.creatures;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.AttackAction;
import game.actors.Farmer;
import game.behaviours.CurseBehaviour;
import game.statuses.Rotting;
import game.support.LoopingRandom;
import game.support.SplashTestMaps;
import game.weapons.Curse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ3: the Witch, her Curse and her potion drop.
 */
class WitchTest {

    private GameMap map;
    private Farmer farmer;
    private Witch witch;

    @BeforeEach
    void setUp() throws Exception {
        map = SplashTestMaps.map(
                "........",
                "........",
                "........");
        farmer = new Farmer("Bob");
        witch = new Witch();
        map.addActor(witch, map.at(0, 1));
    }

    @ParameterizedTest(name = "Farmer {0} tile(s) away -> curses = {1}")
    @DisplayName("The Witch curses the Farmer only within 2 tiles")
    @CsvSource({
            "1, true",    // adjacent
            "2, true",    // boundary: maximum curse range
            "3, false"    // out of range
    })
    void curseRange(int distance, boolean curses) throws Exception {
        map.addActor(farmer, map.at(distance, 1));

        Action action = new CurseBehaviour().operate(witch, map.at(0, 1));

        if (curses) {
            assertInstanceOf(AttackAction.class, action);
        } else {
            assertNull(action);
        }
    }

    @ParameterizedTest(name = "roll {0}, already rotting = {1} -> HP lost {2}, rotting = {3}")
    @DisplayName("A hit deals damage and Rotting (refreshed, never stacked); a miss does nothing")
    @CsvSource({
            "0, false, 5, true",     // hit
            "99, false, 0, false",   // miss: roll above the 80% hit rate
            "0, true, 5, true"       // hit on a target already rotting: still one Rotting
    })
    void curseHitAndMiss(int roll, boolean alreadyRotting, int expectedLoss, boolean expectRotting) throws Exception {
        map.addActor(farmer, map.at(2, 1));
        if (alreadyRotting) {
            Rotting.applyTo(farmer, Curse.ROTTING_TURNS);
        }
        int before = farmer.getStatistic(ActorStatistics.HEALTH);

        new Curse(new LoopingRandom(roll)).attack(witch, farmer, map);

        assertEquals(expectedLoss, before - farmer.getStatistic(ActorStatistics.HEALTH));
        assertEquals(expectRotting ? 1 : 0, farmer.statusesOf(Rotting.class).size());
    }

    @Test
    @DisplayName("The Witch drops all three potions where she falls, and they can be picked up")
    void dropsPotionsWhenKnockedOut() throws Exception {
        map.addActor(farmer, map.at(5, 1));
        assertEquals(3, witch.getInventory().getItems().size());

        witch.unconscious(farmer, map);

        assertFalse(map.contains(witch));
        assertEquals(3, map.at(0, 1).getItems().size());
        map.at(0, 1).getItems().forEach(item -> assertTrue(item.getPickUpAction(farmer) != null));
    }
}
