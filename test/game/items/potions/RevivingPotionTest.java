package game.items.potions;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.Farmer;
import game.capabilities.FoodAbility;
import game.items.produce.RawStrawberry;
import game.statuses.Revived;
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
 * REQ3: the Reviving Potion and the Revived status it puts on crops.
 */
class RevivingPotionTest {

    private GameMap map;
    private Farmer farmer;

    @BeforeEach
    void setUp() throws Exception {
        map = SplashTestMaps.map(
                "........",
                "..S..T..",
                "........",
                "........");
        farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(0, 3));
    }

    @ParameterizedTest(name = "rotten strawberry at ({0},{1}) still rotten = {2}")
    @DisplayName("Rotten produce inside the 3x3 splash is revived; outside it is not")
    @CsvSource({
            "2, 1, false",   // typical: on the impact tile
            "3, 2, false",   // boundary: diagonal corner of the splash area
            "5, 1, true"     // outside the splash: untouched
    })
    void revivesOnlyInsideTheSplash(int x, int y, boolean stillRotten) {
        RawStrawberry strawberry = new RawStrawberry(true);
        map.at(x, y).addItem(strawberry);

        new RevivingPotion().splash(map.at(2, 1), farmer);

        assertEquals(stillRotten, strawberry.hasAbility(FoodAbility.IS_ROTTEN));
    }

    @Test
    @DisplayName("Only crops whose produce can rot are Revived")
    void onlyRottableCropsAreRevived() {
        new RevivingPotion().splash(map.at(2, 1), farmer);
        new RevivingPotion().splash(map.at(5, 1), farmer);

        assertTrue(map.at(2, 1).getGround().hasStatus(Revived.class));    // strawberry crop
        assertFalse(map.at(5, 1).getGround().hasStatus(Revived.class));   // tomato crop never rots
    }

    @ParameterizedTest(name = "after {0} turn(s), still revived = {1}")
    @DisplayName("Revived lasts exactly 10 turns")
    @CsvSource({
            "1, true",
            "9, true",     // boundary: last turn it is active
            "10, false"    // expired
    })
    void revivedWearsOffAfterTenTurns(int turns, boolean stillRevived) {
        Location crop = map.at(2, 1);
        new RevivingPotion().splash(crop, farmer);

        for (int i = 0; i < turns; i++) {
            crop.getGround().tickStatuses(crop);
        }

        assertEquals(stillRevived, crop.getGround().hasStatus(Revived.class));
    }

    @Test
    @DisplayName("With nothing to revive in range, no throw is offered")
    void noTargetMeansNoThrow() throws Exception {
        GameMap empty = SplashTestMaps.map("....", "....");
        Farmer bob = new Farmer("Bob");
        empty.addActor(bob, empty.at(0, 0));
        RevivingPotion potion = new RevivingPotion();
        bob.getInventory().add(potion);

        assertEquals(0, potion.allowableActions(bob, empty).getUnmodifiableActionList().size());
    }
}
