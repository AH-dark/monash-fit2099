package game.items.potions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.AttackAction;
import game.actors.Farmer;
import game.actors.animals.Cow;
import game.actors.creatures.Slime;
import game.capabilities.EffectAbility;
import game.statuses.Blinded;
import game.support.SplashTestMaps;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ3: the Smoke Potion, the Blinded status and the smoke cloud it leaves behind.
 */
class SmokePotionTest {

    private GameMap map;
    private Farmer farmer;

    @BeforeEach
    void setUp() throws Exception {
        map = SplashTestMaps.map(
                "......",
                "...O..",
                "......",
                "......");
        farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(0, 0));
    }

    @Test
    @DisplayName("Hostile creatures in the splash are blinded; animals and the Farmer are not")
    void onlyHostileCreaturesAreBlinded() throws Exception {
        Slime slime = new Slime();
        Cow cow = new Cow();
        map.addActor(slime, map.at(2, 2));
        map.addActor(cow, map.at(1, 2));

        new SmokePotion().splash(map.at(2, 2), farmer);

        assertTrue(slime.hasStatus(Blinded.class));
        assertFalse(cow.hasStatus(Blinded.class));
        assertFalse(farmer.hasStatus(Blinded.class));
    }

    @ParameterizedTest(name = "after {0} turn(s), still blinded = {1}")
    @DisplayName("Blindness lasts exactly 3 turns")
    @CsvSource({
            "0, true",    // just applied
            "2, true",    // boundary: last turn before it wears off
            "3, false"    // expired
    })
    void blindnessWearsOffAfterThreeTurns(int turns, boolean stillBlinded) throws Exception {
        Slime slime = new Slime();
        Location here = map.at(4, 3);
        map.addActor(slime, here);
        Blinded.applyTo(slime, SmokePotion.BLIND_TURNS);

        for (int i = 0; i < turns; i++) {
            slime.tickStatuses(here);
        }

        assertEquals(stillBlinded, slime.hasStatus(Blinded.class));
    }

    @Test
    @DisplayName("A blinded hostile creature cannot attack an adjacent Farmer, but still wanders")
    void blindedCreatureWandersInsteadOfAttacking() throws Exception {
        Slime slime = new Slime();
        map.addActor(slime, map.at(1, 0));   // right next to the Farmer
        Blinded.applyTo(slime, SmokePotion.BLIND_TURNS);
        int farmerHealthBefore = farmer.getStatistic(ActorStatistics.HEALTH);

        Action action = slime.playTurn(new ActionList(), null, map, new Display());

        assertFalse(action instanceof AttackAction);
        action.execute(slime, map);
        assertEquals(farmerHealthBefore, farmer.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    @DisplayName("Smoke never settles on a Rock, and a second potion does not stack clouds")
    void smokeOnlyOnWalkableTilesAndNeverStacks() throws Exception {
        SmokePotion first = new SmokePotion();
        SmokePotion second = new SmokePotion();

        first.splash(map.at(2, 1), farmer);
        assertEquals(0, cloudsOn(map.at(3, 1)));   // the Rock tile could not hold smoke

        second.splash(map.at(2, 1), farmer);
        assertEquals(1, cloudsOn(map.at(2, 1)));   // replaced, not doubled
    }

    private static long cloudsOn(Location tile) {
        return tile.getItems().stream()
                .filter((Item item) -> item.hasAbility(EffectAbility.CAN_BLIND))
                .count();
    }
}
