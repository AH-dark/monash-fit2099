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
import game.items.potions.MysteryPotion;
import game.items.potions.RevivingPotion;
import game.items.potions.SmokePotion;
import game.weapons.Curse;

import java.util.List;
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
        // count roll 1 -> MIN_POTIONS(2) + 1 = 3; then Smoke, Reviving, Mystery
        witch = new Witch(new LoopingRandom(1, 0, 1, 2));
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

    @ParameterizedTest(name = "count roll {0} -> {1} potion(s)")
    @DisplayName("A Witch carries between MIN_POTIONS and MAX_POTIONS random potions, chosen by an injectable RNG")
    @CsvSource({
            "0, 2",   // boundary: fewest potions
            "2, 4"    // boundary: most potions
    })
    void carriesAFewRandomPotions(int countRoll, int expectedCount) throws Exception {
        Witch rollable = new Witch(new LoopingRandom(countRoll, 0, 0, 0));

        assertEquals(expectedCount, rollable.getInventory().getItems().size());
        rollable.getInventory().getItems().forEach(item ->
                assertTrue(item instanceof SmokePotion
                        || item instanceof RevivingPotion
                        || item instanceof MysteryPotion));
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

    @Test
    @DisplayName("Dying to the environment also drops all potions, with no attacker to report")
    void dropsPotionsWhenKnockedOutByTheEnvironment() throws Exception {
        assertEquals(3, witch.getInventory().getItems().size());

        witch.unconscious(map);

        assertFalse(map.contains(witch));
        assertEquals(3, map.at(0, 1).getItems().size());
    }

    @Test
    @DisplayName("An empty-handed Witch drops nothing when knocked out")
    void emptyHandedWitchDropsNothing() throws Exception {
        for (var item : List.copyOf(witch.getInventory().getItems())) {
            witch.getInventory().remove(item);
        }
        map.addActor(farmer, map.at(5, 1));

        witch.unconscious(farmer, map);

        assertFalse(map.contains(witch));
        assertEquals(0, map.at(0, 1).getItems().size());
    }
}
