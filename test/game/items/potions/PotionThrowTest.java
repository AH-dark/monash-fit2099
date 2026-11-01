package game.items.potions;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.SplashAction;
import game.actors.Farmer;
import game.actors.creatures.Slime;
import game.support.SplashTestMaps;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ3: the shared throwing behaviour in {@link Potion} (range and the splash action).
 */
class PotionThrowTest {

    private GameMap map;
    private Farmer farmer;

    @BeforeEach
    void setUp() throws Exception {
        map = SplashTestMaps.map(
                "........",
                "........",
                "........");
        farmer = new Farmer("Bob");
        map.addActor(farmer, map.at(0, 1));
    }

    @ParameterizedTest(name = "target {0} tile(s) away -> {1} throw option(s)")
    @DisplayName("A potion can only be thrown at targets within 2 tiles")
    @CsvSource({
            "1, 1",   // typical: right next to the Farmer
            "2, 1",   // boundary: exactly at the maximum range
            "3, 0"    // invalid: one tile too far
    })
    void throwRangeIsTwoTiles(int distance, int expectedOptions) throws Exception {
        map.addActor(new Slime(), map.at(distance, 1));
        Potion potion = new SmokePotion();
        farmer.getInventory().add(potion);

        List<Action> options = potion.allowableActions(farmer, map).getUnmodifiableActionList();

        assertEquals(expectedOptions, options.size());
    }

    @Test
    @DisplayName("Throwing a potion uses it up and reports what happened")
    void throwingUsesUpThePotion() throws Exception {
        map.addActor(new Slime(), map.at(2, 1));
        Potion potion = new SmokePotion();
        farmer.getInventory().add(potion);

        String result = new SplashAction(potion, map.at(2, 1)).execute(farmer, map);

        assertFalse(farmer.getInventory().getItems().contains(potion));
        assertTrue(result.contains("Smoke Potion shatters"));
    }
}
