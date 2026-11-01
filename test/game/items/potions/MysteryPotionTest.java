package game.items.potions;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.Farmer;
import game.actors.creatures.Slime;
import game.grounds.crops.Crop;
import game.support.LoopingRandom;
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
 * REQ3: the Mystery Potion's three outcomes and its fallback. A {@link LoopingRandom} stub
 * picks the outcome, so every test is deterministic.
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
    @DisplayName("Outcome 1: an adjacent Dirt tile is tilled and planted")
    void plantOutcome() throws Exception {
        GameMap map = SplashTestMaps.map(".....", ".....", ".....");
        map.addActor(farmer, map.at(0, 0));

        // outcome 1 (plant), first Dirt tile, first plant
        new MysteryPotion(new LoopingRandom(1, 0, 0)).splash(map.at(2, 1), farmer);

        assertEquals(1, countCropsAround(map.at(2, 1)));
    }

    @Test
    @DisplayName("Outcome 1 with no Dirt nearby falls back to dropping an item")
    void plantOutcomeFallsBackWithoutDirt() throws Exception {
        GameMap map = SplashTestMaps.map(",,,,,", ",,,,,", ",,,,,");   // all Soil, nothing to till
        map.addActor(farmer, map.at(0, 0));

        // outcome 1 (plant) fails, fallback item index 4 (Stone)
        new MysteryPotion(new LoopingRandom(1, 4)).splash(map.at(2, 1), farmer);

        assertEquals(0, countCropsAround(map.at(2, 1)));
        assertEquals(1, countItemsNamed(map.at(2, 1), "Stone"));
    }

    @Test
    @DisplayName("Outcome 2: an animal appears on a free adjacent tile")
    void animalOutcome() throws Exception {
        GameMap map = SplashTestMaps.map(".....", ".....", ".....");
        map.addActor(farmer, map.at(0, 0));

        // outcome 2 (animal), animal index 1 (Cow), first free tile
        new MysteryPotion(new LoopingRandom(2, 1, 0)).splash(map.at(2, 1), farmer);

        long animals = map.at(2, 1).getNearbyLocations(1).stream()
                .filter(Location::containsAnActor)
                .filter(tile -> tile.getActor() != farmer)
                .count();
        assertEquals(1, animals);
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

    private static long countItemsNamed(Location tile, String name) {
        return tile.getItems().stream().filter(item -> item.toString().equals(name)).count();
    }

    private static long countCropsAround(Location centre) {
        return centre.getNearbyLocations(1).stream()
                .filter(tile -> tile.getGround().asCapability(Crop.class).isPresent())
                .count();
    }
}
