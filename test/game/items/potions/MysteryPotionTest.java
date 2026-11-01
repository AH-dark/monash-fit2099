package game.items.potions;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.Farmer;
import game.actors.creatures.Slime;
import game.grounds.Puddle;
import game.grounds.Rock;
import game.grounds.crops.YoungPlant;
import game.grounds.travel.Ladder;
import game.travel.FixedDestination;
import game.support.LoopingRandom;
import game.support.SplashTestMaps;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ3: the Mystery Potion's three outcomes, rolled on the target tile itself, and its
 * fallback. A {@link LoopingRandom} stub picks the outcome, so every test is deterministic.
 */
class MysteryPotionTest {

    private Farmer farmer;

    @BeforeEach
    void setUp() {
        farmer = new Farmer("Bob");
    }

    @Test
    @DisplayName("Outcome 0: a random item appears on the target tile")
    void itemOutcome() throws Exception {
        GameMap map = SplashTestMaps.map(".....", ".....", ".....");
        map.addActor(farmer, map.at(0, 0));

        // outcome 0 (item), then item index 4 (Stone)
        new MysteryPotion(new LoopingRandom(0, 4)).splash(map.at(2, 1), farmer);

        assertEquals(1, countItemsNamed(map.at(2, 1), "Stone"));
    }

    @Test
    @DisplayName("Outcome 1: the target tile is tilled and planted with a seedling or sprout")
    void plantOutcome() throws Exception {
        GameMap map = SplashTestMaps.map(".....", ".....", ".....");
        map.addActor(farmer, map.at(0, 0));

        // outcome 1 (plant), first plant (a young plant)
        new MysteryPotion(new LoopingRandom(1, 0)).splash(map.at(2, 1), farmer);

        assertInstanceOf(YoungPlant.class, map.at(2, 1).getGround());
    }

    @Test
    @DisplayName("Outcome 1 on ground that cannot be tilled or planted falls back to dropping an item")
    void plantOutcomeFallsBackOnUnplantableGround() throws Exception {
        GameMap map = SplashTestMaps.map(".....", ".....", ".....");
        map.addActor(farmer, map.at(0, 0));
        map.at(2, 1).setGround(new Puddle());

        // outcome 1 (plant) fails on a Puddle, fallback item index 4 (Stone)
        new MysteryPotion(new LoopingRandom(1, 4)).splash(map.at(2, 1), farmer);

        assertInstanceOf(Puddle.class, map.at(2, 1).getGround());
        assertEquals(1, countItemsNamed(map.at(2, 1), "Stone"));
    }

    @Test
    @DisplayName("Outcome 2: the target tile turns into a different kind of ground")
    void groundOutcome() throws Exception {
        GameMap map = SplashTestMaps.map(".....", ".....", ".....");
        map.addActor(farmer, map.at(0, 0));

        // outcome 2 (ground), ground index 2 (Rock)
        new MysteryPotion(new LoopingRandom(2, 2)).splash(map.at(2, 1), farmer);

        assertInstanceOf(Rock.class, map.at(2, 1).getGround());
    }

    @ParameterizedTest(name = "tile ({0},{1}) is a valid target = {2}")
    @DisplayName("Only empty, walkable tiles can be targeted")
    @CsvSource({
            "2, 0, true",    // typical: empty Dirt
            "1, 0, false",   // occupied by a creature
            "2, 1, false"    // a Rock cannot be walked on
    })
    void validTargets(int x, int y, boolean expectedValid) throws Exception {
        GameMap map = SplashTestMaps.map("...", "..O", "...");
        map.addActor(farmer, map.at(0, 0));
        map.addActor(new Slime(), map.at(1, 0));
        MysteryPotion potion = new MysteryPotion(new LoopingRandom(0));
        farmer.getInventory().add(potion);

        boolean offered = potion.allowableActions(farmer, map).getUnmodifiableActionList().stream()
                .anyMatch(action -> action.menuDescription(farmer).contains("(" + x + ", " + y + ")"));

        assertEquals(expectedValid, offered);
    }

    @Test
    @DisplayName("A travel structure such as a Ladder is never a valid target, even though it can be walked on")
    void ladderIsNeverAValidTarget() throws Exception {
        GameMap map = SplashTestMaps.map(".....", ".....", ".....");
        map.addActor(farmer, map.at(0, 0));
        Location ladderTile = map.at(2, 1);
        ladderTile.setGround(new Ladder(java.util.List.of(new FixedDestination(map.at(0, 0)))));
        MysteryPotion potion = new MysteryPotion(new LoopingRandom(0));
        farmer.getInventory().add(potion);

        boolean offered = potion.allowableActions(farmer, map).getUnmodifiableActionList().stream()
                .anyMatch(action -> action.menuDescription(farmer).contains("(2, 1)"));

        assertFalse(offered);
    }

    @ParameterizedTest
    @CsvSource({"0,RawMelon", "1,RawTomato", "2,RawParsnip", "3,RawStrawberry", "4,Stone", "5,Egg"})
    void itemSelectionsCreateTheSelectedProduct(int roll, String type) throws Exception {
        GameMap map = SplashTestMaps.map("...");
        new MysteryPotion(new LoopingRandom(0, roll)).splash(map.at(1, 0), farmer);
        assertEquals(1, map.at(1, 0).getItems().size());
        assertEquals(type, map.at(1, 0).getItems().get(0).getClass().getSimpleName());
    }

    @ParameterizedTest
    @CsvSource({"0,StrawberrySeedling", "1,MelonSprout", "2,CauliflowerSprout"})
    void plantSelectionsGrowOnAlreadyTilledSoil(int roll, String type) throws Exception {
        GameMap map = SplashTestMaps.map("...");
        map.at(1, 0).setGround(new game.grounds.Soil());
        new MysteryPotion(new LoopingRandom(1, roll)).splash(map.at(1, 0), farmer);
        assertEquals(type, map.at(1, 0).getGround().getClass().getSimpleName());
        assertTrue(map.at(1, 0).getItems().isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"0,Puddle", "1,Soil", "2,Rock"})
    void groundSelectionsSurviveTheOriginalSplash(int roll, String type) throws Exception {
        GameMap map = SplashTestMaps.map("...");
        new MysteryPotion(new LoopingRandom(2, roll)).splash(map.at(1, 0), farmer);
        assertEquals(type, map.at(1, 0).getGround().getClass().getSimpleName());
        assertTrue(map.at(1, 0).getItems().isEmpty());
    }

    private static long countItemsNamed(Location tile, String name) {
        return tile.getItems().stream().filter(item -> item.toString().equals(name)).count();
    }
}
